package com.demo.MVPGCM.modules.efetivo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Configuracao do ciclo de escalas 12x36.
 * Define os pares de turnos para alternancia automatica.
 *
 * Logica simples:
 * - Par 1 trabalha nos dias IMPARES (1, 3, 5, 7...)
 * - Par 2 trabalha nos dias PARES (2, 4, 6, 8...)
 * - Opcao de inverter para meses que precisam de continuidade
 *
 * Singleton - apenas 1 registro no banco.
 */
@Entity
@Table(name = "configuracao_escala")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracaoEscala {

    @Id
    private Long id = 1L;  // Singleton

    // === PAR 1: Normalmente dias impares (1, 3, 5...) ===

    @ManyToOne
    @JoinColumn(name = "turno_diurno_par1_id")
    private Turno turnoDiurnoPar1;   // Ex: Alfa (06:00-18:00)

    @ManyToOne
    @JoinColumn(name = "turno_noturno_par1_id")
    private Turno turnoNoturnoPar1;  // Ex: Bravo (18:00-06:00)

    // === PAR 2: Normalmente dias pares (2, 4, 6...) ===

    @ManyToOne
    @JoinColumn(name = "turno_diurno_par2_id")
    private Turno turnoDiurnoPar2;   // Ex: Charlie (06:00-18:00)

    @ManyToOne
    @JoinColumn(name = "turno_noturno_par2_id")
    private Turno turnoNoturnoPar2;  // Ex: Delta (18:00-06:00)

    // === CONFIGURACOES ADICIONAIS ===

    @Column(name = "minimo_agentes_diurno")
    private Integer minimoAgentesDiurno = 6;

    @Column(name = "minimo_agentes_noturno")
    private Integer minimoAgentesNoturno = 6;

    // === METODOS UTILITARIOS ===

    /**
     * Retorna qual par de turnos trabalha em uma data especifica.
     * @param data A data para verificar
     * @param inverterPares Se true, inverte a logica (Par 1 em dias pares)
     * @return 1 para Par1, 2 para Par2
     */
    public int getParAtivo(LocalDate data, boolean inverterPares) {
        boolean diaImpar = data.getDayOfMonth() % 2 == 1;

        if (inverterPares) {
            // Invertido: Par 1 em dias pares, Par 2 em dias impares
            return diaImpar ? 2 : 1;
        } else {
            // Normal: Par 1 em dias impares, Par 2 em dias pares
            return diaImpar ? 1 : 2;
        }
    }

    /**
     * Retorna qual par trabalha (versao sem inversao - usa padrao).
     */
    public int getParAtivo(LocalDate data) {
        return getParAtivo(data, false);
    }

    /**
     * Retorna o turno diurno ativo para uma data.
     */
    public Turno getTurnoDiurnoAtivo(LocalDate data, boolean inverterPares) {
        return getParAtivo(data, inverterPares) == 1 ? turnoDiurnoPar1 : turnoDiurnoPar2;
    }

    public Turno getTurnoDiurnoAtivo(LocalDate data) {
        return getTurnoDiurnoAtivo(data, false);
    }

    /**
     * Retorna o turno noturno ativo para uma data.
     */
    public Turno getTurnoNoturnoAtivo(LocalDate data, boolean inverterPares) {
        return getParAtivo(data, inverterPares) == 1 ? turnoNoturnoPar1 : turnoNoturnoPar2;
    }

    public Turno getTurnoNoturnoAtivo(LocalDate data) {
        return getTurnoNoturnoAtivo(data, false);
    }

    /**
     * Verifica se a configuracao esta completa (4 turnos definidos).
     */
    public boolean isConfigurada() {
        return turnoDiurnoPar1 != null &&
               turnoNoturnoPar1 != null &&
               turnoDiurnoPar2 != null &&
               turnoNoturnoPar2 != null;
    }

    /**
     * Calcula se o proximo mes precisa inverter os pares.
     * Isso acontece quando o mes atual termina em dia impar (31, 29, etc).
     * Ex: Janeiro termina em 31 (Par 1), Fevereiro comeca em 1 (Par 1 tambem) - precisa inverter!
     */
    public static boolean calcularInversaoParaProximoMes(int mes, int ano) {
        java.time.YearMonth ym = java.time.YearMonth.of(ano, mes);
        int ultimoDia = ym.lengthOfMonth();
        // Se ultimo dia e impar, precisa inverter no proximo mes
        return ultimoDia % 2 == 1;
    }

    /**
     * Retorna descricao do Par 1.
     */
    public String getDescricaoPar1() {
        if (turnoDiurnoPar1 == null && turnoNoturnoPar1 == null) {
            return "Nao configurado";
        }
        String diurno = turnoDiurnoPar1 != null ? turnoDiurnoPar1.getNome() : "?";
        String noturno = turnoNoturnoPar1 != null ? turnoNoturnoPar1.getNome() : "?";
        return diurno + " + " + noturno;
    }

    /**
     * Retorna descricao do Par 2.
     */
    public String getDescricaoPar2() {
        if (turnoDiurnoPar2 == null && turnoNoturnoPar2 == null) {
            return "Nao configurado";
        }
        String diurno = turnoDiurnoPar2 != null ? turnoDiurnoPar2.getNome() : "?";
        String noturno = turnoNoturnoPar2 != null ? turnoNoturnoPar2.getNome() : "?";
        return diurno + " + " + noturno;
    }
}
