package br.gov.cmb.gtr.controller;

import java.util.Optional;

import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final Optional<BuildProperties> buildProperties;

    @GetMapping("/")
    public String index(Model model) {
        String version = buildProperties
                .map(BuildProperties::getVersion)
                .orElse("dev"); // valor padrão para testes

        model.addAttribute("version", version);
        return "index";
    }
}