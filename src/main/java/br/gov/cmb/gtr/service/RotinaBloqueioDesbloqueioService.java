package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.repository.ContaAdRepository;
import br.gov.cmb.gtr.dto.ContaAdDto;
import br.gov.cmb.gtr.entity.ContaAdAuditoria;
import br.gov.cmb.gtr.entity.ContaAdEstado;
import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.enums.Acao;
import br.gov.cmb.gtr.enums.StatusContaAd;
import br.gov.cmb.gtr.repository.ContaAdEstadoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RotinaBloqueioDesbloqueioService {

	// ==== Dependências ====
	private final EmpregadoService empregadoService; // view: empregados remotos
	private final ContaAdService contaADService; // cliente do AD/Office
	private final ContaAdEstadoRepository estadoRepository; // shadow table (estado local do AD)
	private final AuditoriaService auditoriaService; // auditoria (ideal com REQUIRES_NEW)

	// Opcional: confirmação pós-operação via LDAP por matrícula
	// (physicalDeliveryOfficeName)
	private final Optional<ContaAdRepository> ldapRepo;

	// ==== Config ====
	@Value("${rotina.conta-ad.chunk-size:50}")
	private int chunkSize;

	@Value("${rotina.conta-ad.max-usuarios:0}")
	private int maxUsuarios;

	/**
	 * Se true, confirma via LDAP (por physicalDeliveryOfficeName) após a chamada ao
	 * AD.
	 */
	@Value("${rotina.conta-ad.confirmar-pos-operacao:false}")
	private boolean confirmarPosOperacao;

	// ==== Entradas públicas ====
	public void executarRotinaDesbloqueio() {
		processar(false);
	}

	public void executarRotinaBloqueio() {
		processar(true);
	}

	// ==== Núcleo ====
	private void processar(boolean bloquear) {
		final String acao = bloquear ? "BLOQUEIO" : "DESBLOQUEIO";
		final String execId = UUID.randomUUID().toString().substring(0, 8);
		final long inicio = System.currentTimeMillis();

		// 1) Carrega remotos da view
		List<Empregado> empregados = empregadoService.buscarTodos();
		long total = empregados.size();

		// Extrai/normaliza matrículas
		List<String> todasMatriculas = empregados.stream().filter(Objects::nonNull).map(Empregado::getMatricula)
				.filter(Objects::nonNull).map(String::trim).filter(s -> !s.isBlank()).distinct()
				.collect(Collectors.toList());

		// 2) Filtra FÉRIAS em LOTE (evita N+1)
		Set<String> emFerias = empregadoService.buscarMatriculasEmFerias(todasMatriculas);
		List<String> elegiveis = todasMatriculas.stream().filter(m -> !emFerias.contains(m))
				.collect(Collectors.toList());

		log.info("[RotinaAD][{}] Candidatos (view): total={} | emFerias={} | elegiveis={}", execId, total,
				emFerias.size(), elegiveis.size());

		if (elegiveis.isEmpty()) {
			log.info("[RotinaAD][{}] Nenhuma matrícula elegível (excluídas férias) para {}.", execId, acao);
			return;
		}

		// 3) Limite de segurança
		List<String> matriculas = aplicarLimiteDeSeguranca(elegiveis);

		// 4) Chunking + chamadas ao AD
		AtomicInteger sucesso = new AtomicInteger(0);
		AtomicInteger erro = new AtomicInteger(0);
		int totalChunks = (int) Math.ceil((double) matriculas.size() / chunkSize);

		for (int i = 0; i < matriculas.size(); i += chunkSize) {
			List<String> chunk = matriculas.subList(i, Math.min(i + chunkSize, matriculas.size()));
			int numeroChunk = (i / chunkSize) + 1;

			try {
				List<ContaAdDto> resp = bloquear ? contaADService.bloquearPorMatriculasOffice(chunk)
						: contaADService.desbloquearPorMatriculasOffice(chunk);

				int ok = 0, nok = 0;
				OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);

				for (ContaAdDto r : resp) {
					if (r == null) {
						nok++;
						continue;
					}

					// CHAVES: matrícula (physicalDeliveryOfficeName) e username (sAMAccountName)
					String matricula = safe(r.physicalDeliveryOfficeName());
					String sam = safe(r.samAccountName());

					if (matricula == null || matricula.isBlank()) {
						nok++;
						log.warn("[RotinaAD][{}] Item sem matrícula (physicalDeliveryOfficeName). Ignorando.", execId);
						continue;
					}

					// 4.1) Status via userAccountControl do DTO (se presente)
					StatusContaAd statusDepois = inferirStatusPorUac(r.userAccountControl());

					// 4.2) (Opcional) Confirmar no AD via LDAP por matrícula
					if (statusDepois == null || confirmarPosOperacao) {
					    StatusContaAd confirmado = ldapRepo
					        .flatMap(repo -> repo.findByPhysicalDeliveryOfficeName(matricula))
					        .map(ad -> ad.getStatusContaAd())
					        .orElse(null);

					    if (confirmado != null) {
					        statusDepois = confirmado;
					    }
					}

					// 4.3) Atualiza shadow table
					try {
						ContaAdEstado estado = estadoRepository.findByMatricula(matricula)
								.orElseGet(() -> ContaAdEstado.builder().matricula(matricula).build());

						StatusContaAd statusAntes = estado.getStatus();

						estado.setUsername(sam);
						if (r.userAccountControl() != null) {
							estado.setUltimoUserAccountControl(r.userAccountControl());
						}
						if (statusDepois != null) {
							estado.setStatus(statusDepois);
							estado.setStatusAtualizadoEm(agora);
						}

						estadoRepository.save(estado);
						ok++;

						// 4.4) Auditoria (transação independente no AuditoriaService)

						try {
							auditoriaService.registrar(ContaAdAuditoria.builder().matricula(matricula)
									.samAccountName(sam).acao(bloquear ? Acao.BLOQUEIO : Acao.DESBLOQUEIO) // <-- aqui
									.statusAntes(statusAntes).statusDepois(statusDepois)
									.userAccountControl(r.userAccountControl())
									.resultado(statusDepois != null ? "SUCESSO" : "DESCONHECIDO")
									.mensagem(r.description()) // se a API usa 'description' p/ erro/obs
									.execId(execId).dataHora(agora).build());

						} catch (Exception ex) {
							log.warn("[RotinaAD][{}] Falha ao auditar {}: {}", execId, matricula, ex.getMessage());
						}

					} catch (Exception ex) {
						nok++;
						log.warn("[RotinaAD][{}] Falha ao persistir estado de {}: {}", execId, matricula,
								ex.getMessage());
					}
				}

				sucesso.addAndGet(ok);
				erro.addAndGet(nok);

				log.info("[RotinaAD][{}] Chunk {}/{}: {} itens processados (ok={} erro={}).", execId, numeroChunk,
						totalChunks, resp.size(), ok, nok);

			} catch (Exception e) {
				erro.addAndGet(chunk.size());
				log.error("[RotinaAD][{}] Falha no chunk {} ({} itens) durante {}: {}", execId, numeroChunk,
						chunk.size(), acao, e.getMessage(), e);
			}
		}

		long duracao = System.currentTimeMillis() - inicio;
		log.info("[RotinaAD][{}] {} concluído: sucesso={} erro={} duração={}ms.", execId, acao, sucesso.get(),
				erro.get(), duracao);
	}

	// ==== Helpers ====

	private List<String> aplicarLimiteDeSeguranca(List<String> elegiveis) {
		if (maxUsuarios > 0 && elegiveis.size() > maxUsuarios) {
			log.warn("[RotinaAD] Total de usuários ({}) excede o limite ({}). Limitando.", elegiveis.size(),
					maxUsuarios);
			return new ArrayList<>(elegiveis.subList(0, maxUsuarios));
		}
		return elegiveis;
	}

	/**
	 * Converte userAccountControl → StatusContaAd usando o bit ACCOUNTDISABLE
	 * (0x0002). Se setado => BLOQUEADA; caso contrário => DESBLOQUEADA. Retorna
	 * null se o UAC não for parseável.
	 *
	 * Base: a Microsoft documenta a lista de flags e o fato de o valor ser
	 * cumulativo (ex.: 514 = 512 + 2, onde 2 = ACCOUNTDISABLE).
	 * [1](https://learn.microsoft.com/en-us/troubleshoot/windows-server/active-directory/useraccountcontrol-manipulate-account-properties)
	 */
	private static StatusContaAd inferirStatusPorUac(String rawUac) {
		Integer uac = tryParseUac(rawUac);
		if (uac == null)
			return null;
		boolean disabled = (uac & 0x0002) == 0x0002; // 0x0002 = ACCOUNTDISABLE (desabilitada)
														// [2](https://learn.microsoft.com/en-us/openspecs/windows_protocols/ms-adts/dd302fd1-0aa7-406b-ad91-2a6b35738557)
		return disabled ? StatusContaAd.BLOQUEADA : StatusContaAd.DESBLOQUEADA;
	}

	/** Parse tolerante: decimal, 0xHEX, HEXh, hex puro. */
	private static Integer tryParseUac(String raw) {
		if (raw == null)
			return null;
		String s = raw.trim().toLowerCase(Locale.ROOT);
		try {
			if (s.startsWith("0x"))
				return Integer.parseUnsignedInt(s.substring(2), 16);
			if (s.endsWith("h"))
				return Integer.parseUnsignedInt(s.substring(0, s.length() - 1), 16);
			if (s.matches("[0-9a-f]+") && !s.matches("\\d+"))
				return Integer.parseUnsignedInt(s, 16);
			return Integer.parseInt(s); // decimal
		} catch (Exception e) {
			return null;
		}
	}

	private static String safe(String s) {
		return s == null ? null : s.trim();
	}
}