package br.gov.cmb.gtr.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.dto.AprovarSolicitacaoRequest;
import br.gov.cmb.gtr.dto.AprovarSolicitacaoResponse;
import br.gov.cmb.gtr.dto.CriarSolicitacaoHoraExtraRequest;
import br.gov.cmb.gtr.dto.CriarSolicitacaoHoraExtraResponse;
import br.gov.cmb.gtr.service.AprovacaoHoraExtraService;
import br.gov.cmb.gtr.service.SolicitacaoHoraExtraService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/solicitacoes")
@RequiredArgsConstructor
public class SolicitacaoHoraExtraController {

    private final SolicitacaoHoraExtraService solicitacaoService;
    private final AprovacaoHoraExtraService aprovacaoService;

    @PostMapping("/criar")
    public ResponseEntity<CriarSolicitacaoHoraExtraResponse> criar(
            @RequestBody CriarSolicitacaoHoraExtraRequest request
    ) {
        return ResponseEntity.ok(solicitacaoService.criar(request));
    }

    @PostMapping("/aprovar")
    public ResponseEntity<AprovarSolicitacaoResponse> aprovar(
            @RequestBody AprovarSolicitacaoRequest request
    ) {
        return ResponseEntity.ok(aprovacaoService.aprovar(request));
    }
}