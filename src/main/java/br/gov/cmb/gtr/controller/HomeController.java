package br.gov.cmb.gtr.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.gov.cmb.gtr.config.ProjectVersionConfig;

@Controller
public class HomeController {

	private final ProjectVersionConfig versionConfig;

    public HomeController(ProjectVersionConfig versionConfig) {
        this.versionConfig = versionConfig;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("version", versionConfig.getProjeto());
        return "index";
    }

}