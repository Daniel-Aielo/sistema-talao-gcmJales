package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "escolas", indexes = {
    @Index(name = "idx_escola_nome", columnList = "nome"),
    @Index(name = "idx_escola_tipo", columnList = "tipo"),
    @Index(name = "idx_escola_ativa", columnList = "ativa"),
    @Index(name = "idx_escola_bairro", columnList = "bairro")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Escola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === DADOS DA ESCOLA ===

    @NotBlank(message = "Nome da escola e obrigatorio")
    @Size(min = 3, max = 200, message = "Nome deve ter entre 3 e 200 caracteres")
    @Column(nullable = false, length = 200)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TipoEscola tipo = TipoEscola.MUNICIPAL;

    @Size(max = 100, message = "Diretor deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String diretor;

    @Pattern(regexp = "^$|^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$", message = "Telefone invalido")
    @Column(length = 20)
    private String telefone;

    @Email(message = "Email invalido")
    @Size(max = 100, message = "Email deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String email;

    // === ENDERECO ===

    @NotBlank(message = "Endereco e obrigatorio")
    @Size(max = 300, message = "Endereco deve ter no maximo 300 caracteres")
    @Column(nullable = false, length = 300)
    private String endereco;

    @Size(max = 100, message = "Bairro deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String bairro;

    @Size(max = 10, message = "CEP deve ter no maximo 10 caracteres")
    @Column(length = 10)
    private String cep;

    // === COORDENADAS GPS ===

    @Column(precision = 10)
    private Double latitude;

    @Column(precision = 10)
    private Double longitude;

    // === INFORMACOES ADICIONAIS ===

    @Column(name = "qtd_alunos")
    private Integer quantidadeAlunos;

    @Column(name = "horario_funcionamento", length = 100)
    private String horarioFuncionamento;

    @Column(name = "turno_funcionamento", length = 50)
    private String turnoFuncionamento; // Manha, Tarde, Noite, Integral

    @Column(name = "possui_vigilancia")
    private Boolean possuiVigilancia = false;

    @Column(name = "prioridade_ronda")
    private Integer prioridadeRonda = 1; // 1 = baixa, 2 = media, 3 = alta

    @Min(value = 50, message = "Raio de validacao deve ser no minimo 50 metros")
    @Max(value = 1000, message = "Raio de validacao deve ser no maximo 1000 metros")
    @Column(name = "raio_validacao_metros")
    private Integer raioValidacaoMetros = 250;

    @Column(length = 1000)
    private String observacoes;

    // === CONTROLE ===

    @Column(nullable = false)
    private Boolean ativa = true;

    // === RELACIONAMENTOS ===

    @OneToMany(mappedBy = "escola", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RondaEscolar> rondas = new ArrayList<>();

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 100, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    // === METODOS UTILITARIOS ===

    public boolean temCoordenadas() {
        return latitude != null && longitude != null;
    }

    public String getEnderecoCompleto() {
        StringBuilder sb = new StringBuilder(endereco);
        if (bairro != null && !bairro.isEmpty()) {
            sb.append(", ").append(bairro);
        }
        if (cep != null && !cep.isEmpty()) {
            sb.append(" - CEP: ").append(cep);
        }
        return sb.toString();
    }

    public String getPrioridadeDescricao() {
        if (prioridadeRonda == null) return "Baixa";
        return switch (prioridadeRonda) {
            case 3 -> "Alta";
            case 2 -> "Media";
            default -> "Baixa";
        };
    }

    public String getCoordenadas() {
        if (!temCoordenadas()) return null;
        return latitude + ", " + longitude;
    }

    public int getTotalRondas() {
        return rondas != null ? rondas.size() : 0;
    }

    public long getRondasRealizadas() {
        if (rondas == null) return 0;
        return rondas.stream()
                .filter(r -> r.getStatus() == StatusRonda.REALIZADA)
                .count();
    }

    public LocalDateTime getUltimaRonda() {
        if (rondas == null || rondas.isEmpty()) return null;
        return rondas.stream()
                .filter(r -> r.getDataHora() != null)
                .max(Comparator.comparing(RondaEscolar::getDataHora))
                .map(RondaEscolar::getDataHora)
                .orElse(null);
    }

    public String getUltimaRondaFormatada() {
        LocalDateTime ultima = getUltimaRonda();
        if (ultima == null) return null;
        return ultima.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
