package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.StatusItem;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.modules.talao.model.TipoEnvolvido;
import com.demo.MVPGCM.modules.frota.model.TipoChecklist;
import com.demo.MVPGCM.modules.frota.model.TipoCombustivel;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Iterator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Controller dedicado para versao mobile simplificada.
 * Todas as rotas comecam com /mobile/*
 */
@Controller
@RequestMapping("/mobile")
public class MobileController {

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

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private ViaturaChecklistService checklistService;

    @Autowired
    private AbastecimentoService abastecimentoService;

    @Autowired
    private GrupoNaturezaService grupoNaturezaService;

    @Autowired
    private TalaoGuarnicaoService guarnicaoService;

    @Autowired
    private TalaoEnvolvidoService envolvidoService;

    @Autowired
    private TalaoAnexoService anexoService;

    @Autowired
    private NotificacaoService notificacaoService;

    @Autowired
    private TrocaPlantaoService trocaPlantaoService;

    @Autowired
    private com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository escalaItemRepository;

    @Autowired
    private com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository escalaRepository;

    private static final int MAX_IMAGE_WIDTH = 800;
    private static final float COMPRESSION_QUALITY = 0.65f;

    // ==================== HOME ====================

    @GetMapping
    public String home(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Gcm gcm = usuario.getGcm();

        model.addAttribute("currentPage", "home");
        model.addAttribute("usuario", usuario);
        model.addAttribute("gcm", gcm);

        // Taloes em aberto do agente
        List<Talao> abertos = talaoService.listarAbertosDoOperador(usuario.getId());
        model.addAttribute("taloesAbertos", abertos);
        model.addAttribute("totalAbertos", abertos.size());

        // Estatisticas do mes
        model.addAttribute("totalTaloesMes", talaoService.contarPorOperadorNoMes(usuario.getId()));

        // Proximos servicos (se tiver GCM vinculado)
        if (gcm != null) {
            try {
                model.addAttribute("proximosServicos", escalaService.getProximosServicosDoGcm(gcm.getId(), 3));
            } catch (Exception e) {
                // Escala pode nao existir
                model.addAttribute("proximosServicos", List.of());
            }
        }

        return "mobile/index";
    }

    // ==================== TALAO ====================

    @GetMapping("/talao")
    public String listarTaloes(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "talao");
        model.addAttribute("taloesAbertos", talaoService.listarAbertosDoOperador(usuario.getId()));

        // Historico recente (ultimos 7 dias)
        LocalDate dataInicio = LocalDate.now().minusDays(7);
        Page<Talao> recentes = talaoService.buscarPorOperadorEPeriodo(
            usuario.getId(), dataInicio, LocalDate.now(), PageRequest.of(page, 10));
        model.addAttribute("taloesRecentes", recentes);

