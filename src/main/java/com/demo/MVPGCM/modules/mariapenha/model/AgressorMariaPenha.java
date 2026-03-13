package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "agressores_maria_penha")
@EntityListeners(AuditingEntityListener.class)
public class AgressorMariaPenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vitima_id", nullable = false)
    private VitimaMariaPenha vitima;

    @Column(nullable = false)
    private String nome;

    @Column(length = 14)
    private String cpf;

    @Column(length = 20)
    private String rg;

    private LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VinculoAgressor vinculo;

    @Column(length = 500)
    private String caracteristicas;

    @Column(length = 500)
    private String endereco;

    private String bairro;

    private String cidade;

    @Column(length = 2)
    private String uf;

    @Column(length = 20)
    private String telefone;

    @Column(length = 100)
    private String profissao;

    @Column(length = 200)
    private String localTrabalho;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto;

    private Boolean portaArma = false;

    private Boolean historicoDrogas = false;

    private Boolean historicoAlcool = false;

    private Boolean historicoViolencia = false;

    private Boolean preso = false;

    @Column(length = 500)
    private String observacoes;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

    // Constructors
    public AgressorMariaPenha() {
    }

    public AgressorMariaPenha(VitimaMariaPenha vitima, String nome, VinculoAgressor vinculo) {
        this.vitima = vitima;
        this.nome = nome;
        this.vinculo = vinculo;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public VitimaMariaPenha getVitima() {
        return vitima;
    }

    public void setVitima(VitimaMariaPenha vitima) {
        this.vitima = vitima;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public VinculoAgressor getVinculo() {
        return vinculo;
    }

    public void setVinculo(VinculoAgressor vinculo) {
        this.vinculo = vinculo;
    }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getProfissao() {
        return profissao;
    }

    public void setProfissao(String profissao) {
        this.profissao = profissao;
    }

    public String getLocalTrabalho() {
        return localTrabalho;
    }

    public void setLocalTrabalho(String localTrabalho) {
        this.localTrabalho = localTrabalho;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public Boolean getPortaArma() {
        return portaArma;
    }

    public void setPortaArma(Boolean portaArma) {
        this.portaArma = portaArma;
    }

    public Boolean getHistoricoDrogas() {
        return historicoDrogas;
    }

    public void setHistoricoDrogas(Boolean historicoDrogas) {
        this.historicoDrogas = historicoDrogas;
    }

    public Boolean getHistoricoAlcool() {
        return historicoAlcool;
    }

    public void setHistoricoAlcool(Boolean historicoAlcool) {
        this.historicoAlcool = historicoAlcool;
    }

    public Boolean getHistoricoViolencia() {
        return historicoViolencia;
    }

    public void setHistoricoViolencia(Boolean historicoViolencia) {
        this.historicoViolencia = historicoViolencia;
    }

    public Boolean getPreso() {
        return preso;
    }

    public void setPreso(Boolean preso) {
        this.preso = preso;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    // Helper methods
    public boolean temFoto() {
        return foto != null && foto.length > 0;
    }

    public Integer getIdade() {
        if (dataNascimento == null) return null;
        return java.time.Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public boolean isPerigoso() {
        return Boolean.TRUE.equals(portaArma) ||
               Boolean.TRUE.equals(historicoDrogas) ||
               Boolean.TRUE.equals(historicoAlcool) ||
               Boolean.TRUE.equals(historicoViolencia);
    }

    public String getEnderecoCompleto() {
        StringBuilder sb = new StringBuilder();
        if (endereco != null) sb.append(endereco);
        if (bairro != null) sb.append(", ").append(bairro);
        if (cidade != null) sb.append(" - ").append(cidade);
        if (uf != null) sb.append("/").append(uf);
        return sb.toString();
    }
}
