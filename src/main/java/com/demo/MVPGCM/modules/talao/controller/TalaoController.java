package com.demo.MVPGCM.modules.talao.controller;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;
import com.demo.MVPGCM.modules.talao.service.TalaoTemplateService;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;
import com.demo.MVPGCM.modules.talao.service.TalaoVinculoService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoGcmService;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.service.NaturezaService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.GrupoNaturezaService;

import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TalaoAnexo;
import com.demo.MVPGCM.modules.talao.model.TalaoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.TalaoGuarnicao;
import com.demo.MVPGCM.modules.talao.model.TalaoVinculo;
import com.demo.MVPGCM.modules.talao.model.TipoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.TipoVinculo;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.talao.model.ClassificacaoTalao;
import com.demo.MVPGCM.modules.corregedoria.model.TipoResultado;
import com.demo.MVPGCM.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/talao")
public class TalaoController {

    @Autowired
    private TalaoService talaoService;

    // === METODO AUXILIAR PARA VERIFICACAO DE ACESSO (IDOR PROTECTION) ===

    /**
     * Verifica se o usuario tem acesso ao talao.
     * ADMIN, COMANDANTE e SUBCOMANDANTE tem acesso a todos.
     * Usuarios do mesmo turno tem acesso aos taloes do turno.
     * Fallback: usuario acessa apenas seus proprios taloes.
     */
    private boolean podeAcessarTalao(Talao talao, Usuario usuario) {
        if (usuario == null || talao == null) return false;

        Perfil perfil = usuario.getPerfil();

        // ADMIN, COMANDANTE e SUBCOMANDANTE veem todos
        if (perfil == Perfil.ADMIN || perfil == Perfil.COMANDANTE || perfil == Perfil.SUBCOMANDANTE) {
            return true;
        }

        // Verificar se talao pertence ao proprio usuario
        if (talao.getOperador() != null && talao.getOperador().getId().equals(usuario.getId())) {
            return true;
        }

        // Verificar acesso por turno
        Optional<Gcm> gcmOpt = gcmService.buscarPorUsuarioId(usuario.getId());
        if (gcmOpt.isPresent()) {
            Long gcmId = gcmOpt.get().getId();
            Set<Long> turnosVisiveis = turnoGcmService.getTurnosVisiveis(gcmId, LocalDate.now());

            if (!turnosVisiveis.isEmpty()) {
                List<Long> usuariosDoTurno = turnosVisiveis.stream()
                    .flatMap(turnoId -> turnoGcmService.getUsuariosDoTurno(turnoId).stream())
                    .distinct()
                    .toList();

                if (talao.getOperador() != null && usuariosDoTurno.contains(talao.getOperador().getId())) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Verifica acesso e retorna true se negado (para uso em controllers)
     */
    private boolean verificarAcessoNegado(Long talaoId, UserDetails userDetails, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        Optional<Talao> talaoOpt = talaoService.buscarPorId(talaoId);

        if (talaoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Talao nao encontrado");
            return true;
        }

        if (!podeAcessarTalao(talaoOpt.get(), usuario)) {
            redirectAttributes.addFlashAttribute("erro", "Acesso negado a este talao");
            return true;
        }

        return false;
    }

    @Autowired
    private NaturezaService naturezaService;

    @Autowired
    private GrupoNaturezaService grupoNaturezaService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private TalaoAnexoService anexoService;

    @Autowired
    private TalaoTemplateService templateService;

    @Autowired
    private TalaoGuarnicaoService guarnicaoService;

    @Autowired
    private TalaoEnvolvidoService envolvidoService;

    @Autowired
    private TalaoVinculoService vinculoService;

    @Autowired
    private TurnoGcmService turnoGcmService;

    @GetMapping
    public String listar(
            @RequestParam(required = false) Long operadorId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String periodo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        // Flag para HTMX
        boolean isHtmxRequest = "true".equals(hxRequest);

        model.addAttribute("currentPage", "talao");

        // Verificar perfil do usuário logado
        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        Perfil perfil = usuarioLogado != null ? usuarioLogado.getPerfil() : null;

        // ADMIN, COMANDANTE e SUBCOMANDANTE veem TODOS os talões
        boolean veTodasTaloes = perfil == Perfil.ADMIN ||
                                perfil == Perfil.COMANDANTE ||
                                perfil == Perfil.SUBCOMANDANTE;

        model.addAttribute("isAdmin", veTodasTaloes);

        // Lógica de filtro por turno
        Long operadorFiltro = operadorId;
        List<Long> usuariosDoTurno = null;
        boolean usarFiltroTurno = false;

        if (!veTodasTaloes && usuarioLogado != null) {
            // Buscar GCM vinculado ao usuário
            Optional<Gcm> gcmOpt = gcmService.buscarPorUsuarioId(usuarioLogado.getId());

            if (gcmOpt.isPresent()) {
                Long gcmId = gcmOpt.get().getId();
                LocalDate hoje = LocalDate.now();

                // Buscar turnos visíveis (fixo + trocas)
                Set<Long> turnosVisiveis = turnoGcmService.getTurnosVisiveis(gcmId, hoje);

                if (!turnosVisiveis.isEmpty()) {
                    // Coletar todos os usuários dos turnos visíveis
                    usuariosDoTurno = turnosVisiveis.stream()
                        .flatMap(turnoId -> turnoGcmService.getUsuariosDoTurno(turnoId).stream())
                        .distinct()
                        .collect(Collectors.toList());

                    usarFiltroTurno = !usuariosDoTurno.isEmpty();
                }
            }

            // Fallback: se não tem turno, usa apenas próprio
            if (!usarFiltroTurno) {
                operadorFiltro = usuarioLogado.getId();
            }
        }

        // Tratar filtro por período (hoje, semana, mes)
        LocalDate dataInicioFiltro = dataInicio;
        LocalDate dataFimFiltro = dataFim;
        if (periodo != null && !periodo.isEmpty()) {
            LocalDate hoje = LocalDate.now();
            switch (periodo.toLowerCase()) {
                case "hoje":
                    dataInicioFiltro = hoje;
                    dataFimFiltro = hoje;
                    break;
                case "semana":
                    dataInicioFiltro = hoje.minusDays(hoje.getDayOfWeek().getValue() - 1);
                    dataFimFiltro = hoje;
                    break;
                case "mes":
                    dataInicioFiltro = hoje.withDayOfMonth(1);
                    dataFimFiltro = hoje;
                    break;
            }
        }

        // Tratar filtro por status
        StatusTalao statusFiltro = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusFiltro = StatusTalao.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Status inválido, ignorar
            }
        }

        // Dados para filtros (apenas admin/comandante/subcomandante vê operadores)
        if (veTodasTaloes) {
            model.addAttribute("operadores", usuarioService.listarAtivos());
        }
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));

        // Parâmetros de filtro para manter no form
        model.addAttribute("operadorId", operadorId);
        model.addAttribute("naturezaId", naturezaId);
        model.addAttribute("viaturaId", viaturaId);
        model.addAttribute("dataInicio", dataInicioFiltro);
        model.addAttribute("dataFim", dataFimFiltro);
        model.addAttribute("busca", busca);
        model.addAttribute("status", status);
        model.addAttribute("periodo", periodo);

        // KPIs
        model.addAttribute("kpis", talaoService.calcularKPIs());