        return "mobile/talao/lista";
    }

    @GetMapping("/talao/novo")
    public String novoTalao(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Gcm gcmLogado = usuario.getGcm();

        model.addAttribute("currentPage", "talao");
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("usuario", usuario);
        model.addAttribute("gcmLogado", gcmLogado);

        return "mobile/talao/novo";
    }

    @PostMapping("/talao/novo")
    public String criarTalao(@RequestParam Long naturezaId,
                             @RequestParam String local,
                             @RequestParam(required = false) Long viaturaId,
                             @RequestParam(required = false) Long gcmSolicitanteId,
                             @RequestParam(required = false) Integer kmInicial,
                             @RequestParam(required = false) String latitude,
                             @RequestParam(required = false) String longitude,
                             @RequestParam(required = false) String narrativa,
                             @RequestParam(required = false) String encaminhamento,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);

            Talao talao = new Talao();
            talao.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
            talao.setLocal(local);
            talao.setOperador(usuario);

            if (viaturaId != null) {
                talao.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
            }
            if (gcmSolicitanteId != null) {
                talao.setGcmSolicitante(gcmService.buscarPorId(gcmSolicitanteId).orElse(null));
            }
            if (kmInicial != null) {
                talao.setKmInicial(kmInicial);
            }
            if (latitude != null && !latitude.isEmpty()) {
                try {
                    talao.setLatitude(Double.parseDouble(latitude));
                } catch (NumberFormatException e) {
                    // Ignora se nao for numero valido
                }
            }
            if (longitude != null && !longitude.isEmpty()) {
                try {
                    talao.setLongitude(Double.parseDouble(longitude));
                } catch (NumberFormatException e) {
                    // Ignora se nao for numero valido
                }
            }
            if (narrativa != null && !narrativa.trim().isEmpty()) {
                talao.setNarrativa(narrativa.trim());
            }
            if (encaminhamento != null && !encaminhamento.trim().isEmpty()) {
                talao.setEncaminhamento(encaminhamento.trim());
            }

            Talao salvo = talaoService.abrir(talao);
            attr.addFlashAttribute("mensagem", "Talao " + salvo.getNumero() + " aberto com sucesso!");
            return "redirect:/mobile/talao/" + salvo.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/mobile/talao/novo";
        }
    }

    @GetMapping("/talao/{id}")
    public String atenderTalao(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model, RedirectAttributes attr) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Optional<Talao> talaoOpt = talaoService.buscarPorId(id);

        if (talaoOpt.isEmpty() || !podeAcessar(talaoOpt.get(), usuario)) {
            attr.addFlashAttribute("erro", "Talao nao encontrado ou acesso negado");
            return "redirect:/mobile/talao";
        }

        Talao talao = talaoOpt.get();
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talao);

        // Dados para edicao
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());

        // Guarnicao, envolvidos e anexos
        model.addAttribute("guarnicao", guarnicaoService.listarPorTalao(id));
        model.addAttribute("envolvidos", envolvidoService.listarPorTalao(id));
        model.addAttribute("anexos", anexoService.listarPorTalao(id));

        // Tipos de envolvido
        model.addAttribute("tiposEnvolvido", TipoEnvolvido.values());

        return "mobile/talao/atendimento";
    }

    @GetMapping("/talao/{id}/fechar")
    public String formFecharTalao(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model, RedirectAttributes attr) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Optional<Talao> talaoOpt = talaoService.buscarPorId(id);

        if (talaoOpt.isEmpty() || !podeAcessar(talaoOpt.get(), usuario)) {
            attr.addFlashAttribute("erro", "Talao nao encontrado ou acesso negado");
            return "redirect:/mobile/talao";
        }

        Talao talao = talaoOpt.get();
        if (talao.getStatus() != com.demo.MVPGCM.modules.talao.model.StatusTalao.ABERTO) {
            attr.addFlashAttribute("erro", "Este talao ja esta fechado");
            return "redirect:/mobile/talao";
        }

        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talao);

        return "mobile/talao/fechar";
    }

    @PostMapping("/talao/{id}/fechar")
    public String fecharTalao(@PathVariable Long id,
                              @RequestParam(required = false) String narrativa,
                              @RequestParam(required = false) Integer kmFinal,
                              @RequestParam(required = false) String encaminhamento,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            Optional<Talao> talaoOpt = talaoService.buscarPorId(id);

            if (talaoOpt.isEmpty() || !podeAcessar(talaoOpt.get(), usuario)) {
                attr.addFlashAttribute("erro", "Talao nao encontrado ou acesso negado");
                return "redirect:/mobile/talao";
            }

            // Atualizar narrativa e encaminhamento antes de fechar
            Talao talao = talaoOpt.get();
            if (narrativa != null && !narrativa.isEmpty()) {
                talao.setNarrativa(narrativa);
            }
            if (encaminhamento != null && !encaminhamento.isEmpty()) {
                talao.setEncaminhamento(encaminhamento);
            }
            talaoService.salvar(talao);

            // Fechar o talao
            talaoService.fechar(id, kmFinal, null);
            attr.addFlashAttribute("mensagem", "Talao fechado com sucesso!");
            return "redirect:/mobile/talao";
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/mobile/talao/" + id;
        }
    }

    @PostMapping("/talao/{id}/atualizar")
    public String atualizarTalao(@PathVariable Long id,
                                 @RequestParam(required = false) Long naturezaId,
                                 @RequestParam(required = false) String local,
                                 @RequestParam(required = false) Long viaturaId,
                                 @RequestParam(required = false) Long gcmId,
                                 @RequestParam(required = false) Integer kmInicial,
                                 @RequestParam(required = false) String narrativa,
                                 @RequestParam(required = false) String encaminhamento,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            Optional<Talao> talaoOpt = talaoService.buscarPorId(id);

            if (talaoOpt.isEmpty() || !podeAcessar(talaoOpt.get(), usuario)) {
                attr.addFlashAttribute("erro", "Talao nao encontrado ou acesso negado");
                return "redirect:/mobile/talao";
            }

            Talao talao = talaoOpt.get();

            // Atualizar campos se fornecidos
            if (naturezaId != null) {
                talao.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
            }
            if (local != null && !local.isEmpty()) {
                talao.setLocal(local);
            }
            if (viaturaId != null) {
                talao.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
            }
            if (gcmId != null) {
                talao.setGcmSolicitante(gcmService.buscarPorId(gcmId).orElse(null));
            }
            if (kmInicial != null) {
                talao.setKmInicial(kmInicial);
            }
            if (narrativa != null) {
                talao.setNarrativa(narrativa);
            }
            if (encaminhamento != null) {
                talao.setEncaminhamento(encaminhamento);
            }

            talaoService.salvar(talao);
            attr.addFlashAttribute("mensagem", "Talao atualizado com sucesso!");
            return "redirect:/mobile/talao/" + id;
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/mobile/talao/" + id;
        }
    }

    // ==================== ESCALA ====================

    @GetMapping("/escala")
    public String minhaEscala(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam(required = false) Integer mes,
                              @RequestParam(required = false) Integer ano,
                              Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Gcm gcm = usuario.getGcm();

        model.addAttribute("currentPage", "escala");
        model.addAttribute("usuario", usuario);

        if (gcm == null) {
            model.addAttribute("semVinculo", true);
            return "mobile/escala/minha";
        }

        // Mes/ano atual se nao informado
        YearMonth mesAno = YearMonth.now();
        if (mes != null && ano != null) {
            mesAno = YearMonth.of(ano, mes);
        }

        model.addAttribute("mesAtual", mesAno.getMonthValue());
        model.addAttribute("anoAtual", mesAno.getYear());
        model.addAttribute("gcm", gcm);

        // Buscar escala do GCM para o mes
        try {
            List<EscalaItem> meusServicos = escalaService.getServicosDoGcmNoMes(gcm.getId(), mesAno.getMonthValue(), mesAno.getYear());
            model.addAttribute("meusServicos", meusServicos);
        } catch (Exception e) {
            model.addAttribute("meusServicos", List.of());
        }

        return "mobile/escala/minha";
    }

    // ==================== HISTORICO ====================

    @GetMapping("/historico")
    public String historico(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "historico");

        // Filtros padrao: ultimos 30 dias
        if (dataInicio == null) dataInicio = LocalDate.now().minusDays(30);
        if (dataFim == null) dataFim = LocalDate.now();

        Page<Talao> taloes = talaoService.buscarPorOperadorEPeriodo(
            usuario.getId(), dataInicio, dataFim, PageRequest.of(page, 15));

        model.addAttribute("taloes", taloes);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "mobile/historico/lista";
    }

    // ==================== PERFIL ====================

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "perfil");
        model.addAttribute("usuario", usuario);
        model.addAttribute("gcm", usuario.getGcm());

        // Estatisticas do agente
        model.addAttribute("totalTaloesMes", talaoService.contarPorOperadorNoMes(usuario.getId()));

        return "mobile/perfil/index";
    }

    // ==================== FROTA ====================

    @GetMapping("/frota")
    public String frota(Model model) {
        model.addAttribute("currentPage", "frota");
        return "mobile/frota/index";
    }

    // ==================== CHECKLIST ====================

    @GetMapping("/checklist")
    public String listarChecklists(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "checklist");
        model.addAttribute("checklists", checklistService.listarPorResponsavel(usuario.getId()));

        return "mobile/checklist/lista";
    }

    @GetMapping("/checklist/novo")
    public String novoChecklist(Model model) {
        model.addAttribute("currentPage", "checklist");
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        return "mobile/checklist/novo";
    }

    @PostMapping("/checklist/salvar")
    public String salvarChecklist(@RequestParam Long viaturaId,
                                  @RequestParam String tipo,
                                  @RequestParam Integer kmRegistrado,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String pneus,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String farois,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String lanternas,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String retrovisores,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String lataria,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String vidros,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String giroflex,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String sirene,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String estepe,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String macaco,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String triangulo,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String extintor,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String documentos,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String limpezaInterna,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String limpezaExterna,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String arCondicionado,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String radio,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String nivelCombustivel,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String nivelOleo,
                                  @RequestParam(defaultValue = "NAO_VERIFICADO") String nivelAgua,
                                  @RequestParam(defaultValue = "false") boolean possuiAvaria,
                                  @RequestParam(required = false) String descricaoAvaria,
                                  @RequestParam(required = false) MultipartFile foto,
                                  @RequestParam(required = false) String observacoes,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            Viatura viatura = viaturaService.buscarPorId(viaturaId)
                .orElseThrow(() -> new RuntimeException("Viatura nao encontrada"));

            ViaturaChecklist checklist = new ViaturaChecklist();
            checklist.setViatura(viatura);
            checklist.setTipo(TipoChecklist.valueOf(tipo));
            checklist.setKmRegistrado(kmRegistrado);
            checklist.setResponsavel(usuario);
            checklist.setDataHora(java.time.LocalDateTime.now());

            // Itens do checklist
            checklist.setPneus(StatusItem.valueOf(pneus));
            checklist.setFarois(StatusItem.valueOf(farois));
            checklist.setLanternas(StatusItem.valueOf(lanternas));
            checklist.setRetrovisores(StatusItem.valueOf(retrovisores));
            checklist.setLataria(StatusItem.valueOf(lataria));
            checklist.setVidros(StatusItem.valueOf(vidros));
            checklist.setGiroflex(StatusItem.valueOf(giroflex));
            checklist.setSirene(StatusItem.valueOf(sirene));
            checklist.setEstepe(StatusItem.valueOf(estepe));
            checklist.setMacaco(StatusItem.valueOf(macaco));
            checklist.setTriangulo(StatusItem.valueOf(triangulo));
            checklist.setExtintor(StatusItem.valueOf(extintor));
            checklist.setDocumentos(StatusItem.valueOf(documentos));
            checklist.setLimpezaInterna(StatusItem.valueOf(limpezaInterna));
            checklist.setLimpezaExterna(StatusItem.valueOf(limpezaExterna));
            checklist.setArCondicionado(StatusItem.valueOf(arCondicionado));
            checklist.setRadio(StatusItem.valueOf(radio));
            checklist.setNivelCombustivel(StatusItem.valueOf(nivelCombustivel));
            checklist.setNivelOleo(StatusItem.valueOf(nivelOleo));
            checklist.setNivelAgua(StatusItem.valueOf(nivelAgua));

            // Avaria
            checklist.setPossuiAvaria(possuiAvaria);
            if (possuiAvaria && descricaoAvaria != null) {
                checklist.setDescricaoAvaria(descricaoAvaria);
            }

            // Foto da avaria
            if (foto != null && !foto.isEmpty()) {
                byte[] fotoComprimida = comprimirImagem(foto);
                checklist.setFotoAvaria(fotoComprimida);
                checklist.setFotoNome(foto.getOriginalFilename());
                checklist.setFotoTipo(foto.getContentType());
            }

            // Observacoes
            if (observacoes != null && !observacoes.trim().isEmpty()) {
                checklist.setObservacoes(observacoes);
            }

            ViaturaChecklist salvo = checklistService.salvar(checklist);
            attr.addFlashAttribute("mensagem", "Checklist registrado com sucesso!");
            return "redirect:/mobile/checklist/" + salvo.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar checklist: " + e.getMessage());
            return "redirect:/mobile/checklist/novo";
        }
    }

    @GetMapping("/checklist/{id}")
    public String verChecklist(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model, RedirectAttributes attr) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Optional<ViaturaChecklist> checklistOpt = checklistService.buscarPorId(id);

        if (checklistOpt.isEmpty() || !podeAcessarChecklist(checklistOpt.get(), usuario)) {
            attr.addFlashAttribute("erro", "Checklist nao encontrado ou acesso negado");
            return "redirect:/mobile/checklist";
        }

        model.addAttribute("currentPage", "checklist");
        model.addAttribute("checklist", checklistOpt.get());

        return "mobile/checklist/ver";
    }

    // ==================== ABASTECIMENTO ====================

    @GetMapping("/abastecimento")
    public String listarAbastecimentos(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "abastecimento");
        model.addAttribute("abastecimentos", abastecimentoService.listarPorResponsavel(usuario.getId()));

        return "mobile/abastecimento/lista";
    }

    @GetMapping("/abastecimento/novo")
    public String novoAbastecimento(Model model) {
        model.addAttribute("currentPage", "abastecimento");
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tiposCombustivel", TipoCombustivel.values());
        return "mobile/abastecimento/novo";
    }

    @PostMapping("/abastecimento/salvar")
    public String salvarAbastecimento(@RequestParam Long viaturaId,
                                      @RequestParam Integer kmAtual,
                                      @RequestParam String tipoCombustivel,
                                      @RequestParam BigDecimal litros,
                                      @RequestParam(required = false) BigDecimal valorTotal,
                                      @RequestParam(required = false) String posto,
                                      @RequestParam(required = false) MultipartFile fotoFile,
                                      @RequestParam(required = false) String observacao,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            Viatura viatura = viaturaService.buscarPorId(viaturaId)
                .orElseThrow(() -> new RuntimeException("Viatura nao encontrada"));

            Abastecimento abastecimento = new Abastecimento();
            abastecimento.setViatura(viatura);
            abastecimento.setKmAtual(kmAtual);
            abastecimento.setTipoCombustivel(TipoCombustivel.valueOf(tipoCombustivel));
            abastecimento.setLitros(litros);
            abastecimento.setValorTotal(valorTotal);
            abastecimento.setPosto(posto);
            abastecimento.setObservacao(observacao);
            abastecimento.setDataHora(java.time.LocalDateTime.now());
            abastecimento.setResponsavel(usuario);

            // Foto do comprovante
            if (fotoFile != null && !fotoFile.isEmpty()) {
                byte[] fotoComprimida = comprimirImagem(fotoFile);
                abastecimento.setFotoComprovante(fotoComprimida);
                abastecimento.setFotoNome(fotoFile.getOriginalFilename());
                abastecimento.setFotoTipo(fotoFile.getContentType());
            }

            Abastecimento salvo = abastecimentoService.salvar(abastecimento);
            attr.addFlashAttribute("mensagem", "Abastecimento registrado com sucesso!");
            return "redirect:/mobile/abastecimento/" + salvo.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao registrar abastecimento: " + e.getMessage());
            return "redirect:/mobile/abastecimento/novo";
        }
    }

    @GetMapping("/abastecimento/{id}")
    public String verAbastecimento(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model, RedirectAttributes attr) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Optional<Abastecimento> abastOpt = abastecimentoService.buscarPorId(id);

        if (abastOpt.isEmpty() || !podeAcessarAbastecimento(abastOpt.get(), usuario)) {
            attr.addFlashAttribute("erro", "Abastecimento nao encontrado ou acesso negado");
            return "redirect:/mobile/abastecimento";
        }

        model.addAttribute("currentPage", "abastecimento");
        model.addAttribute("abastecimento", abastOpt.get());

        return "mobile/abastecimento/ver";
    }

    // ==================== NOTIFICACOES ====================

    @GetMapping("/notificacoes")
    public String notificacoes(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);

        model.addAttribute("currentPage", "notificacoes");
        model.addAttribute("usuario", usuario);
        model.addAttribute("notificacoes", notificacaoService.listarPorUsuario(usuario));
        model.addAttribute("naoLidas", notificacaoService.contarNaoLidas(usuario));

        return "mobile/notificacoes/lista";
    }

    @GetMapping("/notificacoes/count")
    @ResponseBody
    public ResponseEntity<?> contarNotificacoesNaoLidas(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            long count = notificacaoService.contarNaoLidas(usuario);
            return ResponseEntity.ok(java.util.Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.Map.of("count", 0));
        }
    }

    @PostMapping("/notificacoes/{id}/ler")
    @ResponseBody
    public ResponseEntity<?> marcarNotificacaoComoLida(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserDetails userDetails) {
        try {
            notificacaoService.marcarComoLida(id);
            return ResponseEntity.ok(java.util.Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("success", false, "error", e.getMessage()));
        }
    }

    @PostMapping("/notificacoes/ler-todas")
    @ResponseBody
    public ResponseEntity<?> marcarTodasNotificacoesComoLidas(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            int marcadas = notificacaoService.marcarTodasComoLidas(usuario);
            return ResponseEntity.ok(java.util.Map.of("success", true, "marcadas", marcadas));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("success", false, "error", e.getMessage()));
        }
    }

    // ==================== TROCAS DE PLANTAO ====================

    @GetMapping("/trocas")
    public String trocas(@AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam(defaultValue = "minhas") String aba,
                         Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Gcm gcm = usuario.getGcm();

        model.addAttribute("currentPage", "trocas");
        model.addAttribute("usuario", usuario);
        model.addAttribute("abaAtiva", aba);

        if (gcm == null) {
            model.addAttribute("semVinculo", true);
            return "mobile/trocas/lista";
        }

        // Minhas solicitacoes (onde sou solicitante)
        List<TrocaPlantao> minhasSolicitacoes = trocaPlantaoService.listarSolicitacoesPorGcm(gcm);
        model.addAttribute("minhasSolicitacoes", minhasSolicitacoes);

        // Trocas para responder (onde sou substituto e esta PENDENTE)
        List<TrocaPlantao> paraResponder = trocaPlantaoService.listarPendentesParaGcm(gcm);
        model.addAttribute("paraResponder", paraResponder);
        model.addAttribute("trocasPendentes", paraResponder.size());

        // Para supervisores: trocas aguardando aprovacao
        if (podeAprovarTrocas(usuario)) {
            List<TrocaPlantao> aguardandoAprovacao = trocaPlantaoService.listarAguardandoAprovacao();
            model.addAttribute("aguardandoAprovacao", aguardandoAprovacao);
            model.addAttribute("podeAprovar", true);
        }

        return "mobile/trocas/lista";
    }

    @GetMapping("/trocas/{id}")
    public String verTroca(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model, RedirectAttributes attr) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Optional<TrocaPlantao> trocaOpt = trocaPlantaoService.buscarPorId(id);

        if (trocaOpt.isEmpty()) {
            attr.addFlashAttribute("erro", "Troca nao encontrada");
            return "redirect:/mobile/trocas";
        }

        TrocaPlantao troca = trocaOpt.get();
        Gcm gcmUsuario = usuario.getGcm();

        model.addAttribute("currentPage", "trocas");
        model.addAttribute("troca", troca);
        model.addAttribute("usuario", usuario);

        // Verificar se usuario pode executar acoes
        boolean isSolicitante = gcmUsuario != null && troca.getSolicitante() != null &&
                               gcmUsuario.getId().equals(troca.getSolicitante().getId());
        boolean isSubstituto = gcmUsuario != null && troca.getSubstituto() != null &&
                              gcmUsuario.getId().equals(troca.getSubstituto().getId());
        boolean podeAprovar = podeAprovarTrocas(usuario);

        model.addAttribute("isSolicitante", isSolicitante);
        model.addAttribute("isSubstituto", isSubstituto);
        model.addAttribute("podeAprovar", podeAprovar);

        // Pode aceitar/recusar se for substituto e status PENDENTE
        model.addAttribute("podeResponder", isSubstituto && troca.isPendente());

        // Pode aprovar/rejeitar se for supervisor e status ACEITA_SUBSTITUTO
        model.addAttribute("podeAvaliar", podeAprovar && troca.isAguardandoAprovacao());

        // Pode cancelar se for solicitante e nao aprovada ainda
        model.addAttribute("podeCancelar", isSolicitante && troca.isPodeCancelar());

        return "mobile/trocas/ver";
    }

    @PostMapping("/trocas/{id}/aceitar")
    public String aceitarTroca(@PathVariable Long id,
                               @RequestParam(required = false) String observacao,
                               RedirectAttributes attr) {
        try {
            trocaPlantaoService.aceitar(id, observacao);
            attr.addFlashAttribute("mensagem", "Troca aceita com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/mobile/trocas/" + id;
    }

    @PostMapping("/trocas/{id}/recusar")
    public String recusarTroca(@PathVariable Long id,
                               @RequestParam(required = false) String observacao,
                               RedirectAttributes attr) {
        try {
            trocaPlantaoService.recusarSubstituto(id, observacao);
            attr.addFlashAttribute("mensagem", "Troca recusada");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/mobile/trocas";
    }

    @PostMapping("/trocas/{id}/aprovar")
    public String aprovarTroca(@PathVariable Long id,
                               @RequestParam(required = false) String observacao,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            if (!podeAprovarTrocas(usuario)) {
                attr.addFlashAttribute("erro", "Sem permissao para aprovar trocas");
                return "redirect:/mobile/trocas/" + id;
            }
            trocaPlantaoService.aprovar(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca aprovada com sucesso! A escala foi atualizada.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/mobile/trocas/" + id;
    }

    @PostMapping("/trocas/{id}/rejeitar")
    public String rejeitarTroca(@PathVariable Long id,
                                @RequestParam(required = false) String observacao,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            if (!podeAprovarTrocas(usuario)) {
                attr.addFlashAttribute("erro", "Sem permissao para rejeitar trocas");
                return "redirect:/mobile/trocas/" + id;
            }
            trocaPlantaoService.rejeitar(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca rejeitada");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/mobile/trocas";
    }

    @PostMapping("/trocas/{id}/cancelar")
    public String cancelarTroca(@PathVariable Long id, RedirectAttributes attr) {
        try {
            trocaPlantaoService.cancelar(id);
            attr.addFlashAttribute("mensagem", "Solicitacao cancelada");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/mobile/trocas";
    }

    @GetMapping("/trocas/nova")
    public String novaTroca(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = getUsuarioLogado(userDetails);
        Gcm gcm = usuario.getGcm();

        model.addAttribute("currentPage", "trocas");
        model.addAttribute("usuario", usuario);

        if (gcm == null) {
            model.addAttribute("semVinculo", true);
            return "mobile/trocas/nova";
        }

        model.addAttribute("gcm", gcm);

        // Buscar escalas publicadas do turno do GCM (mes atual e proximo)
        List<Escala> escalas = escalaRepository.findEscalasPublicadasRecentes();
        model.addAttribute("escalas", escalas);

        // Buscar todos os GCMs ativos para escolha de substituto
        List<Gcm> gcms = gcmService.listarAtivos();
        // Remover o proprio GCM da lista
        gcms.removeIf(g -> g.getId().equals(gcm.getId()));
        model.addAttribute("gcms", gcms);

        return "mobile/trocas/nova";
    }

    @GetMapping("/trocas/dias-servico")
    @ResponseBody
    public ResponseEntity<?> diasServicoGcm(@RequestParam Long escalaId,
                                             @RequestParam Long gcmId) {
        try {
            Escala escala = escalaRepository.findById(escalaId)
                .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

            Gcm gcm = gcmService.buscarPorId(gcmId)
                .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

            // Buscar apenas dias de SERVICO do GCM nesta escala
            List<EscalaItem> servicos = escalaItemRepository.findByEscalaAndGcmAndTipo(
                escala, gcm, TipoEscalaItem.SERVICO);

            // Verificar quais datas ja tem troca ativa
            List<java.util.Map<String, Object>> diasDisponiveis = new java.util.ArrayList<>();
            for (EscalaItem item : servicos) {
                // Ignorar datas passadas
                if (item.getData().isBefore(LocalDate.now())) {
                    continue;
                }

                java.util.Map<String, Object> dia = new java.util.LinkedHashMap<>();
                dia.put("data", item.getData().toString());
                dia.put("diaSemana", item.getData().getDayOfWeek().getDisplayName(
                    java.time.format.TextStyle.SHORT, new java.util.Locale("pt", "BR")));
                dia.put("diaFormatado", item.getData().format(
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM")));

                diasDisponiveis.add(dia);
            }

            return ResponseEntity.ok(java.util.Map.of(
                "success", true,
                "dias", diasDisponiveis,
                "turno", escala.getTurno().getNome(),
                "mesAno", escala.getMesAnoFormatado()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/trocas/solicitar")
    public String solicitarTroca(@RequestParam Long escalaId,
                                  @RequestParam Long substitutoId,
                                  @RequestParam(required = false) List<String> datas,
                                  @RequestParam(required = false) String motivo,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes attr) {
        try {
            Usuario usuario = getUsuarioLogado(userDetails);
            Gcm gcm = usuario.getGcm();

            if (gcm == null) {
                attr.addFlashAttribute("erro", "Seu usuario nao esta vinculado a um agente GCM");
                return "redirect:/mobile/trocas";
            }

            if (datas == null || datas.isEmpty()) {
                attr.addFlashAttribute("erro", "Selecione pelo menos uma data para trocar");
                return "redirect:/mobile/trocas/nova";
            }

            // Converter strings para LocalDate
            List<LocalDate> datasConvertidas = new java.util.ArrayList<>();
            for (String dataStr : datas) {
                datasConvertidas.add(LocalDate.parse(dataStr));
            }

            // Solicitar troca com multiplas datas
            TrocaPlantao troca = trocaPlantaoService.solicitarMultiplasDatas(
                escalaId, gcm.getId(), substitutoId, datasConvertidas, motivo, usuario);

            attr.addFlashAttribute("mensagem", "Solicitacao de troca enviada com sucesso!");
            return "redirect:/mobile/trocas/" + troca.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/mobile/trocas/nova";
        }
    }

    // ==================== HELPERS ====================

    private boolean podeAprovarTrocas(Usuario usuario) {
        Perfil perfil = usuario.getPerfil();
        return perfil == Perfil.ADMIN || perfil == Perfil.COMANDANTE ||
               perfil == Perfil.SUBCOMANDANTE || perfil == Perfil.INSPETOR;
    }

    /**
     * Comprime e redimensiona a imagem para economizar espaco
     */
    private byte[] comprimirImagem(MultipartFile file) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));

        if (originalImage == null) {
            return file.getBytes();
        }

        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        int newWidth = originalWidth;
        int newHeight = originalHeight;

        if (originalWidth > MAX_IMAGE_WIDTH) {
            newWidth = MAX_IMAGE_WIDTH;
            newHeight = (int) (originalHeight * ((double) MAX_IMAGE_WIDTH / originalWidth));
        }

        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, newWidth, newHeight);
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");

        if (writers.hasNext()) {
            ImageWriter writer = writers.next();
            ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream);
            writer.setOutput(ios);

            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(COMPRESSION_QUALITY);

            writer.write(null, new IIOImage(resizedImage, null, null), param);
            writer.dispose();
            ios.close();
        } else {
            ImageIO.write(resizedImage, "jpg", outputStream);
        }

        return outputStream.toByteArray();
    }

    private Usuario getUsuarioLogado(UserDetails userDetails) {
        return usuarioService.buscarPorLogin(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));
    }

    private boolean podeAcessar(Talao talao, Usuario usuario) {
        if (usuario.getPerfil() == Perfil.ADMIN) return true;
        return talao.getOperador() != null &&
               talao.getOperador().getId().equals(usuario.getId());
    }

    private boolean podeAcessarChecklist(ViaturaChecklist checklist, Usuario usuario) {
        if (usuario.getPerfil() == Perfil.ADMIN) return true;
        return checklist.getResponsavel() != null &&
               checklist.getResponsavel().getId().equals(usuario.getId());
    }

    private boolean podeAcessarAbastecimento(Abastecimento abastecimento, Usuario usuario) {
        if (usuario.getPerfil() == Perfil.ADMIN) return true;
        return abastecimento.getResponsavel() != null &&
               abastecimento.getResponsavel().getId().equals(usuario.getId());
    }
}
