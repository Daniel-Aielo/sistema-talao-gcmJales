package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "gcms", indexes = {
    @Index(name = "idx_gcm_matricula", columnList = "matricula"),
    @Index(name = "idx_gcm_situacao", columnList = "situacao"),
    @Index(name = "idx_gcm_ativo", columnList = "ativo"),
    @Index(name = "idx_gcm_posto", columnList = "posto"),
    @Index(name = "idx_gcm_nome", columnList = "nome")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Gcm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === DADOS FUNCIONAIS (OBRIGATORIOS) ===

    @NotBlank(message = "Matricula e obrigatoria")
    @Size(min = 2, max = 20, message = "Matricula deve ter entre 2 e 20 caracteres")
    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @NotBlank(message = "Nome e obrigatorio")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PostoGcm posto = PostoGcm.GCM;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SituacaoGcm situacao = SituacaoGcm.ATIVO;

    @PastOrPresent(message = "Data de admissao deve ser no passado ou presente")
    private LocalDate dataAdmissao;

    @Size(max = 50, message = "Lotacao deve ter no maximo 50 caracteres")
    private String lotacao;

    // === DADOS PESSOAIS ===

    @Pattern(regexp = "^$|^\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}$", message = "CPF invalido")
    @Column(length = 14)
    private String cpf;

    @Size(max = 20, message = "RG deve ter no maximo 20 caracteres")
    @Column(length = 20)
    private String rg;

    @Size(max = 20, message = "Orgao expedidor deve ter no maximo 20 caracteres")
    @Column(length = 20)
    private String orgaoExpedidor;

    @Past(message = "Data de nascimento deve ser no passado")
    private LocalDate dataNascimento;

    @Pattern(regexp = "^$|^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$", message = "Telefone invalido")
    @Column(length = 20)
    private String telefone;

    @Email(message = "Email invalido")
    @Size(max = 100, message = "Email deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String email;

    @Column(length = 500)
    private String endereco;

    @Column(length = 10)
    private String tipoSanguineo;

    // === CONTROLE DE ARMAMENTO ===

    @Column(nullable = false)
    private Boolean possuiPorteArma = false;

    private LocalDate validadePorte;

    private String armaModelo;

    private String armaCalibre;

    private String armaNumeroSerie;

    // === CONTROLE DE CNH ===

    @Column(length = 5)
    private String cnhCategoria;  // A, B, AB, C, D, E

    private LocalDate cnhValidade;

    // === AVALIACOES E CAPACITACOES ===

    private LocalDate ultimaAvaliacaoPsicologica;

    private LocalDate proximaAvaliacaoPsicologica;

    private LocalDate ultimoTreinamentoTiro;

    private LocalDate proximoTreinamentoTiro;

    @Column(nullable = false)
    private Boolean aptoServicoArmado = false;

    // === CONTATO DE EMERGENCIA ===

    @Column(length = 100)
    private String contatoEmergenciaNome;

    @Column(length = 20)
    private String contatoEmergenciaTelefone;

    @Column(length = 50)
    private String contatoEmergenciaParentesco;

    // === OBSERVACOES ===

    @Column(length = 1000)
    private String observacoes;

    // === FOTO ===

    @Column(name = "foto_dados", columnDefinition = "bytea")
    private byte[] foto;

    @Column(length = 50)
    private String fotoTipo;

    // === CONTROLE DO SISTEMA ===

    @Column(nullable = false)
    private Boolean ativo = true;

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

    // === VINCULO COM USUARIO ===

    @OneToOne(mappedBy = "gcm", fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Usuario usuario;

    // Verifica se o GCM possui usuario vinculado
    public boolean temUsuarioVinculado() {
        return usuario != null;
    }

    // Retorna o login do usuario vinculado
    public String getLoginUsuario() {
        return usuario != null ? usuario.getLogin() : null;
    }

    // === METODOS UTILITARIOS ===

    public boolean temFoto() {
        return foto != null && foto.length > 0;
    }

    public Integer getIdade() {
        if (dataNascimento == null) return null;
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public Integer getTempoServico() {
        if (dataAdmissao == null) return null;
        return Period.between(dataAdmissao, LocalDate.now()).getYears();
    }

    public String getTempoServicoFormatado() {
        if (dataAdmissao == null) return "-";
        Period periodo = Period.between(dataAdmissao, LocalDate.now());
        if (periodo.getYears() > 0) {
            return periodo.getYears() + " ano(s) e " + periodo.getMonths() + " mes(es)";
        }
        return periodo.getMonths() + " mes(es)";
    }

    // Alertas de vencimento
    public boolean isPorteVencido() {
        return possuiPorteArma && validadePorte != null && validadePorte.isBefore(LocalDate.now());
    }

    public boolean isPorteProximoVencer() {
        if (!possuiPorteArma || validadePorte == null) return false;
        LocalDate limite = LocalDate.now().plusDays(60);
        return validadePorte.isBefore(limite) && !isPorteVencido();
    }

    public boolean isCnhVencida() {
        return cnhValidade != null && cnhValidade.isBefore(LocalDate.now());
    }

    public boolean isCnhProximaVencer() {
        if (cnhValidade == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return cnhValidade.isBefore(limite) && !isCnhVencida();
    }

    public boolean isAvaliacaoPsicologicaVencida() {
        return proximaAvaliacaoPsicologica != null && proximaAvaliacaoPsicologica.isBefore(LocalDate.now());
    }

    public boolean isAvaliacaoPsicologicaProximaVencer() {
        if (proximaAvaliacaoPsicologica == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return proximaAvaliacaoPsicologica.isBefore(limite) && !isAvaliacaoPsicologicaVencida();
    }

    public boolean isTreinamentoTiroVencido() {
        return proximoTreinamentoTiro != null && proximoTreinamentoTiro.isBefore(LocalDate.now());
    }

    public boolean isTreinamentoTiroProximoVencer() {
        if (proximoTreinamentoTiro == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return proximoTreinamentoTiro.isBefore(limite) && !isTreinamentoTiroVencido();
    }

    public boolean temAlerta() {
        return isPorteVencido() || isPorteProximoVencer() ||
               isCnhVencida() || isCnhProximaVencer() ||
               isAvaliacaoPsicologicaVencida() || isAvaliacaoPsicologicaProximaVencer() ||
               isTreinamentoTiroVencido() || isTreinamentoTiroProximoVencer();
    }

    public int contarAlertas() {
        int count = 0;
        if (isPorteVencido() || isPorteProximoVencer()) count++;
        if (isCnhVencida() || isCnhProximaVencer()) count++;
        if (isAvaliacaoPsicologicaVencida() || isAvaliacaoPsicologicaProximaVencer()) count++;
        if (isTreinamentoTiroVencido() || isTreinamentoTiroProximoVencer()) count++;
        return count;
    }

    public boolean isDisponivel() {
        return ativo && situacao == SituacaoGcm.ATIVO;
    }

    public String getNomeCompleto() {
        if (posto != null) {
            return posto.getDescricao() + " " + nome;
        }
        return nome;
    }

    public String getMatriculaNome() {
        return matricula + " - " + nome;
    }

    // Verifica se pode ser motorista (tem CNH valida)
    public boolean isPodeSerMotorista() {
        return cnhCategoria != null && !cnhCategoria.isEmpty() && !isCnhVencida();
    }

    // Verifica se e graduado (Inspetor ou acima)
    public boolean isGraduado() {
        return posto != null && posto.isGraduado();
    }

    // Retorna abreviacao do posto
    public String getPostoAbreviado() {
        return posto != null ? posto.getAbreviacao() : "GCM";
    }

    // === DADOS MASCARADOS (para exibicao segura) ===

    /**
     * Retorna CPF mascarado no formato ***.***.XXX-XX
     * Exibe apenas os ultimos 6 digitos
     */
    public String getCpfMascarado() {
        if (cpf == null || cpf.isEmpty()) return "-";
        String numeros = cpf.replaceAll("[^0-9]", "");
        if (numeros.length() < 11) return "***.***.***-**";
        return "***." + numeros.substring(3, 6) + "." + numeros.substring(6, 9) + "-" + numeros.substring(9);
    }

    /**
     * Retorna RG mascarado exibindo apenas os ultimos 4 digitos
     */
    public String getRgMascarado() {
        if (rg == null || rg.isEmpty()) return "-";
        String numeros = rg.replaceAll("[^0-9Xx]", "");
        if (numeros.length() <= 4) return "****";
        return "****" + numeros.substring(numeros.length() - 4);
    }
}
