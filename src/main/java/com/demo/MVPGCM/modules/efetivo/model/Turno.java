package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalTime;
import java.time.Duration;

@Entity
@Table(name = "turnos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nome;  // "Alfa", "Bravo", "Charlie"

    @Column(length = 100)
    private String descricao;  // "Turno diurno - Centro"

    @Column(nullable = false)
    private LocalTime horarioInicio;  // 06:00

    @Column(nullable = false)
    private LocalTime horarioFim;  // 18:00

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegimeTurno regime = RegimeTurno.REGIME_12X36;

    @Column(length = 50)
    private String setor;  // "Operacional", "ROMU", etc.

    @Column(nullable = false)
    private Integer minimoAgentes = 2;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(length = 7)
    private String cor = "#2E4574";  // Cor hex para visualizacao

    // Metodos utilitarios

    public String getHorarioFormatado() {
        return String.format("%s - %s",
            horarioInicio.toString(),
            horarioFim.toString());
    }

    public String getDuracaoFormatada() {
        long horas;
        if (horarioFim.isAfter(horarioInicio)) {
            // Turno diurno normal (ex: 06:00-18:00)
            horas = Duration.between(horarioInicio, horarioFim).toHours();
        } else {
            // Turno noturno que cruza meia-noite (ex: 18:00-06:00)
            // Calcular: tempo ate meia-noite + tempo apos meia-noite
            Duration atesMeiaNoite = Duration.between(horarioInicio, LocalTime.MAX).plusNanos(1);
            Duration aposMeiaNoite = Duration.between(LocalTime.MIDNIGHT, horarioFim);
            horas = atesMeiaNoite.plus(aposMeiaNoite).toHours();
        }
        return horas + "h";
    }

    public boolean isNoturno() {
        return horarioInicio.isAfter(horarioFim);
    }

    public String getNomeCompleto() {
        return nome + " (" + getHorarioFormatado() + ")";
    }
}
