package br.gov.cmb.gtr.controller;

import br.gov.cmb.gtr.scheduler.RotinaSchedulerFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/scheduler")
public class SchedulerController {

    private final RotinaSchedulerFacade facade;
  
    @PostMapping("/reload")
    public ResponseEntity<String> reload() {
        facade.atualizarCrons();
        return ResponseEntity.ok("Schedulers recarregados com sucesso!");
    }
}