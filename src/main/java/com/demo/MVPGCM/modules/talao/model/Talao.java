package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.corregedoria.model.TipoResultado;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "taloes", indexes = {
    @Index(name = "idx_talao_numero", columnList = "numero"),
    @Index(name = "idx_talao_status", columnList = "status"),
    @Index(name = "idx_talao_data_abertura", columnList = "data_hora_abertura"),
    @Index(name = "idx_talao_natureza", columnList = "natureza_id"),
    @Index(name = "idx_talao_viatura", columnList = "viatura_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Talao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime dataHoraAbertura;

    @NotNull(message = "Natureza e obrigatoria")
    @ManyToOne
    @JoinColumn(name = "natureza_id", nullable = false)
    private Natureza natureza;

    @NotBlank(message = "Local e obrigatorio")
    @Size(min = 3, max = 500, message = "Local deve ter entre 3 e 500 caracteres")
    @Column(nullable = false, length = 500)
    private String local;

    @NotNull(message = "KM Inicial e obrigatorio")
    @Min(value = 0, message = "KM Inicial deve ser positivo")
    @Max(value = 9999999, message = "KM Inicial invalido")
    @Column(nullable = false)
    private Integer kmInicial;

    @NotNull(message = "Viatura e obrigatoria")
    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @NotNull(message = "GCM Solicitante e obrigatorio")
    @ManyToOne
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcmSolicitante;

    @NotNull(message = "Operador e obrigatorio")
    @ManyToOne
    @JoinColumn(name = "operador_id", nullable = false)
    private Usuario operador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTalao status = StatusTalao.ABERTO;

    private LocalDateTime dataHoraFechamento;

    @Min(value = 0, message = "KM Final deve ser positivo")
    @Max(value = 9999999, message = "KM Final invalido")
    private Integer kmFinal;

    @Size(max = 2000, message = "Observacoes deve ter no maximo 2000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Enumerated(EnumType.STRING)
    private ClassificacaoTalao classificacao;

    @Enumerated(EnumType.STRING)
    private TipoResultado tipoResultado;

    @DecimalMin(value = "-90.0", message = "Latitude invalida")
    @DecimalMax(value = "90.0", message = "Latitude invalida")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude invalida")
    @DecimalMax(value = "180.0", message = "Longitude invalida")
    private Double longitude;

    @Size(max = 5000, message = "Narrativa deve ter no maximo 5000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String narrativa;

    @Size(max = 200, message = "Encaminhamento deve ter no maximo 200 caracteres")
    private String encaminhamento;
}
