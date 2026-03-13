package com.demo.MVPGCM.modules.frota.service;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;

import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;

@Service
public class AbastecimentoService {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private AbastecimentoRepository abastecimentoRepository;

    @Autowired
    private ViaturaRepository viaturaRepository;

    public List<Abastecimento> listarComFiltros(Long viaturaId, String dataInicioStr, String dataFimStr, String posto) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Abastecimento> query = cb.createQuery(Abastecimento.class);
        Root<Abastecimento> root = query.from(Abastecimento.class);
        List<Predicate> predicates = new ArrayList<>();

        if (viaturaId != null) {
            predicates.add(cb.equal(root.get("viatura").get("id"), viaturaId));
        }

        if (dataInicioStr != null && !dataInicioStr.isEmpty()) {
            LocalDateTime inicio = LocalDate.parse(dataInicioStr).atStartOfDay();
            predicates.add(cb.greaterThanOrEqualTo(root.get("dataHora"), inicio));
        }

        if (dataFimStr != null && !dataFimStr.isEmpty()) {
            LocalDateTime fim = LocalDate.parse(dataFimStr).atTime(23, 59, 59);
            predicates.add(cb.lessThanOrEqualTo(root.get("dataHora"), fim));
        }

        if (posto != null && !posto.isEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("posto")), "%" + posto.toLowerCase() + "%"));
        }

        query.where(predicates.toArray(new Predicate[0]));
        query.orderBy(cb.desc(root.get("dataHora")));

        return entityManager.createQuery(query).getResultList();
    }

    public List<Abastecimento> listarTodos() {
        return abastecimentoRepository.findAllByOrderByDataHoraDesc();
    }

    public List<Abastecimento> listarPorViatura(Long viaturaId) {
        return abastecimentoRepository.findByViaturaIdOrderByDataHoraDesc(viaturaId);
    }

    /**
     * Lista abastecimentos do responsavel (para mobile)
     */
    public List<Abastecimento> listarPorResponsavel(Long responsavelId) {
        return abastecimentoRepository.findByResponsavelIdOrderByDataHoraDesc(responsavelId);
    }

    public Optional<Abastecimento> buscarPorId(Long id) {
        return abastecimentoRepository.findById(id);
    }

    public Abastecimento salvar(Abastecimento abastecimento) {
        // Calcular preço por litro se não informado
        if (abastecimento.getPrecoLitro() == null && abastecimento.getLitros() != null
            && abastecimento.getValorTotal() != null
            && abastecimento.getLitros().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal preco = abastecimento.getValorTotal()
                .divide(abastecimento.getLitros(), 3, RoundingMode.HALF_UP);
            abastecimento.setPrecoLitro(preco);
        }

        Abastecimento salvo = abastecimentoRepository.save(abastecimento);

        // Atualizar KM da viatura se for maior que o atual
        Viatura viatura = salvo.getViatura();
        if (viatura.getKmAtual() == null || salvo.getKmAtual() > viatura.getKmAtual()) {
            viatura.setKmAtual(salvo.getKmAtual());
            viaturaRepository.save(viatura);
        }

        return salvo;
    }

    public void excluir(Long id) {
        abastecimentoRepository.deleteById(id);
    }

    // Último abastecimento da viatura
    public Optional<Abastecimento> buscarUltimo(Long viaturaId) {
        return abastecimentoRepository.findFirstByViaturaIdOrderByDataHoraDesc(viaturaId);
    }

    // KM do abastecimento anterior (para cálculo de consumo)
    public Integer buscarKmAnterior(Long viaturaId, Long abastecimentoId) {
        List<Abastecimento> anteriores = abastecimentoRepository.findAnterior(viaturaId, abastecimentoId);
        if (anteriores.isEmpty()) return null;
        return anteriores.get(0).getKmAtual();
    }

    // Calcular consumo médio da viatura (km/l)
    public BigDecimal calcularConsumoMedio(Long viaturaId) {
        List<Abastecimento> abastecimentos = listarPorViatura(viaturaId);
        if (abastecimentos.size() < 2) return null;

        BigDecimal totalKm = BigDecimal.ZERO;
        BigDecimal totalLitros = BigDecimal.ZERO;
        int contagem = 0;

        for (int i = 0; i < abastecimentos.size() - 1; i++) {
            Abastecimento atual = abastecimentos.get(i);
            Abastecimento anterior = abastecimentos.get(i + 1);

            int kmRodados = atual.getKmAtual() - anterior.getKmAtual();
            if (kmRodados > 0 && atual.getLitros() != null) {
                totalKm = totalKm.add(new BigDecimal(kmRodados));
                totalLitros = totalLitros.add(atual.getLitros());
                contagem++;
            }
        }

        if (contagem == 0 || totalLitros.compareTo(BigDecimal.ZERO) == 0) return null;
        return totalKm.divide(totalLitros, 2, RoundingMode.HALF_UP);
    }

    // Total gasto por viatura no mês
    public Map<Long, BigDecimal> getGastoPorViaturaMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = abastecimentoRepository.sumValorByViaturaAfter(inicioMes);
        Map<Long, BigDecimal> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            BigDecimal valor = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            mapa.put(viaturaId, valor);
        }
        return mapa;
    }

    // Total de litros por viatura no mês
    public Map<Long, BigDecimal> getLitrosPorViaturaMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = abastecimentoRepository.sumLitrosByViaturaAfter(inicioMes);
        Map<Long, BigDecimal> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            BigDecimal litros = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            mapa.put(viaturaId, litros);
        }
        return mapa;
    }

    // Total gasto no mês
    public BigDecimal getTotalGastoMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return abastecimentoRepository.sumValorTotalAfter(inicioMes);
    }

    // Total de litros no mês
    public BigDecimal getTotalLitrosMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return abastecimentoRepository.sumLitrosAfter(inicioMes);
    }

    // Contagem por viatura
    public long contarPorViatura(Long viaturaId) {
        return abastecimentoRepository.countByViaturaId(viaturaId);
    }

    // Estatísticas gerais
    public Map<String, Object> getEstatisticasMes() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        stats.put("totalGasto", getTotalGastoMes());
        stats.put("totalLitros", getTotalLitrosMes());
        stats.put("gastoPorViatura", getGastoPorViaturaMes());
        stats.put("litrosPorViatura", getLitrosPorViaturaMes());

        return stats;
    }

    // === BUSCA POR DATA ===

    /**
     * Busca abastecimentos de um dia específico (00:00 às 23:59)
     */
    public List<Abastecimento> buscarPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(23, 59, 59);
        return abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(inicio, fim);
    }

    /**
     * Conta abastecimentos de um dia
     */
    public long contarPorData(LocalDate data) {
        return buscarPorData(data).size();
    }

    /**
     * Total gasto em um dia
     */
    public BigDecimal getTotalGastoPorData(LocalDate data) {
        return buscarPorData(data).stream()
            .filter(a -> a.getValorTotal() != null)
            .map(Abastecimento::getValorTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Total de litros em um dia
     */
    public BigDecimal getTotalLitrosPorData(LocalDate data) {
        return buscarPorData(data).stream()
            .filter(a -> a.getLitros() != null)
            .map(Abastecimento::getLitros)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Estatísticas de abastecimentos de um dia
     */
    public Map<String, Object> getEstatisticasDia(LocalDate data) {
        List<Abastecimento> abastecimentos = buscarPorData(data);
        Map<String, Object> stats = new HashMap<>();

        stats.put("total", abastecimentos.size());
        stats.put("abastecimentos", abastecimentos);

        BigDecimal totalGasto = abastecimentos.stream()
            .filter(a -> a.getValorTotal() != null)
            .map(Abastecimento::getValorTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalGasto", totalGasto);

        BigDecimal totalLitros = abastecimentos.stream()
            .filter(a -> a.getLitros() != null)
            .map(Abastecimento::getLitros)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalLitros", totalLitros);

        return stats;
    }
}
