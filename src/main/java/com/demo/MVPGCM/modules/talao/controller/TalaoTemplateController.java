package com.demo.MVPGCM.modules.talao.controller;
import com.demo.MVPGCM.modules.talao.service.TalaoTemplateService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.service.NaturezaService;
import com.demo.MVPGCM.service.UsuarioService;

import com.demo.MVPGCM.modules.talao.model.TalaoTemplate;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/templates")
public class TalaoTemplateController {

    @Autowired
    private TalaoTemplateService templateService;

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
        model.addAttribute("currentPage", "templates");
        model.addAttribute("templates", templateService.listarTodos());
        return "templates/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "templates");
        model.addAttribute("template", new TalaoTemplate());
        model.addAttribute("naturezas", toNaturezasJson(naturezaService.listarAtivas()));
        model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));
        return "templates/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam String nome,
                         @RequestParam(required = false) String descricao,
                         @RequestParam(required = false) Long naturezaId,
                         @RequestParam(required = false) Long viaturaId,
                         @RequestParam(required = false) Long gcmId,
                         @RequestParam(required = false) String localPadrao,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        templateService.salvar(nome, descricao, naturezaId, viaturaId, gcmId, localPadrao, usuario);
        redirectAttributes.addFlashAttribute("mensagem", "Template criado com sucesso!");
        return "redirect:/templates";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TalaoTemplate> templateOpt = templateService.buscarPorId(id);
        if (templateOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Template nao encontrado");
            return "redirect:/templates";
        }

        model.addAttribute("currentPage", "templates");
        model.addAttribute("template", templateOpt.get());
        model.addAttribute("naturezas", toNaturezasJson(naturezaService.listarAtivas()));
        model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));
        return "templates/form";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String descricao,
                            @RequestParam(required = false) Long naturezaId,
                            @RequestParam(required = false) Long viaturaId,
                            @RequestParam(required = false) Long gcmId,
                            @RequestParam(required = false) String localPadrao,
                            RedirectAttributes redirectAttributes) {

        templateService.atualizar(id, nome, descricao, naturezaId, viaturaId, gcmId, localPadrao);
        redirectAttributes.addFlashAttribute("mensagem", "Template atualizado com sucesso!");
        return "redirect:/templates";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template ativado!");
        return "redirect:/templates";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template desativado!");
        return "redirect:/templates";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template excluido!");
        return "redirect:/templates";
    }

    /**
     * Converte lista de Naturezas para payload simples (compatível com JS inline no Thymeleaf).
     */
    private List<Map<String, Object>> toNaturezasJson(List<com.demo.MVPGCM.model.Natureza> naturezas) {
        return naturezas.stream().map(n -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", n.getId());
            map.put("descricao", n.getDescricao());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * Converte lista de Viaturas para payload simples (evita serialização de entidades JPA completas).
     */
    private List<Map<String, Object>> toViaturasJson(List<com.demo.MVPGCM.modules.frota.model.Viatura> viaturas) {
        return viaturas.stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getId());
            map.put("prefixo", v.getPrefixo());
            map.put("placa", v.getPlaca());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * Converte lista de GCMs para payload simples (evita lazy proxies, campos pesados e loops de referência).
     */
    private List<Map<String, Object>> toGcmsJson(List<com.demo.MVPGCM.modules.efetivo.model.Gcm> gcms) {
        return gcms.stream().map(g -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", g.getId());
            map.put("nome", g.getNome());
            map.put("matricula", g.getMatricula());
            return map;
        }).collect(Collectors.toList());
    }
}
