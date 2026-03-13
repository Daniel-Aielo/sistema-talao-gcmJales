package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "viaturas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Viatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Prefixo e obrigatorio")
    @Size(min = 1, max = 20, message = "Prefixo deve ter entre 1 e 20 caracteres")
    @Column(nullable = false, length = 20)
    private String prefixo;

    @NotBlank(message = "Placa e obrigatoria")
    @Pattern(regexp = "^[A-Za-z]{3}-?\\d{4}$|^[A-Za-z]{3}\\d[A-Za-z]\\d{2}$", message = "Placa invalida (formato: ABC-1234 ou ABC1D23)")
    @Column(nullable = false, length = 10)
    private String placa;

    @Size(max = 50, message = "Modelo deve ter no maximo 50 caracteres")
    private String modelo;

    @Size(max = 50, message = "Marca deve ter no maximo 50 caracteres")
    private String marca;

    @Size(max = 30, message = "Cor deve ter no maximo 30 caracteres")
    private String cor;

    @Min(value = 1900, message = "Ano de fabricacao invalido")
    @Max(value = 2100, message = "Ano de fabricacao invalido")
    private Integer anoFabricacao;

    @Min(value = 1900, message = "Ano do modelo invalido")
    @Max(value = 2100, message = "Ano do modelo invalido")
    private Integer anoModelo;

    @Size(max = 20, message = "Chassi deve ter no maximo 20 caracteres")
    private String chassi;

    @Size(max = 15, message = "Renavam deve ter no maximo 15 caracteres")
    private String renavam;

    @Min(value = 0, message = "KM atual deve ser positivo")
    @Max(value = 9999999, message = "KM atual invalido")
    private Integer kmAtual;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatusViatura status = StatusViatura.OPERACIONAL;

    private LocalDate dataAquisicao;

    private LocalDate vencimentoLicenciamento;

    private LocalDate vencimentoSeguro;

    // Manutenção preventiva
    private Integer kmProximaTrocaOleo;

    private Integer kmProximaRevisao;

    private LocalDate dataProximaRevisao;

    @Column(nullable = false)
    private Boolean ativo = true;

    // Getter customizado para status (fallback para registros antigos)
    public StatusViatura getStatus() {
        return status != null ? status : StatusViatura.OPERACIONAL;
    }

    // Métodos utilitários
    public boolean isLicenciamentoVencido() {
        return vencimentoLicenciamento != null && vencimentoLicenciamento.isBefore(LocalDate.now());
    }

    public boolean isLicenciamentoProximoVencer() {
        if (vencimentoLicenciamento == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return vencimentoLicenciamento.isBefore(limite) && !isLicenciamentoVencido();
    }

    public boolean isSeguroVencido() {
        return vencimentoSeguro != null && vencimentoSeguro.isBefore(LocalDate.now());
    }

    public boolean isSeguroProximoVencer() {
        if (vencimentoSeguro == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return vencimentoSeguro.isBefore(limite) && !isSeguroVencido();
    }

    public boolean isPrecisaTrocaOleo() {
        if (kmAtual == null || kmProximaTrocaOleo == null) return false;
        return kmAtual >= kmProximaTrocaOleo;
    }

    public boolean isPrecisaRevisao() {
        if (kmAtual == null || kmProximaRevisao == null) return false;
        return kmAtual >= kmProximaRevisao;
    }

    public boolean isRevisaoProximaVencer() {
        if (dataProximaRevisao == null) return false;
        LocalDate limite = LocalDate.now().plusDays(15);
        return dataProximaRevisao.isBefore(limite);
    }

    public int getKmParaTrocaOleo() {
        if (kmAtual == null || kmProximaTrocaOleo == null) return 0;
        return kmProximaTrocaOleo - kmAtual;
    }

    public int getKmParaRevisao() {
        if (kmAtual == null || kmProximaRevisao == null) return 0;
        return kmProximaRevisao - kmAtual;
    }

    public String getPrefixoPlaca() {
        return prefixo + " - " + placa;
    }

    public boolean temAlerta() {
        return isLicenciamentoVencido() || isLicenciamentoProximoVencer() ||
               isSeguroVencido() || isSeguroProximoVencer() ||
               isPrecisaTrocaOleo() || isPrecisaRevisao() || isRevisaoProximaVencer();
    }

    public int getContadorAlertas() {
        int count = 0;
        if (isLicenciamentoVencido() || isLicenciamentoProximoVencer()) count++;
        if (isSeguroVencido() || isSeguroProximoVencer()) count++;
        if (isPrecisaTrocaOleo()) count++;
        if (isPrecisaRevisao() || isRevisaoProximaVencer()) count++;
        return count;
    }

    @PrePersist
    @PreUpdate
    private void preSave() {
        // Normalizar placa para maiusculas
        if (placa != null) {
            this.placa = placa.toUpperCase().trim();
        }
        // Normalizar prefixo
        if (prefixo != null) {
            this.prefixo = prefixo.trim();
        }
    }
}
