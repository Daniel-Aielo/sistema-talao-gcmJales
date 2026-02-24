package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.SituacaoGcm;
import com.demo.MVPGCM.model.PostoGcm;
import com.demo.MVPGCM.service.GcmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/efetivo/agentes")
public class GcmController {

    @Autowired
    private GcmService gcmService;

    @GetMapping
    public String listar(
            @RequestParam(required = false) SituacaoGcm situacao,
            @RequestParam(required = false) PostoGcm posto,
            @RequestParam(required = false) String lotacao,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        model.addAttribute("currentPage", "agentes");

        // Aplicar filtros com paginacao
        Page<Gcm> gcmsPage;
        boolean temFiltros = situacao != null || posto != null || lotacao != null || ativo != null ||
            (busca != null && !busca.trim().isEmpty());

        if (temFiltros) {
            gcmsPage = gcmService.buscarComFiltrosPaginado(ativo, situacao, posto, lotacao, busca, page);
        } else {
            gcmsPage = gcmService.listarTodosPaginado(page);
        }

        model.addAttribute("gcms", gcmsPage.getContent());
        model.addAttribute("paginaAtual", page);
        model.addAttribute("totalPaginas", gcmsPage.getTotalPages());
        model.addAttribute("totalItens", gcmsPage.getTotalElements());
        model.addAttribute("temProxima", gcmsPage.hasNext());
        model.addAttribute("temAnterior", gcmsPage.hasPrevious());

        // Dados para filtros
        model.addAttribute("situacoes", gcmService.getSituacoesDisponiveis());
        model.addAttribute("postos", gcmService.getPostosDisponiveis());
        model.addAttribute("lotacoes", gcmService.listarLotacoes());

        // Filtros selecionados
        model.addAttribute("situacaoSelecionada", situacao);
        model.addAttribute("postoSelecionado", posto);
        model.addAttribute("lotacaoSelecionada", lotacao);
        model.addAttribute("ativoSelecionado", ativo);
        model.addAttribute("buscaAtual", busca);

        // Estatisticas
        model.addAttribute("estatisticas", gcmService.getEstatisticasGerais());
        model.addAttribute("gcmsComAlertas", gcmService.listarComAlertas());

        return "efetivo/agentes/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "agentes");
        Gcm gcm = new Gcm();
        gcm.setSituacao(SituacaoGcm.ATIVO);
        gcm.setPosto(PostoGcm.GCM);
        model.addAttribute("gcm", gcm);
        addFormAttributes(model);
        return "efetivo/agentes/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var gcm = gcmService.buscarPorId(id);
        if (gcm.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "GCM nao encontrado");
            return "redirect:/efetivo/agentes";
        }
        model.addAttribute("currentPage", "agentes");
        model.addAttribute("gcm", gcm.get());
        addFormAttributes(model);
        return "efetivo/agentes/form";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var gcm = gcmService.buscarPorId(id);
        if (gcm.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "GCM nao encontrado");
            return "redirect:/efetivo/agentes";
        }
        model.addAttribute("currentPage", "agentes");
        model.addAttribute("gcm", gcm.get());
        model.addAttribute("situacoes", gcmService.getSituacoesDisponiveis());
        // Historico de situacao
        model.addAttribute("historicoSituacao", gcmService.buscarHistoricoSituacao(id));
        return "efetivo/agentes/ver";
    }

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Gcm gcm,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAdmissao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataNascimento,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate validadePorte,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cnhValidade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ultimaAvaliacaoPsicologica,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate proximaAvaliacaoPsicologica,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ultimoTreinamentoTiro,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate proximoTreinamentoTiro,
            @RequestParam(required = false) MultipartFile fotoArquivo,
            RedirectAttributes redirectAttributes) {

        try {
            // Setar datas
            gcm.setDataAdmissao(dataAdmissao);
            gcm.setDataNascimento(dataNascimento);
            gcm.setValidadePorte(validadePorte);
            gcm.setCnhValidade(cnhValidade);
            gcm.setUltimaAvaliacaoPsicologica(ultimaAvaliacaoPsicologica);
            gcm.setProximaAvaliacaoPsicologica(proximaAvaliacaoPsicologica);
            gcm.setUltimoTreinamentoTiro(ultimoTreinamentoTiro);
            gcm.setProximoTreinamentoTiro(proximoTreinamentoTiro);

            // Validar matricula unica
            if (gcm.getId() == null && gcmService.existeMatricula(gcm.getMatricula())) {
                redirectAttributes.addFlashAttribute("erro", "Matricula ja cadastrada");
                return "redirect:/efetivo/agentes/novo";
            }
            if (gcm.getId() != null && gcmService.existeMatriculaOutroGcm(gcm.getMatricula(), gcm.getId())) {
                redirectAttributes.addFlashAttribute("erro", "Matricula ja cadastrada para outro GCM");
                return "redirect:/efetivo/agentes/editar/" + gcm.getId();
            }

            // Salvar com foto se houver
            if (fotoArquivo != null && !fotoArquivo.isEmpty()) {
                gcmService.salvarComFoto(gcm, fotoArquivo);
            } else {
                // Manter foto existente se editando
                if (gcm.getId() != null) {
                    gcmService.buscarPorId(gcm.getId()).ifPresent(gcmExistente -> {
                        if (gcmExistente.getFoto() != null) {
                            gcm.setFoto(gcmExistente.getFoto());
                            gcm.setFotoTipo(gcmExistente.getFotoTipo());
                        }
                    });
                }
                gcmService.salvar(gcm);
            }

            redirectAttributes.addFlashAttribute("mensagem", "GCM salvo com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar: " + e.getMessage());
        }

        return "redirect:/efetivo/agentes";
    }

    @GetMapping("/foto/{id}")
    public ResponseEntity<byte[]> getFoto(@PathVariable Long id) {
        return gcmService.buscarPorId(id)
            .filter(Gcm::temFoto)
            .map(gcm -> ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(gcm.getFotoTipo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(gcm.getFoto()))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/situacao/{id}")
    public String alterarSituacao(
            @PathVariable Long id,
            @RequestParam SituacaoGcm situacao,
            @RequestParam(required = false) String motivo,
            @RequestParam(required = false) String observacao,
            RedirectAttributes redirectAttributes) {

        String motivoFinal = (motivo != null && !motivo.trim().isEmpty()) ? motivo : "Alteracao de situacao";
        if (observacao != null && !observacao.trim().isEmpty()) {
            gcmService.alterarSituacao(id, situacao, motivoFinal, observacao);
        } else {
            gcmService.alterarSituacao(id, situacao, motivoFinal);
        }
        redirectAttributes.addFlashAttribute("mensagem", "Situacao alterada para " + situacao.getDescricao());
        return "redirect:/efetivo/agentes/ver/" + id;
    }

    @PostMapping("/desativar/{id}")
    public String desativar(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo,
            RedirectAttributes redirectAttributes) {
        String motivoFinal = (motivo != null && !motivo.trim().isEmpty()) ? motivo : "Desativacao do cadastro";
        gcmService.desativar(id, motivoFinal);
        redirectAttributes.addFlashAttribute("mensagem", "GCM desativado!");
        return "redirect:/efetivo/agentes";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(
            @PathVariable Long id,
            @RequestParam(required = false) String motivo,
            RedirectAttributes redirectAttributes) {
        String motivoFinal = (motivo != null && !motivo.trim().isEmpty()) ? motivo : "Reativacao do cadastro";
        gcmService.ativar(id, motivoFinal);
        redirectAttributes.addFlashAttribute("mensagem", "GCM ativado!");
        return "redirect:/efetivo/agentes";
    }

    // Pagina de alertas do efetivo
    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("currentPage", "agentes");
        model.addAttribute("porteVencendo", gcmService.listarComPorteVencendo());
        model.addAttribute("cnhVencendo", gcmService.listarComCnhVencendo());
        model.addAttribute("avaliacaoVencendo", gcmService.listarComAvaliacaoVencendo());
        model.addAttribute("treinamentoVencendo", gcmService.listarComTreinamentoTiroVencendo());
        return "efetivo/agentes/alertas";
    }

    private void addFormAttributes(Model model) {
        model.addAttribute("situacoes", gcmService.getSituacoesDisponiveis());
        model.addAttribute("postos", gcmService.getPostosDisponiveis());
        model.addAttribute("lotacoes", gcmService.listarLotacoes());
        model.addAttribute("cnhCategorias", gcmService.getCnhCategorias());
        model.addAttribute("tiposSanguineos", gcmService.getTiposSanguineos());
    }
}
