package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.StatusTalao;
import com.demo.MVPGCM.repository.TalaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
public class TalaoService {

    @Autowired
    private TalaoRepository talaoRepository;

    public List<Talao> listarTodos() {
        return talaoRepository.findAllByOrderByDataHoraAberturaDesc();
    }

    public List<Talao> listarAbertos() {
        return talaoRepository.findByStatusOrderByDataHoraAberturaDesc(StatusTalao.ABERTO);
    }

    public List<Talao> listarFechados() {
        return talaoRepository.findByStatusOrderByDataHoraAberturaDesc(StatusTalao.FECHADO);
    }

    public Optional<Talao> buscarPorId(Long id) {
        return talaoRepository.findById(id);
    }

    public Talao abrir(Talao talao) {
        talao.setNumero(gerarNumero());
        talao.setDataHoraAbertura(LocalDateTime.now());
        talao.setStatus(StatusTalao.ABERTO);
        return talaoRepository.save(talao);
    }

    public Talao fechar(Long id, Integer kmFinal, String observacoes) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Talão não encontrado"));

        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(kmFinal);
        talao.setObservacoes(observacoes);

        return talaoRepository.save(talao);
    }

    private String gerarNumero() {
        int ano = Year.now().getValue();
        Long maxId = talaoRepository.findMaxId();
        long sequencial = (maxId != null ? maxId : 0) + 1;
        return String.format("%d-%04d", ano, sequencial);
    }

    public List<Talao> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return talaoRepository.findByDataHoraAberturaBetween(inicio, fim);
    }

    // === ESTATISTICAS ===

    public long contarTotalAbertos() {
        return talaoRepository.countByStatus(StatusTalao.ABERTO);
    }

    public long contarHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioHoje);
    }

    public long contarFechadosHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioHoje);
    }

    public long contarSemana() {
        LocalDateTime inicioSemana = LocalDate.now().minusDays(7).atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioSemana);
    }

    public long contarFechadosSemana() {
        LocalDateTime inicioSemana = LocalDate.now().minusDays(7).atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioSemana);
    }

    public long contarMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioMes);
    }

    public long contarFechadosMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioMes);
    }

    public long contarTotal() {
        return talaoRepository.count();
    }

    public Map<String, Long> topNaturezasMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByNaturezaAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> topViaturasMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByViaturaAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> topGcmsMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByGcmAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public List<Talao> ultimosFechados() {
        return talaoRepository.findTop10ByStatusOrderByDataHoraFechamentoDesc(StatusTalao.FECHADO);
    }
}
