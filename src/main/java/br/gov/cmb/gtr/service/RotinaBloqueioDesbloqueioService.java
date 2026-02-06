package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.dto.ContaADDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RotinaBloqueioDesbloqueioService {

	private final EmpregadoService empregadoService;
	private final ContaADService contaADService;

	@Value("${rotina.conta-ad.chunk-size:50}")
	private int chunkSize;

	@Value("${rotina.conta-ad.max-usuarios:0}")
	private int maxUsuarios;

	@Value("${rotina.conta-ad.apenas-dia-util:true}")
	private boolean apenasDiaUtil;

	public void executarRotinaDesbloqueio() {
		processar(false);
	}

	public void executarRotinaBloqueio() {
		processar(true);
	}

	private void processar(boolean bloquear) {
		long inicio = System.currentTimeMillis();

		List<String> matriculas = carregarMatriculasValidas();

		if (matriculas.isEmpty()) {
			log.warn("[RotinaAD] Nenhuma matrícula válida encontrada para {}.", bloquear ? "BLOQUEIO" : "DESBLOQUEIO");
			return;
		}

		aplicarLimiteDeSeguranca(matriculas);

		List<ContaADDto> atualizadas = processarChunks(matriculas, bloquear);

		long duracao = System.currentTimeMillis() - inicio;

		log.info("[RotinaAD] {} concluído: {} processadas em {} ms (apenasDiaUtil={}).",
				bloquear ? "BLOQUEIO" : "DESBLOQUEIO", atualizadas.size(), duracao, apenasDiaUtil);
	}

	private List<String> carregarMatriculasValidas() {
		List<Empregado> empregados = empregadoService.buscarTodos();

		long total = empregados.size();
		long ferias = empregados.stream().filter(e -> empregadoService.isFerias(e.getMatricula())).count();

		log.info("[RotinaAD] Empregados carregados: {} ({} em férias)", total, ferias);

		return empregados.stream().filter(e -> !empregadoService.isFerias(e.getMatricula()))
				.map(Empregado::getMatricula).filter(Objects::nonNull).map(String::trim).filter(s -> !s.isBlank())
				.distinct().collect(Collectors.toList());
	}

	private void aplicarLimiteDeSeguranca(List<String> matriculas) {
		if (maxUsuarios > 0 && matriculas.size() > maxUsuarios) {
			log.warn("[RotinaAD] Total de usuários ({}) excede o limite configurado ({}). Limitando.",
					matriculas.size(), maxUsuarios);
			matriculas.subList(maxUsuarios, matriculas.size()).clear();
		}
	}

	private List<ContaADDto> processarChunks(List<String> matriculas, boolean bloquear) {
		List<ContaADDto> atualizadas = new ArrayList<>();

		int totalChunks = (int) Math.ceil((double) matriculas.size() / chunkSize);

		for (int i = 0; i < matriculas.size(); i += chunkSize) {
			List<String> chunk = matriculas.subList(i, Math.min(i + chunkSize, matriculas.size()));
			int numeroChunk = (i / chunkSize) + 1;

			try {
				List<ContaADDto> resp = bloquear ? contaADService.bloquearPorMatriculasOffice(chunk)
						: contaADService.desbloquearPorMatriculasOffice(chunk);

				atualizadas.addAll(resp);

				log.info("[RotinaAD] Chunk {}/{}: {} contas {}.", numeroChunk, totalChunks, resp.size(),
						bloquear ? "bloqueadas" : "desbloqueadas");

			} catch (Exception e) {
				log.error("[RotinaAD] Falha no chunk {} ({} itens) durante {}: {}", numeroChunk, chunk.size(),
						bloquear ? "bloqueio" : "desbloqueio", e.getMessage(), e);
			}
		}

		return atualizadas;
	}
}