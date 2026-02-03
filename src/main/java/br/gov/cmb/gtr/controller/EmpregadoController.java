package br.gov.cmb.gtr.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.dto.EmpregadoDTO;
import br.gov.cmb.gtr.service.EmpregadoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/empregados")
@RequiredArgsConstructor
public class EmpregadoController {

    private final EmpregadoService service;

    @GetMapping
    public List<EmpregadoDTO> buscarTodos() {
        return service.buscarTodos()
                .stream()
                .map(e -> new EmpregadoDTO(e.getMatricula(), e.getSituacao()))
                .toList();
    }
  
}