package br.gov.cmb.gtr.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.dto.EmpregadosRemotosRequest;
import br.gov.cmb.gtr.service.LogonHoursService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/logon-hours")
@RequiredArgsConstructor
public class LogonHoursController {

    private final LogonHoursService logonHoursService;

        @PostMapping("/{matricula}")
        public ResponseEntity<String> aplicarJanelaPadrao(@PathVariable String matricula) {
            logonHoursService.aplicarJanelaPadraoPorMatricula(matricula);
            return ResponseEntity.ok("Janela 07h–17h aplicada para a matrícula " + matricula);
        }

        @PostMapping("/lote")
        public ResponseEntity<String> aplicarJanelaPadraoLote(
                @RequestBody EmpregadosRemotosRequest request) {

            int sucesso = logonHoursService.aplicarJanelaPadraoTodos(request.matriculas());

            return ResponseEntity.ok(
                    "Janela 07h–17h aplicada para " + sucesso + " matrículas."
            );
        }    
    
}