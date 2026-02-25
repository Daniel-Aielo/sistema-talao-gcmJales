package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.BancoHorasRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class BancoHorasService {

    private static final Logger log = LoggerFactory.getLogger(BancoHorasService.class);

    @Autowired
    private BancoHorasRepository bancoHorasRepository;

    // === CRIACAO DE DEBITO ===

    /**
     * Registra debito quando uma troca é aprovada.
     * PRIMEIRO compensa débitos que o substituto tenha com o solicitante,
     * DEPOIS cria novos débitos apenas para os dias restantes.
     *
     * Exemplo: Se A deve 2 dias a B, e A vai cobrir 1 dia de B:
     * - Compensa 1 dos 2 débitos de A para B
     * - NÃO cria novo débito de B para A (foi compensação)
     * - Resultado: A ainda deve 1 dia a B
     *
     * @param troca Troca aprovada
     * @return Lista de registros criados (pode ser vazia se tudo foi compensado)
     */
    @Transactional
    public List<BancoHoras> registrarDebitoTroca(TrocaPlantao troca) {
        // Evitar duplicidade
        if (bancoHorasRepository.existsByTrocaOrigem(troca)) {
            return bancoHorasRepository.findByTrocaOrigem(troca);
        }

        Gcm solicitante = troca.getSolicitante();  // Quem pediu a troca (ficaria devendo)
        Gcm substituto = troca.getSubstituto();    // Quem vai cobrir (ganharia crédito)

        int diasTroca = troca.getTotalDias();

        // PRIMEIRO: Verificar se o substituto deve ao solicitante
        // Se sim, esta troca serve para COMPENSAR essa dívida
        List<BancoHoras> debitosDoSubstituto = bancoHorasRepository
            .findDebitosPendentesEntre(substituto, solicitante);

        int diasCompensados = 0;
        for (BancoHoras debito : debitosDoSubstituto) {
            if (diasCompensados >= diasTroca) {
                break;
            }
            debito.compensar(troca);
            diasCompensados += debito.getQuantidade();
        }

        if (diasCompensados > 0) {
            bancoHorasRepository.saveAll(debitosDoSubstituto);
            log.info("Troca #{}: Compensados {} dia(s) - {} quitou débito com {}",
                troca.getId(), diasCompensados, substituto.getNome(), solicitante.getNome());
        }

        // DEPOIS: Criar novos débitos apenas para dias NÃO compensados
        int diasRestantes = diasTroca - diasCompensados;
        if (diasRestantes <= 0) {
            log.info("Troca #{}: Todos os {} dia(s) foram compensação, nenhum novo débito criado",
                troca.getId(), diasTroca);
            return new ArrayList<>();
        }

        // Criar registros de débito para os dias restantes
        List<BancoHoras> registros = new ArrayList<>();

        if (troca.isMultiplasDatas() && troca.getItens() != null) {
            int diasCriados = 0;
            for (TrocaPlantaoItem item : troca.getItens()) {
                if (diasCriados >= diasRestantes) {
                    break;
                }
                if (item.getStatus() == StatusTrocaItem.EFETIVADO) {
                    BancoHoras bh = criarRegistro(solicitante, substituto, item.getData(), troca);
                    registros.add(bh);
                    diasCriados++;
                }
            }
        } else {
            BancoHoras bh = criarRegistro(solicitante, substituto, troca.getData(), troca);
            registros.add(bh);
        }

        if (!registros.isEmpty()) {
            log.info("Troca #{}: Criados {} novo(s) débito(s) - {} deve a {}",
                troca.getId(), registros.size(), solicitante.getNome(), substituto.getNome());
        }

        return bancoHorasRepository.saveAll(registros);
    }

    private BancoHoras criarRegistro(Gcm devedor, Gcm credor, LocalDate dataPlantao, TrocaPlantao troca) {
        BancoHoras bh = new BancoHoras();
        bh.setDevedor(devedor);
        bh.setCredor(credor);
        bh.setDataPlantao(dataPlantao);
        bh.setTrocaOrigem(troca);
        bh.setQuantidade(1);
        bh.setStatus(StatusBancoHoras.PENDENTE);
        bh.setGeraDebito(true); // Trocas sempre geram debito
        return bh;
    }

    // === REGISTRO DE OCORRENCIAS ===

    /**
     * Registra credito/debito quando uma ocorrencia com substituto e registrada.
     * - TROCA e FALTA geram debito (quem foi coberto deve a quem cobriu)
     * - ATESTADO, LICENCA, FERIAS, DISPENSA geram apenas credito (sao direitos)
     * - COBERTURA EXTRA gera apenas credito
     *
     * @param ocorrencia Ocorrencia com substituto atribuido
     * @return Registro criado ou null se nao aplicavel
     */
    @Transactional
    public BancoHoras registrarDeOcorrencia(EscalaOcorrencia ocorrencia) {
        // Verificar se ja existe registro para esta ocorrencia
        if (bancoHorasRepository.existsByOcorrenciaOrigem(ocorrencia)) {
            log.debug("Banco de horas ja registrado para ocorrencia {}", ocorrencia.getId());
            return bancoHorasRepository.findByOcorrenciaOrigem(ocorrencia).get(0);
        }

        // Verificar se tem substituto
        if (ocorrencia.getGcmSubstituto() == null) {
            log.debug("Ocorrencia {} sem substituto, nao gera banco de horas", ocorrencia.getId());
            return null;
        }

        // Verificar se o tipo gera credito no banco de horas
        if (!ocorrencia.getTipo().isGeraCreditoBancoHoras()) {
            log.debug("Tipo {} nao gera credito no banco de horas", ocorrencia.getTipo());
            return null;
        }

        Gcm gcmOriginal = ocorrencia.getGcmOriginal();  // Quem foi coberto
        Gcm gcmSubstituto = ocorrencia.getGcmSubstituto();  // Quem cobriu (ganha credito)
        boolean geraDebito = ocorrencia.getTipo().isGeraDebitoBancoHoras();

        BancoHoras bh = new BancoHoras();
        bh.setDevedor(gcmOriginal);
        bh.setCredor(gcmSubstituto);
        bh.setDataPlantao(ocorrencia.getData());
        bh.setOcorrenciaOrigem(ocorrencia);
        bh.setQuantidade(1);
        bh.setStatus(StatusBancoHoras.PENDENTE);
        bh.setGeraDebito(geraDebito);

        if (geraDebito) {
            bh.setObservacao(ocorrencia.getTipo().getDescricao() + " - " + gcmOriginal.getNome() + " deve a " + gcmSubstituto.getNome());
            log.info("Banco de horas: {} deve 1 dia a {} ({})",
                gcmOriginal.getNome(), gcmSubstituto.getNome(), ocorrencia.getTipo().getDescricao());
        } else {
            bh.setObservacao(ocorrencia.getTipo().getDescricao() + " - Credito para " + gcmSubstituto.getNome() + " (sem debito)");
            log.info("Banco de horas: {} ganhou 1 credito por cobrir {} ({}, sem debito)",
                gcmSubstituto.getNome(), gcmOriginal.getNome(), ocorrencia.getTipo().getDescricao());
        }

        return bancoHorasRepository.save(bh);
    }

    /**
     * Remove registro de banco de horas quando ocorrencia e excluida
     */
    @Transactional
    public void removerDeOcorrencia(EscalaOcorrencia ocorrencia) {
        List<BancoHoras> registros = bancoHorasRepository.findByOcorrenciaOrigem(ocorrencia);
        if (!registros.isEmpty()) {
            bancoHorasRepository.deleteAll(registros);
            log.info("Removido(s) {} registro(s) de banco de horas da ocorrencia {}", registros.size(), ocorrencia.getId());
        }
    }

    /**
     * Atualiza registro de banco de horas quando substituto e alterado
     */
    @Transactional
    public BancoHoras atualizarDeOcorrencia(EscalaOcorrencia ocorrencia) {
        // Remove registros antigos
        removerDeOcorrencia(ocorrencia);

        // Cria novo se tem substituto
        if (ocorrencia.getGcmSubstituto() != null) {
            return registrarDeOcorrencia(ocorrencia);
        }
        return null;
    }

    // === COMPENSACAO ===

    /**
     * Tenta compensar debitos automaticamente quando uma troca inversa é aprovada.
     * Ex: Se A devia a B e agora A vai cobrir B, compensa o debito.
     *
     * @param troca Troca aprovada onde o antigo devedor agora cobre
     * @return Numero de dias compensados
     */
    @Transactional
    public int tentarCompensarAutomaticamente(TrocaPlantao troca) {
        // Na troca, o substituto é quem vai cobrir
        // Se o substituto tem debito com o solicitante, podemos compensar
        Gcm quemVaiCobrir = troca.getSubstituto();
        Gcm quemSeraCoberto = troca.getSolicitante();

        // Buscar debitos onde quem vai cobrir deve a quem sera coberto
        List<BancoHoras> debitosPendentes = bancoHorasRepository
            .findDebitosPendentesEntre(quemVaiCobrir, quemSeraCoberto);

        if (debitosPendentes.isEmpty()) {
            return 0;
        }

        // Quantos dias estao sendo trocados agora
        int diasTroca = troca.getTotalDias();
        int diasCompensados = 0;

        for (BancoHoras debito : debitosPendentes) {
            if (diasCompensados >= diasTroca) {
                break;
            }
            debito.compensar(troca);
            diasCompensados += debito.getQuantidade();
        }

        bancoHorasRepository.saveAll(debitosPendentes);

        return diasCompensados;
    }

    /**
     * Compensa manualmente um debito especifico
     */
    @Transactional
    public void compensarManualmente(Long bancoHorasId, String observacao) {
        BancoHoras bh = bancoHorasRepository.findById(bancoHorasId)
            .orElseThrow(() -> new RuntimeException("Registro nao encontrado"));

        if (!bh.isPendente()) {
            throw new RuntimeException("Este debito ja foi " + bh.getStatus().getDescricao().toLowerCase());
        }

        bh.setStatus(StatusBancoHoras.COMPENSADO);
        bh.setDataCompensacao(java.time.LocalDateTime.now());
        bh.setObservacao(observacao);
        bancoHorasRepository.save(bh);
    }

    /**
     * Cancela um debito (ex: troca foi cancelada posteriormente)
     */
    @Transactional
    public void cancelar(Long bancoHorasId, String motivo) {
        BancoHoras bh = bancoHorasRepository.findById(bancoHorasId)
            .orElseThrow(() -> new RuntimeException("Registro nao encontrado"));

        bh.cancelar(motivo);
        bancoHorasRepository.save(bh);
    }

    // === CONSULTAS DE SALDO ===

    /**
     * Calcula o saldo de um GCM.
     * Saldo positivo = tem creditos a receber
     * Saldo negativo = deve dias
     */
    public int calcularSaldo(Gcm gcm) {
        int creditos = bancoHorasRepository.countCreditosPendentes(gcm);
        int debitos = bancoHorasRepository.countDebitosPendentes(gcm);
        return creditos - debitos;
    }

    /**
     * Retorna resumo do saldo de um GCM
     */
    public Map<String, Object> getSaldoResumido(Gcm gcm) {
        int creditos = bancoHorasRepository.countCreditosPendentes(gcm);
        int debitos = bancoHorasRepository.countDebitosPendentes(gcm);

        Map<String, Object> resumo = new HashMap<>();
        resumo.put("creditos", creditos);
        resumo.put("debitos", debitos);
        resumo.put("saldo", creditos - debitos);
        resumo.put("devedores", bancoHorasRepository.findDevedores(gcm));
        resumo.put("credores", bancoHorasRepository.findCredores(gcm));

        return resumo;
    }

    /**
     * Verifica quanto um GCM deve a outro especifico
     */
    public int getDebitoEntre(Gcm devedor, Gcm credor) {
        return bancoHorasRepository.countDebitoEntre(devedor, credor);
    }

    // === SUGESTOES PARA TROCA ===

    /**
     * Sugere GCMs para troca baseado em debitos pendentes.
     * Prioriza quem deve ao solicitante (eles podem compensar cobrindo).
     */
    public List<SugestaoTroca> sugerirSubstitutos(Gcm solicitante) {
        List<Gcm> devedores = bancoHorasRepository.findDevedores(solicitante);

        List<SugestaoTroca> sugestoes = new ArrayList<>();
        for (Gcm devedor : devedores) {
            int diasDevidos = bancoHorasRepository.countDebitoEntre(devedor, solicitante);
            sugestoes.add(new SugestaoTroca(devedor, diasDevidos,
                "Deve " + diasDevidos + " dia(s) a voce"));
        }

        // Ordenar por quantidade de debito (quem deve mais primeiro)
        sugestoes.sort((a, b) -> Integer.compare(b.getDiasDevidos(), a.getDiasDevidos()));

        return sugestoes;
    }

    // === HISTORICO ===

    public List<BancoHoras> getHistorico(Gcm gcm) {
        return bancoHorasRepository.findHistoricoByGcm(gcm);
    }

    public List<BancoHoras> getDebitosPendentes(Gcm gcm) {
        return bancoHorasRepository.findDebitosPendentes(gcm, StatusBancoHoras.PENDENTE);
    }

    public List<BancoHoras> getCreditosPendentes(Gcm gcm) {
        return bancoHorasRepository.findByCredorAndStatusOrderByDataCriacaoAsc(gcm, StatusBancoHoras.PENDENTE);
    }

    // === DASHBOARD ===

    public Map<String, Object> getEstatisticasGerais() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPendentes", bancoHorasRepository.countTotalPendentes());
        stats.put("rankingCredores", formatarRanking(bancoHorasRepository.rankingCredores()));
        stats.put("rankingDevedores", formatarRanking(bancoHorasRepository.rankingDevedores()));

        return stats;
    }

    private List<Map<String, Object>> formatarRanking(List<Object[]> ranking) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Object[] item : ranking) {
            Map<String, Object> map = new HashMap<>();
            map.put("gcm", item[0]);
            map.put("total", ((Number) item[1]).intValue());
            resultado.add(map);
        }
        return resultado;
    }

    // === CLASSE AUXILIAR ===

    public static class SugestaoTroca {
        private final Gcm gcm;
        private final int diasDevidos;
        private final String motivo;

        public SugestaoTroca(Gcm gcm, int diasDevidos, String motivo) {
            this.gcm = gcm;
            this.diasDevidos = diasDevidos;
            this.motivo = motivo;
        }

        public Gcm getGcm() {
            return gcm;
        }

        public int getDiasDevidos() {
            return diasDevidos;
        }

        public String getMotivo() {
            return motivo;
        }
    }
}
