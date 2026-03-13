package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "abastecimentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Abastecimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal litros;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(precision = 10, scale = 3)
    private BigDecimal precoLitro;

    @Column(nullable = false)
    private Integer kmAtual;

    private String posto;

    // Foto do comprovante armazenada no banco (bytea no PostgreSQL)
    @Column(name = "foto_dados", columnDefinition = "bytea")
    private byte[] fotoComprovante;

    @Column(length = 100)
    private String fotoNome;

    @Column(length = 50)
    private String fotoTipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCombustivel tipoCombustivel = TipoCombustivel.GASOLINA;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario responsavel;

    @Column(length = 500)
    private String observacao;

    // Construtor simplificado
    public Abastecimento(Viatura viatura, LocalDateTime dataHora, BigDecimal litros,
                         BigDecimal valorTotal, Integer kmAtual, Usuario responsavel) {
        this.viatura = viatura;
        this.dataHora = dataHora;
        this.litros = litros;
        this.valorTotal = valorTotal;
        this.kmAtual = kmAtual;
        this.responsavel = responsavel;
        if (litros != null && litros.compareTo(BigDecimal.ZERO) > 0 && valorTotal != null) {
            this.precoLitro = valorTotal.divide(litros, 3, java.math.RoundingMode.HALF_UP);
        }
    }

    // Calcula consumo em relação ao abastecimento anterior
    public BigDecimal calcularConsumo(Integer kmAnterior) {
        if (kmAnterior == null || kmAtual == null || litros == null || litros.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        int kmRodados = kmAtual - kmAnterior;
        if (kmRodados <= 0) return null;
        return new BigDecimal(kmRodados).divide(litros, 2, java.math.RoundingMode.HALF_UP);
    }

    public String getLitrosFormatado() {
        if (litros == null) return "-";
        return String.format("%.2f L", litros);
    }

    public String getValorFormatado() {
        if (valorTotal == null) return "-";
        return String.format("R$ %.2f", valorTotal);
    }

    public String getPrecoLitroFormatado() {
        if (precoLitro == null) return "-";
        return String.format("R$ %.3f", precoLitro);
    }

    public boolean temFoto() {
        return fotoComprovante != null && fotoComprovante.length > 0;
    }
}
