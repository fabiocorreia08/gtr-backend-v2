package br.gov.cmb.gtr.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.dto.EmpregadoDto;
import br.gov.cmb.gtr.service.EmpregadoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/empregados")
@RequiredArgsConstructor
public class EmpregadoController {

    private final EmpregadoService empregadoService;

    @GetMapping
    public List<EmpregadoDto> buscarTodos() {
        return empregadoService.buscarTodos()
                .stream()
                .map(e -> new EmpregadoDto(e.getMatricula(), e.getNome(), e.getSigla(), e.getSituacao()))
                .toList();
    }
  
}