        // Talões em aberto
        List<Talao> taloesAbertos;
        if (veTodasTaloes) {
            taloesAbertos = talaoService.listarAbertos();
        } else if (usarFiltroTurno && usuariosDoTurno != null) {
            // Vê talões abertos do turno
            taloesAbertos = talaoService.listarAbertosPorUsuarios(usuariosDoTurno);
        } else {
            // Fallback: vê apenas seus próprios talões abertos
            taloesAbertos = talaoService.listarAbertos().stream()
                .filter(t -> t.getOperador() != null && t.getOperador().getId().equals(usuarioLogado.getId()))
                .toList();
        }
        model.addAttribute("taloesAbertos", taloesAbertos);
        model.addAttribute("totalAbertos", taloesAbertos.size());

        // Busca rápida por número
        if (busca != null && !busca.trim().isEmpty()) {
            List<Talao> resultados = talaoService.buscarPorNumero(busca.trim());
            // Filtrar por turno ou por operador se não for admin
            if (!veTodasTaloes && usuarioLogado != null) {
                if (usarFiltroTurno && usuariosDoTurno != null) {
                    final List<Long> finalUsuariosDoTurno = usuariosDoTurno;
                    resultados = resultados.stream()
                        .filter(t -> t.getOperador() != null && finalUsuariosDoTurno.contains(t.getOperador().getId()))
                        .toList();
                } else {
                    final Long userId = usuarioLogado.getId();
                    resultados = resultados.stream()
                        .filter(t -> t.getOperador() != null && t.getOperador().getId().equals(userId))
                        .toList();
                }
            }
            model.addAttribute("historico", resultados);
            model.addAttribute("buscaAtiva", true);
            model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));
            // Para HTMX, retornar apenas o fragment
            if (isHtmxRequest) {
                return "talao/fragments/table-rows :: table-content";
            }
            return "talao/lista";
        }

        // Histórico paginado com filtros
        Pageable pageable = PageRequest.of(page, size);
        Page<Talao> historicoPage;
        if (usarFiltroTurno && usuariosDoTurno != null) {
            // Buscar por usuários do turno
            historicoPage = talaoService.buscarPorUsuariosPaginado(
                usuariosDoTurno, naturezaId, viaturaId, dataInicioFiltro, dataFimFiltro, statusFiltro, pageable);
        } else {
            // Busca tradicional (admin ou fallback por operador)
            historicoPage = talaoService.buscarComFiltrosPaginado(
                operadorFiltro, naturezaId, viaturaId, dataInicioFiltro, dataFimFiltro, statusFiltro, pageable);
        }

        model.addAttribute("historico", historicoPage.getContent());
        model.addAttribute("paginaAtual", page);
        model.addAttribute("totalPaginas", historicoPage.getTotalPages());
        model.addAttribute("totalItens", historicoPage.getTotalElements());
        model.addAttribute("tamanhoPagina", size);
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));

        // Nome do operador selecionado (para exibição)
        if (operadorId != null) {
            usuarioService.buscarPorId(operadorId).ifPresent(op ->
                model.addAttribute("operadorSelecionado", op.getNome()));
        }

        // Para HTMX, retornar apenas o fragment da tabela
        if (isHtmxRequest) {
            return "talao/fragments/table-rows :: table-content";
        }
        return "talao/lista";
    }

    @GetMapping("/novo")
    public String novo(
            @RequestParam(required = false) Long templateId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) Long gcmId,
            @RequestParam(required = false) Integer kmInicial,
            @RequestParam(required = false) String local,
            Model model) {
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", new Talao());
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));

        // Templates ativos para exibir na tela
        model.addAttribute("templates", templateService.listarAtivos());

        // Se templateId fornecido, carregar dados do template
        if (templateId != null) {
            templateService.buscarPorId(templateId).ifPresent(template -> {
                if (template.getNatureza() != null) {
                    model.addAttribute("naturezaIdSelecionada", template.getNatureza().getId());
                    model.addAttribute("naturezaDescricao", template.getNatureza().getDescricao());
                    if (template.getNatureza().getGrupo() != null) {
                        model.addAttribute("grupoIdSelecionado", template.getNatureza().getGrupo().getId());
                    }
                }
                if (template.getViatura() != null) {
                    model.addAttribute("viaturaIdSelecionada", template.getViatura().getId());
                    model.addAttribute("viaturaDescricao", template.getViatura().getPrefixo() + " " + template.getViatura().getPlaca());
                }
                if (template.getGcmSolicitante() != null) {
                    model.addAttribute("gcmIdSelecionada", template.getGcmSolicitante().getId());
                    model.addAttribute("gcmDescricao", template.getGcmSolicitante().getNome() + " " + template.getGcmSolicitante().getMatricula());
                }
                if (template.getLocalPadrao() != null) {
                    model.addAttribute("localPreenchido", template.getLocalPadrao());
                }
                model.addAttribute("templateUsado", template.getNome());
            });
        }

        // Dados pré-preenchidos (para duplicação - override template)
        if (naturezaId != null) {
            model.addAttribute("naturezaIdSelecionada", naturezaId);
            naturezaService.buscarPorId(naturezaId).ifPresent(n -> {
                model.addAttribute("naturezaDescricao", n.getDescricao());
                if (n.getGrupo() != null) {
                    model.addAttribute("grupoIdSelecionado", n.getGrupo().getId());
                }
            });
        }
        if (viaturaId != null) {
            model.addAttribute("viaturaIdSelecionada", viaturaId);
            viaturaService.buscarPorId(viaturaId).ifPresent(v ->
                model.addAttribute("viaturaDescricao", v.getPrefixo() + " " + v.getPlaca()));
        }
        if (gcmId != null) {
            model.addAttribute("gcmIdSelecionada", gcmId);
            gcmService.buscarPorId(gcmId).ifPresent(g ->
                model.addAttribute("gcmDescricao", g.getNome() + " " + g.getMatricula()));
        }
        if (kmInicial != null) {
            model.addAttribute("kmInicialPreenchido", kmInicial);
        }
        if (local != null) {
            model.addAttribute("localPreenchido", local);
        }

        return "talao/form";
    }

    @GetMapping("/duplicar/{id}")
    public String duplicar(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }

        Talao talao = talaoService.buscarPorId(id).get();

        // Redireciona para novo com dados pré-preenchidos
        return "redirect:/talao/novo?naturezaId=" + talao.getNatureza().getId() +
               "&viaturaId=" + talao.getViatura().getId() +
               "&gcmId=" + talao.getGcmSolicitante().getId();
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Talao talao,
                         @RequestParam Long naturezaId,
                         @RequestParam Long viaturaId,
                         @RequestParam Long gcmId,
                         @RequestParam(required = false) Double latitude,
                         @RequestParam(required = false) Double longitude,
                         @RequestParam(required = false) String narrativa,
                         @RequestParam(required = false) String encaminhamento,
                         @RequestParam(required = false) String dataHoraAbertura,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        talao.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
        talao.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
        talao.setGcmSolicitante(gcmService.buscarPorId(gcmId).orElse(null));

        // Geolocalização
        if (latitude != null && longitude != null) {
            talao.setLatitude(latitude);
            talao.setLongitude(longitude);
        }

        // Campos opcionais
        talao.setNarrativa(narrativa);
        talao.setEncaminhamento(encaminhamento);

        Usuario operador = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        talao.setOperador(operador);

        // Parse da data/hora de abertura (se informada)
        LocalDateTime dataAberturaCustomizada = null;
        if (dataHoraAbertura != null && !dataHoraAbertura.isBlank()) {
            try {
                dataAberturaCustomizada = LocalDateTime.parse(dataHoraAbertura);
            } catch (Exception e) {
                // Se falhar o parse, usa a hora atual
            }
        }

        talaoService.abrir(talao, dataAberturaCustomizada);
        redirectAttributes.addFlashAttribute("mensagem", "Talão aberto com sucesso!");
        return "redirect:/talao";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id,
                      @AuthenticationPrincipal UserDetails userDetails,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        model.addAttribute("currentPage", "talao");

        // Verificacao IDOR
        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        Talao talao = talaoService.buscarPorId(id).orElse(null);
        if (talao == null) {
            return "redirect:/talao";
        }
        if (!podeAcessarTalao(talao, usuarioLogado)) {
            redirectAttributes.addFlashAttribute("erro", "Acesso negado a este talao");
            return "redirect:/talao";
        }

        model.addAttribute("talao", talao);
        model.addAttribute("historico", talaoService.listarHistorico(id));
        model.addAttribute("anexos", anexoService.listarPorTalao(id));
        model.addAttribute("guarnicao", guarnicaoService.listarPorTalao(id));
        model.addAttribute("envolvidos", envolvidoService.listarPorTalao(id));
        model.addAttribute("vinculos", vinculoService.listarPorTalao(id));
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));
        model.addAttribute("tiposEnvolvido", TipoEnvolvido.values());
        model.addAttribute("tiposVinculo", TipoVinculo.values());

        // Talão ABERTO -> tela unificada de atendimento
        // Talão FECHADO -> tela de visualização
        if (talao.getStatus() == StatusTalao.ABERTO) {
            model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
            model.addAttribute("naturezas", naturezaService.listarAtivas());
            model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));
            if (talao.getNatureza() != null && talao.getNatureza().getGrupo() != null) {
                model.addAttribute("grupoIdSelecionado", talao.getNatureza().getGrupo().getId());
            }
            return "talao/atendimento";
        }

        return "talao/ver";
    }

    // === ANEXOS ===

    @PostMapping("/{id}/anexo")
    public String uploadAnexo(@PathVariable Long id,
                              @RequestParam("arquivo") MultipartFile arquivo,
                              @RequestParam(required = false) String descricao,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            anexoService.salvar(id, arquivo, usuario, descricao);
            redirectAttributes.addFlashAttribute("mensagem", "Arquivo anexado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + id;
    }

    @GetMapping("/anexo/{anexoId}")
    public ResponseEntity<byte[]> downloadAnexo(@PathVariable Long anexoId,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        try {
            TalaoAnexo anexo = anexoService.buscarPorId(anexoId)
                .orElseThrow(() -> new RuntimeException("Anexo nao encontrado"));

            // Verificacao IDOR - verificar se usuario tem acesso ao talao do anexo
            Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            if (!podeAcessarTalao(anexo.getTalao(), usuarioLogado)) {
                return ResponseEntity.status(403).build();
            }

            byte[] arquivo = anexoService.getArquivo(anexo);

            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(anexo.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                    anexo.isImagem() ? "inline; filename=\"" + anexo.getNomeOriginal() + "\""
                                     : "attachment; filename=\"" + anexo.getNomeOriginal() + "\"")
                .body(arquivo);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/anexo/{anexoId}/excluir")
    public String excluirAnexo(@PathVariable Long anexoId,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            TalaoAnexo anexo = anexoService.buscarPorId(anexoId)
                .orElseThrow(() -> new RuntimeException("Anexo nao encontrado"));
            Long talaoId = anexo.getTalao().getId();

            // Verificacao IDOR
            Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            if (!podeAcessarTalao(anexo.getTalao(), usuarioLogado)) {
                redirectAttributes.addFlashAttribute("erro", "Acesso negado");
                return "redirect:/talao";
            }

            anexoService.excluir(anexoId);
            redirectAttributes.addFlashAttribute("mensagem", "Anexo excluido com sucesso!");
            return "redirect:/talao/" + talaoId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/talao";
        }
    }

    // === GUARNICAO ===

    @PostMapping("/{id}/guarnicao")
    public String adicionarGuarnicao(@PathVariable Long id,
                                      @RequestParam Long gcmId,
                                      @RequestParam(required = false) String funcao,
                                      RedirectAttributes redirectAttributes) {
        try {
            guarnicaoService.adicionar(id, gcmId, funcao);
            redirectAttributes.addFlashAttribute("mensagem", "GCM adicionado a guarnicao!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + id;
    }

    // Endpoint AJAX para guarnição
    @PostMapping("/{id}/guarnicao/ajax")
    @ResponseBody
    public ResponseEntity<?> adicionarGuarnicaoAjax(@PathVariable Long id,
                                                     @RequestParam Long gcmId,
                                                     @RequestParam(required = false) String funcao) {
        try {
            TalaoGuarnicao g = guarnicaoService.adicionar(id, gcmId, funcao);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("id", g.getId());
            response.put("nome", g.getGcm().getNome());
            response.put("matricula", g.getGcm().getMatricula());
            response.put("funcao", g.getFuncao());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/guarnicao/{guarnicaoId}/remover")
    public String removerGuarnicao(@PathVariable Long guarnicaoId,
                                    @RequestParam Long talaoId,
                                    RedirectAttributes redirectAttributes) {
        try {
            guarnicaoService.remover(guarnicaoId);
            redirectAttributes.addFlashAttribute("mensagem", "GCM removido da guarnicao!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + talaoId;
    }

    // Endpoint AJAX para remover guarnição
    @PostMapping("/guarnicao/{guarnicaoId}/remover/ajax")
    @ResponseBody
    public ResponseEntity<?> removerGuarnicaoAjax(@PathVariable Long guarnicaoId) {
        try {
            guarnicaoService.remover(guarnicaoId);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // === ENVOLVIDOS ===

    @PostMapping("/{id}/envolvido")
    public String adicionarEnvolvido(@PathVariable Long id,
                                      @RequestParam TipoEnvolvido tipo,
                                      @RequestParam String nome,
                                      @RequestParam(required = false) String rg,
                                      @RequestParam(required = false) String cpf,
                                      @RequestParam(required = false) String telefone,
                                      @RequestParam(required = false) String endereco,
                                      @RequestParam(required = false) String observacao,
                                      RedirectAttributes redirectAttributes) {
        try {
            envolvidoService.salvar(id, tipo, nome, rg, cpf, telefone, endereco, observacao);
            redirectAttributes.addFlashAttribute("mensagem", "Envolvido adicionado!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + id;
    }

    // Endpoint AJAX para envolvidos
    @PostMapping("/{id}/envolvido/ajax")
    @ResponseBody
    public ResponseEntity<?> adicionarEnvolvidoAjax(@PathVariable Long id,
                                                     @RequestParam TipoEnvolvido tipo,
                                                     @RequestParam String nome,
                                                     @RequestParam(required = false) String rg,
                                                     @RequestParam(required = false) String cpf,
                                                     @RequestParam(required = false) String telefone,
                                                     @RequestParam(required = false) String endereco,
                                                     @RequestParam(required = false) String observacao) {
        try {
            TalaoEnvolvido e = envolvidoService.salvar(id, tipo, nome, rg, cpf, telefone, endereco, observacao);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("id", e.getId());
            response.put("nome", e.getNome());
            response.put("tipo", e.getTipo().name());
            response.put("tipoDescricao", e.getTipo().getDescricao());
            response.put("cpf", e.getCpf());
            response.put("rg", e.getRg());
            response.put("telefone", e.getTelefone());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/envolvido/{envolvidoId}/excluir")
    public String excluirEnvolvido(@PathVariable Long envolvidoId,
                                    @RequestParam Long talaoId,
                                    RedirectAttributes redirectAttributes) {
        try {
            envolvidoService.excluir(envolvidoId);
            redirectAttributes.addFlashAttribute("mensagem", "Envolvido removido!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + talaoId;
    }

    // Endpoint AJAX para remover envolvido
    @PostMapping("/envolvido/{envolvidoId}/excluir/ajax")
    @ResponseBody
    public ResponseEntity<?> excluirEnvolvidoAjax(@PathVariable Long envolvidoId) {
        try {
            envolvidoService.excluir(envolvidoId);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // === REINCIDÊNCIA ===

    @GetMapping("/envolvido/reincidencia")
    @ResponseBody
    public ResponseEntity<?> verificarReincidencia(
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) String rg,
            @RequestParam Long talaoId) {
        try {
            var historico = envolvidoService.buscarHistorico(cpf, rg, talaoId);

            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("encontrado", !historico.isEmpty());
            response.put("quantidade", historico.size());

            if (!historico.isEmpty()) {
                java.util.List<java.util.Map<String, Object>> ocorrencias = new java.util.ArrayList<>();
                for (var env : historico) {
                    java.util.Map<String, Object> oc = new java.util.HashMap<>();
                    oc.put("talaoNumero", env.getTalao().getNumero());
                    oc.put("talaoId", env.getTalao().getId());
                    oc.put("data", env.getTalao().getDataHoraAbertura().toLocalDate().toString());
                    oc.put("natureza", env.getTalao().getNatureza().getDescricao());
                    oc.put("tipo", env.getTipo().getDescricao());
                    oc.put("nome", env.getNome());
                    ocorrencias.add(oc);
                }
                response.put("ocorrencias", ocorrencias);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("erro", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // === VINCULOS ===

    @PostMapping("/{id}/vinculo")
    public String adicionarVinculo(@PathVariable Long id,
                                    @RequestParam String numeroTalao,
                                    @RequestParam TipoVinculo tipo,
                                    @RequestParam(required = false) String observacao,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes) {
        try {
            // Buscar talao pelo numero
            List<Talao> taloes = talaoService.buscarPorNumero(numeroTalao.trim());
            if (taloes.isEmpty()) {
                throw new RuntimeException("Talao nao encontrado: " + numeroTalao);
            }
            Talao talaoDestino = taloes.get(0);

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            vinculoService.vincular(id, talaoDestino.getId(), tipo, observacao, usuario);
            redirectAttributes.addFlashAttribute("mensagem", "Talao vinculado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + id;
    }

    @PostMapping("/vinculo/{vinculoId}/remover")
    public String removerVinculo(@PathVariable Long vinculoId,
                                  @RequestParam Long talaoId,
                                  RedirectAttributes redirectAttributes) {
        try {
            vinculoService.remover(vinculoId);
            redirectAttributes.addFlashAttribute("mensagem", "Vinculo removido!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + talaoId;
    }

    // === EXCLUSAO (HTMX) ===

    /**
     * Exclui um talao (apenas ADMIN)
     * Endpoint HTMX - retorna vazio para trigger de remocao do elemento
     */
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> excluirTalao(@PathVariable Long id,
                                                @AuthenticationPrincipal UserDetails userDetails) {
        try {
            // Verificar se usuario eh ADMIN
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            if (usuario == null || usuario.getPerfil() != Perfil.ADMIN) {
                return ResponseEntity.status(403).body("");
            }

            talaoService.excluir(id);

            // Retorna vazio - HTMX remove o elemento
            return ResponseEntity.ok("");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("<span class='text-danger'>Erro: " + e.getMessage() + "</span>");
        }
    }

    @GetMapping("/fechar/{id}")
    public String formFechar(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talaoService.buscarPorId(id).orElse(null));
        return "talao/fechar";
    }

    // === REABERTURA ===

    @PostMapping("/reabrir/{id}")
    public String reabrir(@PathVariable Long id,
                          @RequestParam String justificativa,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }
        try {
            Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            talaoService.reabrir(id, justificativa, usuarioLogado);
            redirectAttributes.addFlashAttribute("mensagem", "Talao reaberto com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/talao/" + id;
    }

    @PostMapping("/fechar/{id}")
    public String fechar(@PathVariable Long id,
                         @RequestParam Integer kmFinal,
                         @RequestParam(required = false) String observacoes,
                         @RequestParam(required = false) String dataHoraFechamento,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }
        try {
            Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);

            // Parse da data/hora de fechamento (se informada)
            LocalDateTime dataFechamentoCustomizada = null;
            if (dataHoraFechamento != null && !dataHoraFechamento.isBlank()) {
                try {
                    dataFechamentoCustomizada = LocalDateTime.parse(dataHoraFechamento);
                } catch (Exception e) {
                    // Se falhar o parse, usa a hora atual
                }
            }

            talaoService.fecharComValidacao(id, kmFinal, observacoes, usuarioLogado, dataFechamentoCustomizada);
            redirectAttributes.addFlashAttribute("mensagem", "Talao fechado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/talao/fechar/" + id;
        }
        return "redirect:/talao";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }

        Optional<Talao> talaoOpt = talaoService.buscarPorId(id);
        if (talaoOpt.isEmpty() || talaoOpt.get().getStatus() != StatusTalao.ABERTO) {
            redirectAttributes.addFlashAttribute("erro", "Talão não pode ser editado");
            return "redirect:/talao";
        }
        Talao talao = talaoOpt.get();
        model.addAttribute("currentPage", "talao");
        model.addAttribute("talao", talao);
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", toViaturasJson(viaturaService.listarAtivas()));
        model.addAttribute("gcms", toGcmsJson(gcmService.listarAtivos()));
        model.addAttribute("anexos", anexoService.listarPorTalao(id));
        // Pré-selecionar grupo da natureza atual
        if (talao.getNatureza() != null && talao.getNatureza().getGrupo() != null) {
            model.addAttribute("grupoIdSelecionado", talao.getNatureza().getGrupo().getId());
        }
        return "talao/editar";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam Long naturezaId,
                            @RequestParam Long viaturaId,
                            @RequestParam Long gcmId,
                            @RequestParam Integer kmInicial,
                            @RequestParam String local,
                            @RequestParam(required = false) String observacoes,
                            @RequestParam(required = false) String narrativa,
                            @RequestParam(required = false) String encaminhamento,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        // Verificacao IDOR
        if (verificarAcessoNegado(id, userDetails, redirectAttributes)) {
            return "redirect:/talao";
        }
        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        talaoService.atualizar(id, naturezaId, viaturaId, gcmId, kmInicial, local, observacoes, narrativa, encaminhamento, usuarioLogado);
        redirectAttributes.addFlashAttribute("mensagem", "Talao atualizado com sucesso!");
        return "redirect:/talao";
    }

    // === EXPORTAÇÃO ===

    @GetMapping("/exportar/excel")
    public void exportarExcel(
            @RequestParam(required = false) Long operadorId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletResponse response) throws IOException {

        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        boolean isAdmin = usuarioLogado != null && usuarioLogado.getPerfil() == Perfil.ADMIN;

        Long operadorFiltro = operadorId;
        if (!isAdmin && usuarioLogado != null) {
            operadorFiltro = usuarioLogado.getId();
        }

        List<Talao> taloes = talaoService.buscarParaExportacao(operadorFiltro, naturezaId, viaturaId, dataInicio, dataFim);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=taloes_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Talões");

            // Estilo cabeçalho
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Cabeçalho
            Row headerRow = sheet.createRow(0);
            String[] colunas = {"Número", "Abertura", "Fechamento", "Natureza", "Local", "Viatura", "GCM", "Operador", "KM Inicial", "KM Final", "KM Rodados"};
            for (int i = 0; i < colunas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colunas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            int rowNum = 1;
            for (Talao t : taloes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getNumero());
                row.createCell(1).setCellValue(t.getDataHoraAbertura().format(dtf));
                row.createCell(2).setCellValue(t.getDataHoraFechamento() != null ? t.getDataHoraFechamento().format(dtf) : "-");
                row.createCell(3).setCellValue(t.getNatureza().getDescricao());
                row.createCell(4).setCellValue(t.getLocal());
                row.createCell(5).setCellValue(t.getViatura().getPrefixo());
                row.createCell(6).setCellValue(t.getGcmSolicitante().getNome());
                row.createCell(7).setCellValue(t.getOperador().getNome());
                row.createCell(8).setCellValue(t.getKmInicial() != null ? t.getKmInicial() : 0);
                row.createCell(9).setCellValue(t.getKmFinal() != null ? t.getKmFinal() : 0);
                int kmRodados = (t.getKmFinal() != null && t.getKmInicial() != null) ? t.getKmFinal() - t.getKmInicial() : 0;
                row.createCell(10).setCellValue(kmRodados);
            }

            // Auto size
            for (int i = 0; i < colunas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(response.getOutputStream());
        }
    }

    @GetMapping("/exportar/pdf")
    public void exportarPdf(
            @RequestParam(required = false) Long operadorId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletResponse response) throws IOException, DocumentException {

        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        boolean isAdmin = usuarioLogado != null && usuarioLogado.getPerfil() == Perfil.ADMIN;

        Long operadorFiltro = operadorId;
        if (!isAdmin && usuarioLogado != null) {
            operadorFiltro = usuarioLogado.getId();
        }

        List<Talao> taloes = talaoService.buscarParaExportacao(operadorFiltro, naturezaId, viaturaId, dataInicio, dataFim);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=taloes_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Título
        Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        Paragraph title = new Paragraph("Relatório de Talões - GCM Jales", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);

        // Período
        Font infoFont = new Font(Font.HELVETICA, 10);
        String periodo = "Período: ";
        if (dataInicio != null && dataFim != null) {
            periodo += dataInicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " a " +
                       dataFim.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } else {
            periodo += "Todos";
        }
        Paragraph infoPeriodo = new Paragraph(periodo, infoFont);
        infoPeriodo.setAlignment(Element.ALIGN_CENTER);
        infoPeriodo.setSpacingAfter(15);
        document.add(infoPeriodo);

        // Tabela
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2f, 2f, 2f, 2.5f, 3f, 1.5f, 2f, 1.5f});

        // Cabeçalho
        Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD, java.awt.Color.WHITE);
        String[] headers = {"Número", "Abertura", "Fechamento", "Natureza", "Local", "Viatura", "GCM", "KM"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(new java.awt.Color(25, 118, 210));
            cell.setPadding(5);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // Dados
        Font dataFont = new Font(Font.HELVETICA, 8);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        boolean zebra = false;
        for (Talao t : taloes) {
            java.awt.Color bgColor = zebra ? new java.awt.Color(245, 245, 245) : java.awt.Color.WHITE;
            zebra = !zebra;

            addPdfCell(table, t.getNumero(), dataFont, bgColor);
            addPdfCell(table, t.getDataHoraAbertura().format(dtf), dataFont, bgColor);
            addPdfCell(table, t.getDataHoraFechamento() != null ? t.getDataHoraFechamento().format(dtf) : "-", dataFont, bgColor);
            addPdfCell(table, t.getNatureza().getDescricao(), dataFont, bgColor);
            addPdfCell(table, t.getLocal().length() > 30 ? t.getLocal().substring(0, 30) + "..." : t.getLocal(), dataFont, bgColor);
            addPdfCell(table, t.getViatura().getPrefixo(), dataFont, bgColor);
            addPdfCell(table, t.getGcmSolicitante().getNome(), dataFont, bgColor);
            int km = (t.getKmFinal() != null && t.getKmInicial() != null) ? t.getKmFinal() - t.getKmInicial() : 0;
            addPdfCell(table, km + " km", dataFont, bgColor);
        }

        document.add(table);

        // Rodapé
        Paragraph footer = new Paragraph("\nTotal: " + taloes.size() + " talões | Gerado em: " +
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), infoFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);

        document.close();
    }

    private void addPdfCell(PdfPTable table, String text, Font font, java.awt.Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(4);
        table.addCell(cell);
    }

    // === IMPRESSÃO PDF INDIVIDUAL ===

    @GetMapping("/imprimir/{id}")
    public void imprimirPdf(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails,
                            HttpServletResponse response) throws IOException, DocumentException {
        // Verificacao IDOR
        Usuario usuarioLogado = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        Optional<Talao> talaoOpt = talaoService.buscarPorId(id);

        if (talaoOpt.isEmpty()) {
            response.sendError(404, "Talão não encontrado");
            return;
        }

        Talao talao = talaoOpt.get();

        if (!podeAcessarTalao(talao, usuarioLogado)) {
            response.sendError(403, "Acesso negado");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=talao_" + talao.getNumero() + ".pdf");

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Cores
        java.awt.Color corPrimaria = new java.awt.Color(10, 22, 40); // --primary-900
        java.awt.Color corSecundaria = new java.awt.Color(36, 55, 95); // --primary-600
        java.awt.Color corVerde = new java.awt.Color(21, 128, 61); // --status-green

        // Fontes
        Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, corPrimaria);
        Font fontSubtitulo = new Font(Font.HELVETICA, 12, Font.NORMAL, java.awt.Color.DARK_GRAY);
        Font fontSecao = new Font(Font.HELVETICA, 12, Font.BOLD, corSecundaria);
        Font fontSecaoVerde = new Font(Font.HELVETICA, 12, Font.BOLD, corVerde);
        Font fontLabel = new Font(Font.HELVETICA, 9, Font.BOLD, java.awt.Color.GRAY);
        Font fontValor = new Font(Font.HELVETICA, 11, Font.NORMAL, java.awt.Color.BLACK);
        Font fontValorMono = new Font(Font.COURIER, 11, Font.BOLD, java.awt.Color.BLACK);
        Font fontStatus = new Font(Font.HELVETICA, 10, Font.BOLD);

        // Cabeçalho
        Paragraph header = new Paragraph();
        header.add(new Phrase("GUARDA CIVIL MUNICIPAL DE JALES\n", fontTitulo));
        header.add(new Phrase("Sistema de Controle de Talões", fontSubtitulo));
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(20);
        document.add(header);

        // Número e Status
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setSpacingAfter(15);

        PdfPCell cellNumero = new PdfPCell(new Phrase("TALÃO Nº " + talao.getNumero(), new Font(Font.HELVETICA, 16, Font.BOLD, corPrimaria)));
        cellNumero.setBorder(0);
        cellNumero.setVerticalAlignment(Element.ALIGN_MIDDLE);
        headerTable.addCell(cellNumero);

        String statusText = talao.getStatus().name();
        java.awt.Color statusColor = talao.getStatus() == StatusTalao.FECHADO ? corVerde : new java.awt.Color(194, 65, 12);
        fontStatus.setColor(statusColor);
        PdfPCell cellStatus = new PdfPCell(new Phrase(statusText, fontStatus));
        cellStatus.setBorder(0);
        cellStatus.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellStatus.setVerticalAlignment(Element.ALIGN_MIDDLE);
        headerTable.addCell(cellStatus);

        document.add(headerTable);

        // Linha separadora
        PdfPTable linha = new PdfPTable(1);
        linha.setWidthPercentage(100);
        PdfPCell linhaSep = new PdfPCell();
        linhaSep.setBorderWidthTop(2);
        linhaSep.setBorderColorTop(corPrimaria);
        linhaSep.setBorderWidthBottom(0);
        linhaSep.setBorderWidthLeft(0);
        linhaSep.setBorderWidthRight(0);
        linhaSep.setFixedHeight(10);
        linha.addCell(linhaSep);
        linha.setSpacingAfter(15);
        document.add(linha);

        // Seção Dados da Abertura
        Paragraph secaoAbertura = new Paragraph("DADOS DA ABERTURA", fontSecao);
        secaoAbertura.setSpacingAfter(10);
        document.add(secaoAbertura);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        PdfPTable tabelaAbertura = new PdfPTable(2);
        tabelaAbertura.setWidthPercentage(100);
        tabelaAbertura.setWidths(new float[]{1, 1});
        tabelaAbertura.setSpacingAfter(20);

        addCampo(tabelaAbertura, "DATA/HORA", talao.getDataHoraAbertura().format(dtf), fontLabel, fontValor);
        addCampo(tabelaAbertura, "NATUREZA", talao.getNatureza().getDescricao(), fontLabel, fontValor);
        addCampo(tabelaAbertura, "VIATURA", talao.getViatura().getPrefixo() + " - " + talao.getViatura().getPlaca(), fontLabel, fontValorMono);
        addCampo(tabelaAbertura, "GCM SOLICITANTE", talao.getGcmSolicitante().getMatricula() + " - " + talao.getGcmSolicitante().getNome(), fontLabel, fontValor);
        addCampo(tabelaAbertura, "OPERADOR", talao.getOperador().getNome(), fontLabel, fontValor);
        addCampo(tabelaAbertura, "KM INICIAL", talao.getKmInicial() + " km", fontLabel, fontValorMono);

        document.add(tabelaAbertura);

        // Local (campo grande)
        Paragraph localLabel = new Paragraph("LOCAL", fontLabel);
        localLabel.setSpacingAfter(3);
        document.add(localLabel);

        PdfPTable tabelaLocal = new PdfPTable(1);
        tabelaLocal.setWidthPercentage(100);
        tabelaLocal.setSpacingAfter(15);
        PdfPCell cellLocal = new PdfPCell(new Phrase(talao.getLocal(), fontValor));
        cellLocal.setPadding(10);
        cellLocal.setBackgroundColor(new java.awt.Color(248, 249, 251));
        cellLocal.setBorderColor(new java.awt.Color(226, 229, 235));
        tabelaLocal.addCell(cellLocal);
        document.add(tabelaLocal);

        // Guarnição (se houver)
        List<TalaoGuarnicao> guarnicao = guarnicaoService.listarPorTalao(id);
        if (guarnicao != null && !guarnicao.isEmpty()) {
            Paragraph secaoGuarnicao = new Paragraph("GUARNIÇÃO", fontSecao);
            secaoGuarnicao.setSpacingAfter(10);
            document.add(secaoGuarnicao);

            PdfPTable tabelaGuarnicao = new PdfPTable(3);
            tabelaGuarnicao.setWidthPercentage(100);
            tabelaGuarnicao.setWidths(new float[]{2f, 3f, 2f});
            tabelaGuarnicao.setSpacingAfter(20);

            // Header
            Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD, java.awt.Color.WHITE);
            PdfPCell hMatricula = new PdfPCell(new Phrase("Matrícula", headerFont));
            hMatricula.setBackgroundColor(corSecundaria);
            hMatricula.setPadding(6);
            tabelaGuarnicao.addCell(hMatricula);

            PdfPCell hNome = new PdfPCell(new Phrase("Nome", headerFont));
            hNome.setBackgroundColor(corSecundaria);
            hNome.setPadding(6);
            tabelaGuarnicao.addCell(hNome);

            PdfPCell hFuncao = new PdfPCell(new Phrase("Função", headerFont));
            hFuncao.setBackgroundColor(corSecundaria);
            hFuncao.setPadding(6);
            tabelaGuarnicao.addCell(hFuncao);

            // Data
            boolean zebra = false;
            for (TalaoGuarnicao g : guarnicao) {
                java.awt.Color bgColor = zebra ? new java.awt.Color(248, 249, 251) : java.awt.Color.WHITE;
                zebra = !zebra;

                PdfPCell cMatricula = new PdfPCell(new Phrase(g.getGcm().getMatricula(), fontValorMono));
                cMatricula.setBackgroundColor(bgColor);
                cMatricula.setPadding(5);
                tabelaGuarnicao.addCell(cMatricula);

                PdfPCell cNome = new PdfPCell(new Phrase(g.getGcm().getNome(), fontValor));
                cNome.setBackgroundColor(bgColor);
                cNome.setPadding(5);
                tabelaGuarnicao.addCell(cNome);

                String funcao = g.getFuncao() != null && !g.getFuncao().isEmpty() ? g.getFuncao() : "-";
                PdfPCell cFuncao = new PdfPCell(new Phrase(funcao, fontValor));
                cFuncao.setBackgroundColor(bgColor);
                cFuncao.setPadding(5);
                tabelaGuarnicao.addCell(cFuncao);
            }

            document.add(tabelaGuarnicao);
        }

        // Envolvidos (se houver)
        List<TalaoEnvolvido> envolvidos = envolvidoService.listarPorTalao(id);
        if (envolvidos != null && !envolvidos.isEmpty()) {
            Paragraph secaoEnvolvidos = new Paragraph("ENVOLVIDOS", fontSecao);
            secaoEnvolvidos.setSpacingAfter(10);
            document.add(secaoEnvolvidos);

            PdfPTable tabelaEnvolvidos = new PdfPTable(4);
            tabelaEnvolvidos.setWidthPercentage(100);
            tabelaEnvolvidos.setWidths(new float[]{1.5f, 3f, 2f, 2f});
            tabelaEnvolvidos.setSpacingAfter(20);

            // Header
            Font headerEnvFont = new Font(Font.HELVETICA, 9, Font.BOLD, java.awt.Color.WHITE);
            String[] headersEnv = {"Tipo", "Nome", "RG", "Telefone"};
            for (String h : headersEnv) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, headerEnvFont));
                hCell.setBackgroundColor(corSecundaria);
                hCell.setPadding(6);
                tabelaEnvolvidos.addCell(hCell);
            }

            // Data
            boolean zebraEnv = false;
            for (TalaoEnvolvido e : envolvidos) {
                java.awt.Color bgColor = zebraEnv ? new java.awt.Color(248, 249, 251) : java.awt.Color.WHITE;
                zebraEnv = !zebraEnv;

                PdfPCell cTipo = new PdfPCell(new Phrase(e.getTipo().getDescricao(), fontValor));
                cTipo.setBackgroundColor(bgColor);
                cTipo.setPadding(5);
                tabelaEnvolvidos.addCell(cTipo);

                PdfPCell cNome = new PdfPCell(new Phrase(e.getNome(), fontValor));
                cNome.setBackgroundColor(bgColor);
                cNome.setPadding(5);
                tabelaEnvolvidos.addCell(cNome);

                String rg = e.getRg() != null && !e.getRg().isEmpty() ? e.getRg() : "-";
                PdfPCell cRg = new PdfPCell(new Phrase(rg, fontValorMono));
                cRg.setBackgroundColor(bgColor);
                cRg.setPadding(5);
                tabelaEnvolvidos.addCell(cRg);

                String tel = e.getTelefone() != null && !e.getTelefone().isEmpty() ? e.getTelefone() : "-";
                PdfPCell cTel = new PdfPCell(new Phrase(tel, fontValor));
                cTel.setBackgroundColor(bgColor);
                cTel.setPadding(5);
                tabelaEnvolvidos.addCell(cTel);
            }

            document.add(tabelaEnvolvidos);
        }

        // Narrativa (se preenchida)
        if (talao.getNarrativa() != null && !talao.getNarrativa().isEmpty()) {
            Paragraph narrativaLabel = new Paragraph("NARRATIVA/RELATO", fontSecao);
            narrativaLabel.setSpacingAfter(5);
            document.add(narrativaLabel);

            PdfPTable tabelaNarrativa = new PdfPTable(1);
            tabelaNarrativa.setWidthPercentage(100);
            tabelaNarrativa.setSpacingAfter(20);
            PdfPCell cellNarrativa = new PdfPCell(new Phrase(talao.getNarrativa(), fontValor));
            cellNarrativa.setPadding(10);
            cellNarrativa.setBackgroundColor(new java.awt.Color(248, 249, 251));
            cellNarrativa.setBorderColor(new java.awt.Color(226, 229, 235));
            tabelaNarrativa.addCell(cellNarrativa);
            document.add(tabelaNarrativa);
        }

        // Encaminhamento (se preenchido)
        if (talao.getEncaminhamento() != null && !talao.getEncaminhamento().isEmpty()) {
            PdfPTable tabelaEncaminhamento = new PdfPTable(2);
            tabelaEncaminhamento.setWidthPercentage(100);
            tabelaEncaminhamento.setWidths(new float[]{1, 1});
            tabelaEncaminhamento.setSpacingAfter(20);
            addCampo(tabelaEncaminhamento, "ENCAMINHAMENTO", talao.getEncaminhamento(), fontLabel, fontValor);
            PdfPCell emptyCell2 = new PdfPCell();
            emptyCell2.setBorder(0);
            tabelaEncaminhamento.addCell(emptyCell2);
            document.add(tabelaEncaminhamento);
        }

        // Seção Dados do Fechamento (se fechado)
        if (talao.getStatus() == StatusTalao.FECHADO && talao.getDataHoraFechamento() != null) {
            Paragraph secaoFechamento = new Paragraph("DADOS DO FECHAMENTO", fontSecaoVerde);
            secaoFechamento.setSpacingAfter(10);
            document.add(secaoFechamento);

            PdfPTable tabelaFechamento = new PdfPTable(2);
            tabelaFechamento.setWidthPercentage(100);
            tabelaFechamento.setWidths(new float[]{1, 1});
            tabelaFechamento.setSpacingAfter(15);

            addCampo(tabelaFechamento, "DATA/HORA", talao.getDataHoraFechamento().format(dtf), fontLabel, fontValor);
            addCampo(tabelaFechamento, "KM FINAL", talao.getKmFinal() + " km", fontLabel, fontValorMono);

            document.add(tabelaFechamento);

            // KM Rodados (destaque)
            int kmRodados = talao.getKmFinal() - talao.getKmInicial();
            PdfPTable tabelaKm = new PdfPTable(1);
            tabelaKm.setWidthPercentage(50);
            tabelaKm.setHorizontalAlignment(Element.ALIGN_LEFT);
            tabelaKm.setSpacingAfter(15);

            PdfPCell cellKmLabel = new PdfPCell(new Phrase("KM RODADOS", fontLabel));
            cellKmLabel.setBorder(0);
            cellKmLabel.setBackgroundColor(new java.awt.Color(240, 253, 244));
            cellKmLabel.setPaddingTop(8);
            cellKmLabel.setPaddingLeft(10);
            cellKmLabel.setPaddingBottom(2);
            tabelaKm.addCell(cellKmLabel);

            Font fontKmDestaque = new Font(Font.COURIER, 18, Font.BOLD, corVerde);
            PdfPCell cellKmValor = new PdfPCell(new Phrase(kmRodados + " km", fontKmDestaque));
            cellKmValor.setBorder(0);
            cellKmValor.setBackgroundColor(new java.awt.Color(240, 253, 244));
            cellKmValor.setPaddingLeft(10);
            cellKmValor.setPaddingBottom(10);
            tabelaKm.addCell(cellKmValor);

            document.add(tabelaKm);

            // Observações
            if (talao.getObservacoes() != null && !talao.getObservacoes().isEmpty()) {
                Paragraph obsLabel = new Paragraph("OBSERVAÇÕES", fontLabel);
                obsLabel.setSpacingAfter(3);
                document.add(obsLabel);

                PdfPTable tabelaObs = new PdfPTable(1);
                tabelaObs.setWidthPercentage(100);
                tabelaObs.setSpacingAfter(20);
                PdfPCell cellObs = new PdfPCell(new Phrase(talao.getObservacoes(), fontValor));
                cellObs.setPadding(10);
                cellObs.setBackgroundColor(new java.awt.Color(248, 249, 251));
                cellObs.setBorderColor(new java.awt.Color(226, 229, 235));
                tabelaObs.addCell(cellObs);
                document.add(tabelaObs);
            }
        }

        // Seção de Anexos
        List<TalaoAnexo> anexos = anexoService.listarPorTalao(id);
        if (anexos != null && !anexos.isEmpty()) {
            // Nova página para anexos se houver muitos
            document.newPage();

            Paragraph secaoAnexos = new Paragraph("ANEXOS", fontSecao);
            secaoAnexos.setSpacingAfter(15);
            document.add(secaoAnexos);

            int countImagens = 0;
            for (TalaoAnexo anexo : anexos) {
                try {
                    if (anexo.isImagem()) {
                        // Adicionar imagem
                        byte[] imagemBytes = anexoService.getArquivo(anexo);
                        Image imagem = Image.getInstance(imagemBytes);

                        // Redimensionar para caber na página (max 450px largura)
                        float maxWidth = 450f;
                        float maxHeight = 350f;
                        if (imagem.getWidth() > maxWidth || imagem.getHeight() > maxHeight) {
                            imagem.scaleToFit(maxWidth, maxHeight);
                        }

                        // Legenda da imagem
                        Paragraph legendaImg = new Paragraph();
                        String descricao = anexo.getDescricao() != null && !anexo.getDescricao().isEmpty()
                            ? anexo.getDescricao()
                            : anexo.getNomeOriginal();
                        legendaImg.add(new Phrase(descricao + " - ", fontLabel));
                        legendaImg.add(new Phrase(anexo.getDataUpload().format(dtf), new Font(Font.HELVETICA, 8, Font.ITALIC, java.awt.Color.GRAY)));
                        legendaImg.setSpacingBefore(10);
                        legendaImg.setSpacingAfter(5);
                        document.add(legendaImg);

                        // Adicionar imagem com borda
                        PdfPTable imgTable = new PdfPTable(1);
                        imgTable.setWidthPercentage(100);
                        imgTable.setHorizontalAlignment(Element.ALIGN_CENTER);

                        PdfPCell imgCell = new PdfPCell(imagem);
                        imgCell.setBorderColor(new java.awt.Color(226, 229, 235));
                        imgCell.setPadding(5);
                        imgCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        imgTable.addCell(imgCell);

                        imgTable.setSpacingAfter(15);
                        document.add(imgTable);

                        countImagens++;

                        // Nova página a cada 2 imagens
                        if (countImagens % 2 == 0 && countImagens < anexos.stream().filter(TalaoAnexo::isImagem).count()) {
                            document.newPage();
                        }
                    } else {
                        // Para PDFs e outros arquivos, apenas listar
                        Paragraph arquivoInfo = new Paragraph();
                        arquivoInfo.add(new Phrase("Arquivo: ", fontLabel));
                        arquivoInfo.add(new Phrase(anexo.getNomeOriginal() + " (" + anexo.getTamanhoFormatado() + ")", fontValor));
                        if (anexo.getDescricao() != null && !anexo.getDescricao().isEmpty()) {
                            arquivoInfo.add(new Phrase(" - " + anexo.getDescricao(), new Font(Font.HELVETICA, 9, Font.ITALIC)));
                        }
                        arquivoInfo.setSpacingAfter(8);
                        document.add(arquivoInfo);
                    }
                } catch (Exception e) {
                    // Se falhar ao carregar o anexo, apenas informa
                    Paragraph erroAnexo = new Paragraph("Anexo indisponivel: " + anexo.getNomeOriginal(),
                        new Font(Font.HELVETICA, 9, Font.ITALIC, java.awt.Color.GRAY));
                    erroAnexo.setSpacingAfter(5);
                    document.add(erroAnexo);
                }
            }
        }

        // Rodapé
        Paragraph rodape = new Paragraph();
        rodape.add(new Phrase("\n\n________________________________________\n", new Font(Font.HELVETICA, 10)));
        rodape.add(new Phrase("Assinatura do Responsável", fontLabel));
        rodape.setAlignment(Element.ALIGN_CENTER);
        document.add(rodape);

        // Data de impressão
        Paragraph dataImpressao = new Paragraph(
            "\nDocumento gerado em: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
            " | Control GCM - Jales",
            new Font(Font.HELVETICA, 8, Font.ITALIC, java.awt.Color.GRAY)
        );
        dataImpressao.setAlignment(Element.ALIGN_CENTER);
        document.add(dataImpressao);

        document.close();
    }

    private void addCampo(PdfPTable table, String label, String valor, Font fontLabel, Font fontValor) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(0);
        cell.setPaddingBottom(8);

        Paragraph p = new Paragraph();
        p.add(new Phrase(label + "\n", fontLabel));
        p.add(new Phrase(valor, fontValor));
        cell.addElement(p);

        table.addCell(cell);
    }

    // ========== MAPA DE CALOR ==========

    /**
     * Página do mapa de calor de talões
     */
    @GetMapping("/mapa")
    public String mapaCalor(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            @RequestParam(name = "naturezaId", required = false) Long naturezaId,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {

        if (periodo < 7) periodo = 7;
        if (periodo > 90) periodo = 90;

        model.addAttribute("currentPage", "talao-mapa");
        model.addAttribute("periodoSelecionado", periodo);
        model.addAttribute("naturezaId", naturezaId);
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("statsMapaCalor", talaoService.getEstatisticasMapaCalor(periodo));

        // Coordenadas centrais de Jales-SP
        model.addAttribute("centerLat", -20.2686);
        model.addAttribute("centerLng", -50.5461);
        model.addAttribute("defaultZoom", 14);

        // Se for requisição HTMX, retornar apenas o conteúdo
        if ("true".equals(hxRequest)) {
            return "talao/mapa :: mapa-content";
        }

        return "talao/mapa";
    }

    /**
     * Endpoint REST para dados do mapa de calor (JSON)
     */
    @GetMapping("/mapa/dados")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDadosMapaCalor(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            @RequestParam(name = "naturezaId", required = false) Long naturezaId) {

        // periodo 0 = todo periodo (sem filtro de data)
        if (periodo != 0) {
            if (periodo < 7) periodo = 7;
            if (periodo > 90) periodo = 90;
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("pontos", talaoService.getDadosMapaCalor(periodo, naturezaId));
        response.put("stats", talaoService.getEstatisticasMapaCalor(periodo));
        response.put("periodo", periodo);

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint REST para buscar talões em uma área específica (clique no mapa)
     */
    @GetMapping("/mapa/area")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTaloesNaArea(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "0.5") Double raio,
            @RequestParam(name = "periodo", defaultValue = "30") int periodo) {

        // periodo 0 = todo periodo (sem filtro de data)
        if (periodo != 0) {
            if (periodo < 7) periodo = 7;
            if (periodo > 90) periodo = 90;
        }

        List<Talao> taloes = talaoService.buscarTaloesNaArea(lat, lng, raio, periodo);

        List<Map<String, Object>> taloesSimplificados = new java.util.ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (Talao t : taloes) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("numero", t.getNumero());
            item.put("natureza", t.getNatureza() != null ? t.getNatureza().getDescricao() : "-");
            item.put("local", t.getLocal());
            item.put("data", t.getDataHoraAbertura().format(fmt));
            item.put("status", t.getStatus().name());
            item.put("statusDescricao", t.getStatus() == StatusTalao.ABERTO ? "Aberto" : "Fechado");
            item.put("viatura", t.getViatura() != null ? t.getViatura().getPrefixo() : "-");
            taloesSimplificados.add(item);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("taloes", taloesSimplificados);
        response.put("total", taloes.size());
        response.put("lat", lat);
        response.put("lng", lng);
        response.put("raio", raio);

        return ResponseEntity.ok(response);
    }

    /**
     * Converte lista de Viaturas para lista de mapas simples (para JSON inline no Thymeleaf)
     * Evita problemas de serializacao com entidades JPA completas
     */
    private List<Map<String, Object>> toViaturasJson(List<com.demo.MVPGCM.modules.frota.model.Viatura> viaturas) {
        return viaturas.stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getId());
            map.put("prefixo", v.getPrefixo());
            map.put("placa", v.getPlaca());
            map.put("kmAtual", v.getKmAtual());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * Converte lista de GCMs para lista de mapas simples (para JSON inline no Thymeleaf)
     * Evita problemas de serializacao com entidades JPA completas (byte[] foto, lazy loading)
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
