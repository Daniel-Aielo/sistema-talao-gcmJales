package com.demo.MVPGCM.modules.efetivo.dto;

import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

/**
 * DTO principal para a visao consolidada de escalas.
 * Agrega dados de todos os turnos em um unico mes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EscalaConsolidadaDTO {

    private Integer mes;
    private Integer ano;

    // Turnos configurados (4 turnos: 2 diurnos + 2 noturnos)
    @Builder.Default
    private List<Turno> turnos = new ArrayList<>();

    // Escalas individuais por turno
    @Builder.Default
    private Map<Long, Escala> escalasPorTurno = new HashMap<>();

    // Dias do mes com dados consolidados
    @Builder.Default
    private List<DiaConsolidadoDTO> dias = new ArrayList<>();

    // Configuracao do ciclo
    private boolean configuracaoCompleta;
    private String mensagemConfiguracao;

    // === Estatisticas ===

    private int totalServicos;
    private int totalAusencias;
    private int diasComDeficit;
    private int gcmsEscalados;
    private double coberturaMedia;

    // === Metodos utilitarios ===

    public String getMesNome() {
        if (mes == null || ano == null) return "";
        return YearMonth.of(ano, mes)
            .getMonth()
            .getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public String getMesAnoFormatado() {
        return String.format("%s/%d", getMesNome(), ano);
    }

    public String getMesAnoCurto() {
        return String.format("%02d/%d", mes, ano);
    }

    public int getTotalDias() {
        return dias != null ? dias.size() : 0;
    }

    public LocalDate getPrimeiroDia() {
        return LocalDate.of(ano, mes, 1);
    }

    public LocalDate getUltimoDia() {
        return YearMonth.of(ano, mes).atEndOfMonth();
    }

    /**
     * Retorna o dia da semana do primeiro dia (para offset no calendario).
     * 0 = Domingo, 1 = Segunda, ..., 6 = Sabado
     */
    public int getOffsetInicial() {
        LocalDate primeiro = getPrimeiroDia();
        // DayOfWeek: MONDAY=1, SUNDAY=7
        // Queremos: SUNDAY=0, MONDAY=1, ..., SATURDAY=6
        int dow = primeiro.getDayOfWeek().getValue();
        return dow == 7 ? 0 : dow;
    }

    /**
     * Retorna os dias agrupados em semanas para exibicao no grid.
     */
    public List<List<DiaConsolidadoDTO>> getSemanas() {
        if (dias == null || dias.isEmpty()) return List.of();

        List<List<DiaConsolidadoDTO>> semanas = new ArrayList<>();
        List<DiaConsolidadoDTO> semanaAtual = new ArrayList<>();

        // Adiciona espacos vazios no inicio
        int offset = getOffsetInicial();
        for (int i = 0; i < offset; i++) {
            semanaAtual.add(null);  // Dia vazio
        }

        // Adiciona os dias
        for (DiaConsolidadoDTO dia : dias) {
            semanaAtual.add(dia);
            if (semanaAtual.size() == 7) {
                semanas.add(semanaAtual);
                semanaAtual = new ArrayList<>();
            }
        }

        // Completa a ultima semana com vazios
        while (semanaAtual.size() < 7 && semanaAtual.size() > 0) {
            semanaAtual.add(null);
        }
        if (!semanaAtual.isEmpty()) {
            semanas.add(semanaAtual);
        }

        return semanas;
    }

    /**
     * Verifica se pode navegar para o mes anterior.
     */
    public boolean podeIrMesAnterior() {
        return true;  // Sempre permite
    }

    /**
     * Verifica se pode navegar para o proximo mes.
     */
    public boolean podeIrProximoMes() {
        YearMonth atual = YearMonth.of(ano, mes);
        YearMonth limite = YearMonth.now().plusMonths(12);  // Ate 12 meses no futuro
        return atual.isBefore(limite);
    }

    /**
     * Retorna mes/ano anterior.
     */
    public int[] getMesAnterior() {
        YearMonth anterior = YearMonth.of(ano, mes).minusMonths(1);
        return new int[]{anterior.getMonthValue(), anterior.getYear()};
    }

    /**
     * Retorna mes/ano seguinte.
     */
    public int[] getProximoMes() {
        YearMonth proximo = YearMonth.of(ano, mes).plusMonths(1);
        return new int[]{proximo.getMonthValue(), proximo.getYear()};
    }

    /**
     * Retorna classe CSS baseada na cobertura.
     */
    public String getClasseCobertura() {
        if (coberturaMedia >= 100) return "cobertura-excelente";
        if (coberturaMedia >= 80) return "cobertura-boa";
        if (coberturaMedia >= 60) return "cobertura-media";
        return "cobertura-baixa";
    }

    /**
     * Retorna mapa de dias indexado por data (para uso em JavaScript).
     * Chave: data no formato ISO (yyyy-MM-dd)
     * Valor: DiaConsolidadoDTO
     */
    public Map<String, DiaConsolidadoDTO> getDiasMap() {
        if (dias == null) return Map.of();
        Map<String, DiaConsolidadoDTO> mapa = new LinkedHashMap<>();
        for (DiaConsolidadoDTO dia : dias) {
            if (dia != null && dia.getData() != null) {
                mapa.put(dia.getData().toString(), dia);
            }
        }
        return mapa;
    }
}
