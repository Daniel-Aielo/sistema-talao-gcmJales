package com.demo.MVPGCM.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller legado - redireciona para o módulo Gestão Operacional.
 * O dashboard foi movido para /gestao/taloes.
 */
@Controller
public class DashboardController {

    @GetMapping("/")
    public String dashboard() {
        return "redirect:/gestao/taloes";
    }
}
