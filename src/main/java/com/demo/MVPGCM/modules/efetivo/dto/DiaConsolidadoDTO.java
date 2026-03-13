package com.demo.MVPGCM.modules.efetivo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * DTO para representar um dia completo na escala consolidada.
 * Contem informacoes do horario diurno e noturno.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaConsolidadoDTO {

    private LocalDate data;

    private HorarioDTO diurno;   // Turno 06:00-18:00
    private HorarioDTO noturno;  // Turno 18:00-06:00

    private int parAtivo;  // 1 ou 2 (qual par de turnos trabalha)

    private boolean fimDeSemana;

    // === Metodos utilitarios ===

    public int getDia() {
        return data != null ? data.getDayOfMonth() : 0;
    }

    public String getDiaSemana() {
        if (data == null) return "";
        return data.getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("pt", "BR")).toUpperCase();
    }

    public String getDiaSemanaCompleto() {
        if (data == null) return "";
        return data.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public boolean isFimDeSemana() {
        if (data == null) return false;
        DayOfWeek dow = data.getDayOfWeek();
        return dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
    }

    public boolean temDeficit() {
        boolean deficitDiurno = diurno != null && diurno.isTemDeficit();
        boolean deficitNoturno = noturno != null && noturno.isTemDeficit();
        return deficitDiurno || deficitNoturno;
    }

    public int getTotalDeficit() {
        int deficit = 0;
        if (diurno != null) deficit += diurno.getDeficit();
        if (noturno != null) deficit += noturno.getDeficit();
        return deficit;
    }

    public int getTotalEscalados() {
        int total = 0;
        if (diurno != null) total += diurno.getTotalEscalados();
        if (noturno != null) total += noturno.getTotalEscalados();
        return total;
    }

    public String getClasseCss() {
        StringBuilder classes = new StringBuilder("dia-card");
        if (isFimDeSemana()) {
            classes.append(" dia-fds");
        }
        if (temDeficit()) {
            classes.append(" dia-deficit");
        }
        return classes.toString();
    }

    /**
     * Retorna a cor do badge do par.
     */
    public String getCorPar() {
        return parAtivo == 1 ? "par-1" : "par-2";
    }
}
