package com.demo.MVPGCM.modules.efetivo.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaHistoricoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EscalaHistoricoService {

    @Autowired
    private EscalaHistoricoRepository historicoRepository;

    // === REGISTRAR ALTERACOES ===

    @Transactional
    public void registrarCriacao(Escala escala, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ESCALA_CRIADA,
            "Escala criada para " + escala.getTurno().getNome(), usuario);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarPublicacao(Escala escala, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ESCALA_PUBLICADA,
            "Escala publicada e disponivel para consulta", usuario);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarEncerramento(Escala escala, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ESCALA_ENCERRADA,
            "Escala encerrada", usuario);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarDuplicacao(Escala escalaOrigem, Escala escalaDestino, Usuario usuario) {
        // Registra na escala de origem
        EscalaHistorico h1 = new EscalaHistorico(escalaOrigem, TipoAlteracaoEscala.ESCALA_DUPLICADA,
            "Escala duplicada para " + escalaDestino.getMesAnoFormatado(), usuario);
        historicoRepository.save(h1);

        // Registra na escala de destino
        EscalaHistorico h2 = new EscalaHistorico(escalaDestino, TipoAlteracaoEscala.ESCALA_CRIADA,
            "Escala criada a partir de " + escalaOrigem.getMesAnoFormatado(), usuario);
        historicoRepository.save(h2);
    }

    @Transactional
    public void registrarItemAdicionado(Escala escala, Gcm gcm, LocalDate data, TipoEscalaItem tipo, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ITEM_ADICIONADO,
            gcm.getNome() + " adicionado em " + formatarData(data) + " (" + tipo.getDescricao() + ")", usuario);
        h.setGcmAfetado(gcm);
        h.setDataAfetada(data);
        h.setDadosNovos(tipo.name());
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarItemRemovido(Escala escala, Gcm gcm, LocalDate data, TipoEscalaItem tipo, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ITEM_REMOVIDO,
            gcm.getNome() + " removido de " + formatarData(data), usuario);
        h.setGcmAfetado(gcm);
        h.setDataAfetada(data);
        h.setDadosAnteriores(tipo != null ? tipo.name() : null);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarItemAlterado(Escala escala, Gcm gcm, LocalDate data,
                                       TipoEscalaItem tipoAnterior, TipoEscalaItem tipoNovo, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ITEM_ALTERADO,
            gcm.getNome() + " em " + formatarData(data) + ": " +
            tipoAnterior.getDescricao() + " -> " + tipoNovo.getDescricao(), usuario);
        h.setGcmAfetado(gcm);
        h.setDataAfetada(data);
        h.setDadosAnteriores(tipoAnterior.name());
        h.setDadosNovos(tipoNovo.name());
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarGeracaoAutomatica(Escala escala, int qtdItens, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.GERACAO_AUTOMATICA,
            "Geracao automatica: " + qtdItens + " itens criados", usuario);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarLimpeza(Escala escala, int qtdItensRemovidos, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.ESCALA_LIMPA,
            "Escala limpa: " + qtdItensRemovidos + " itens removidos", usuario);
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarOcorrencia(Escala escala, EscalaOcorrencia ocorrencia, Usuario usuario) {
        String desc = ocorrencia.getTipo().getDescricao() + " registrada para " +
                      ocorrencia.getGcmOriginal().getNome() + " em " + formatarData(ocorrencia.getData());
        if (ocorrencia.getGcmSubstituto() != null) {
            desc += " (substituto: " + ocorrencia.getGcmSubstituto().getNome() + ")";
        }

        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.OCORRENCIA_REGISTRADA, desc, usuario);
        h.setGcmAfetado(ocorrencia.getGcmOriginal());
        h.setDataAfetada(ocorrencia.getData());
        historicoRepository.save(h);
    }

    @Transactional
    public void registrarSubstitutoAtribuido(Escala escala, EscalaOcorrencia ocorrencia, Usuario usuario) {
        EscalaHistorico h = new EscalaHistorico(escala, TipoAlteracaoEscala.SUBSTITUTO_ATRIBUIDO,
            ocorrencia.getGcmSubstituto().getNome() + " atribuido como substituto de " +
            ocorrencia.getGcmOriginal().getNome() + " em " + formatarData(ocorrencia.getData()), usuario);
        h.setGcmAfetado(ocorrencia.getGcmSubstituto());
        h.setDataAfetada(ocorrencia.getData());
        historicoRepository.save(h);
    }

    // === CONSULTAS ===

    public List<EscalaHistorico> listarPorEscala(Escala escala) {
        return historicoRepository.findByEscalaOrderByCriadoEmDesc(escala);
    }

    public List<EscalaHistorico> listarPorEscala(Escala escala, int limite) {
        return historicoRepository.findByEscalaComLimite(escala, limite);
    }

    public List<EscalaHistorico> listarPorGcm(Gcm gcm) {
        return historicoRepository.findByGcmAfetadoOrderByCriadoEmDesc(gcm);
    }

    public List<EscalaHistorico> listarAlteracoesRecentes() {
        return historicoRepository.findAlteracoesRecentes(LocalDateTime.now().minusHours(24));
    }

    public long contarAlteracoes(Escala escala) {
        return historicoRepository.countByEscala(escala);
    }

    // === UTILITARIOS ===

    private String formatarData(LocalDate data) {
        return data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
    }
}
