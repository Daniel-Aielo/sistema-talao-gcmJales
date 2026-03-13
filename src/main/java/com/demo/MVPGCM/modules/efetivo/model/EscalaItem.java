package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Locale;

@Entity
@Table(name = "escala_itens", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"escala_id", "gcm_id", "data"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EscalaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "escala_id", nullable = false)
    private Escala escala;

    @ManyToOne
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEscalaItem tipo = TipoEscalaItem.SERVICO;

    @Column(length = 255)
    private String observacao;

    private LocalDateTime criadoEm;

    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
    }

    // Metodos utilitarios

    public boolean isServico() {
        return tipo == TipoEscalaItem.SERVICO;
    }

    public boolean isFolga() {
        return tipo == TipoEscalaItem.FOLGA;
    }

    public boolean isAusencia() {
        return tipo.isAusencia();
    }

    public String getDiaSemana() {
        return data.getDayOfWeek()
            .getDisplayName(TextStyle.SHORT, new Locale("pt", "BR"));
    }

    public String getDiaSemanaCompleto() {
        return data.getDayOfWeek()
            .getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public String getDataFormatada() {
        return String.format("%02d/%02d", data.getDayOfMonth(), data.getMonthValue());
    }

    public int getDiaMes() {
        return data.getDayOfMonth();
    }

    public boolean isFimDeSemana() {
        int dia = data.getDayOfWeek().getValue();
        return dia == 6 || dia == 7; // Sabado ou Domingo
    }
}
