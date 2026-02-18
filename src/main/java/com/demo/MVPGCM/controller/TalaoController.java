package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/talao")
public class TalaoController {

    @Autowired
    private TalaoService talaoService;

    @Autowired
    private NaturezaService naturezaService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "talao");
        model.addAttribute("taloes", talaoService.listarTodos());
        return "talao/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", new Talao());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());
        return "talao/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Talao talao,
                         @RequestParam Long naturezaId,
                         @RequestParam Long viaturaId,
                         @RequestParam Long gcmId,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        talao.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
        talao.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
        talao.setGcmSolicitante(gcmService.buscarPorId(gcmId).orElse(null));

        Usuario operador = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        talao.setOperador(operador);

        talaoService.abrir(talao);
        redirectAttributes.addFlashAttribute("mensagem", "Talao aberto com sucesso!");
        return "redirect:/";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talaoService.buscarPorId(id).orElse(null));
        return "talao/ver";
    }

    @GetMapping("/fechar/{id}")
    public String formFechar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talaoService.buscarPorId(id).orElse(null));
        return "talao/fechar";
    }

    @PostMapping("/fechar/{id}")
    public String fechar(@PathVariable Long id,
                         @RequestParam Integer kmFinal,
                         @RequestParam(required = false) String observacoes,
                         RedirectAttributes redirectAttributes) {

        talaoService.fechar(id, kmFinal, observacoes);
        redirectAttributes.addFlashAttribute("mensagem", "Talao fechado com sucesso!");
        return "redirect:/";
    }
}
