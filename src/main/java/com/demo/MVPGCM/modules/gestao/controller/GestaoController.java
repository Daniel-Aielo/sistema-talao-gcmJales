package com.demo.MVPGCM.modules.gestao.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller principal do módulo Gestão Operacional.
 * Redireciona para o submenu padrão (Talões).
 */
@Controller
@RequestMapping("/gestao")
public class GestaoController {

    @GetMapping
    public String index() {
        return "redirect:/gestao/taloes";
    }
}
