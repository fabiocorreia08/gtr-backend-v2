package br.gov.cmb.gtr.controller;

import br.gov.cmb.gtr.dto.ContaAdDto;
import br.gov.cmb.gtr.request.MatriculasRequest;
import br.gov.cmb.gtr.service.ContaAdService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas")
@RequiredArgsConstructor
public class ContaAdController {

    private final ContaAdService service;
   
    @PutMapping("/office/bloquear-lote")
    public ResponseEntity<List<ContaAdDto>> bloquearLote(@RequestBody MatriculasRequest req) {
        var lista = service.bloquearPorMatriculasOffice(req.matriculas());
        return lista.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(lista);
    }

    @PutMapping("/office/desbloquear-lote")
    public ResponseEntity<List<ContaAdDto>> desbloquearLote(@RequestBody MatriculasRequest req) {
        var lista = service.desbloquearPorMatriculasOffice(req.matriculas());
        return lista.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(lista);
    }
}