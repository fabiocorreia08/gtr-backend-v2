package br.gov.cmb.gtr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.service.RelatorioService;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    @Autowired
    private RelatorioService service;

    @GetMapping("/empregados/{formato}")
    public ResponseEntity<?> gerar(@PathVariable String formato) {
        try {
            byte[] relatorio = service.gerarRelatorio(formato);

            String contentType = formato.equals("pdf") ? "application/pdf" : "application/vnd.ms-excel";

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=relatorio." + formato)
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(relatorio);

        } catch (Exception e) {
            // imprime no log do container
            e.printStackTrace();

            // devolve a mensagem real no Postman
            return ResponseEntity.status(500).body("Erro ao gerar relatório: " + e.getMessage());
        }
    }
}