package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "manutencoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Manutencao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private String tipo; // Preventiva, Corretiva, Revisão, Troca de Óleo, etc.

    private String categoria; // PREVENTIVA, CORRETIVA

    @Column(length = 2000)
    private String descricao;

    @Column(precision = 10, scale = 2)
    private BigDecimal custo;

    private Integer kmAtual;

    private String oficina;

    @Column(nullable = false)
    private Boolean concluida = false;

    // Agendamento / Próxima manutenção
    private LocalDate dataPrevisao;
    private Integer kmPrevisao;

    // Documentação
    private String numeroNF;
    private String numeroOS;

    // Detalhes do serviço
    @Column(length = 2000)
    private String pecasTrocadas;

    private Integer garantiaMeses;
    private LocalDate garantiaAte;

    // Responsáveis
    private String solicitante;
    private String aprovadoPor;

    // Foto/comprovante
    @Column(columnDefinition = "BYTEA")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.BINARY)
    private byte[] fotoComprovante;

    private String fotoContentType;

    // Observações adicionais
    @Column(length = 1000)
    private String observacoes;

    // Prioridade
    private String prioridade; // BAIXA, MEDIA, ALTA, URGENTE

    // Auditoria
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
        if (categoria == null) {
            categoria = "CORRETIVA";
        }
        if (prioridade == null) {
            prioridade = "MEDIA";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    // Helpers
    public boolean isAgendada() {
        return !concluida && (dataPrevisao != null || kmPrevisao != null);
    }

    public boolean isAtrasada() {
        if (concluida) return false;
        if (dataPrevisao != null && dataPrevisao.isBefore(LocalDate.now())) return true;
        return false;
    }

    public boolean isProximaVencer() {
        if (concluida || dataPrevisao == null) return false;
        LocalDate limite = LocalDate.now().plusDays(7);
        return dataPrevisao.isAfter(LocalDate.now()) && dataPrevisao.isBefore(limite);
    }

    public String getStatusAgendamento() {
        if (concluida) return "CONCLUIDA";
        if (isAtrasada()) return "ATRASADA";
        if (isProximaVencer()) return "PROXIMA";
        if (isAgendada()) return "AGENDADA";
        return "PENDENTE";
    }
}
