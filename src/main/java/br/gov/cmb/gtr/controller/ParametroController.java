package br.gov.cmb.gtr.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.cmb.gtr.dto.ParametroDto;
import br.gov.cmb.gtr.model.Parametro;
import br.gov.cmb.gtr.service.ParametroService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
public class ParametroController {

    private final ParametroService service;
    
    @GetMapping
    public List<ParametroDto> buscarTodos() {
        return service.buscarTodos()
                .stream()
                .map(e -> new ParametroDto(
                        e.getId(),
                        e.getChave(),
                        e.getValor()
                ))
                .toList();
    }

    @PutMapping("/{chave}")
    public ResponseEntity<Parametro> alterarParametro(
            @PathVariable String chave,
            @RequestBody Parametro parametroAtualizado) {

        Parametro atualizado = service.alterarParametro(chave, parametroAtualizado);

        return ResponseEntity.ok(atualizado);
    }
}
