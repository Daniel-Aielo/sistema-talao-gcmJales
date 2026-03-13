package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vitimas_maria_penha")
@EntityListeners(AuditingEntityListener.class)
public class VitimaMariaPenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(length = 14)
    private String cpf;

    @Column(length = 20)
    private String rg;

    private LocalDate dataNascimento;

    @Column(length = 20)
    private String telefone;

    @Column(length = 20)
    private String telefoneSos;

    private String email;

    @Column(length = 500)
    private String endereco;

    private String bairro;

    @Column(length = 10)
    private String cep;

    private String cidade;

    @Column(length = 2)
    private String uf;

    private Double latitude;

    private Double longitude;

    @Column(length = 500)
    private String pontoReferencia;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto;

    @Column(length = 100)
    private String profissao;

    @Column(length = 100)
    private String localTrabalho;

    @Column(length = 20)
    private String telefoneTrabalho;

    private Integer quantidadeFilhos;

    private Boolean filhosMenores;

    @Column(length = 500)
    private String contatoEmergencia;

    @Column(length = 20)
    private String telefoneEmergencia;

    @Column(length = 1000)
    private String observacoes;

    private Integer prioridadeVisita;

    private Integer diasEntreVisitas;

    @Column(nullable = false)
    private Boolean ativa = true;

    private Boolean requerVisitaUrgente = false;

    @Column(length = 500)
    private String motivoUrgencia;

    @OneToMany(mappedBy = "vitima", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataExpedicao DESC")
    private List<MedidaProtetiva> medidasProtetivas = new ArrayList<>();

    @OneToMany(mappedBy = "vitima", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nome ASC")
    private List<AgressorMariaPenha> agressores = new ArrayList<>();

    @OneToMany(mappedBy = "vitima", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora DESC")
    private List<VisitaMariaPenha> visitas = new ArrayList<>();

    @OneToMany(mappedBy = "vitima", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora DESC")
    private List<OcorrenciaMariaPenha> ocorrencias = new ArrayList<>();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

    @ManyToOne
    @JoinColumn(name = "cadastrado_por_id")
    private Usuario cadastradoPor;

    // Constructors
    public VitimaMariaPenha() {
    }

    public VitimaMariaPenha(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
        this.ativa = true;
        this.prioridadeVisita = 2;
        this.diasEntreVisitas = 7;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getTelefoneSos() {
        return telefoneSos;
    }

    public void setTelefoneSos(String telefoneSos) {
        this.telefoneSos = telefoneSos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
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

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getPontoReferencia() {
        return pontoReferencia;
    }

    public void setPontoReferencia(String pontoReferencia) {
        this.pontoReferencia = pontoReferencia;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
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

    public String getTelefoneTrabalho() {
        return telefoneTrabalho;
    }

    public void setTelefoneTrabalho(String telefoneTrabalho) {
        this.telefoneTrabalho = telefoneTrabalho;
    }

    public Integer getQuantidadeFilhos() {
        return quantidadeFilhos;
    }

    public void setQuantidadeFilhos(Integer quantidadeFilhos) {
        this.quantidadeFilhos = quantidadeFilhos;
    }

    public Boolean getFilhosMenores() {
        return filhosMenores;
    }

    public void setFilhosMenores(Boolean filhosMenores) {
        this.filhosMenores = filhosMenores;
    }

    public String getContatoEmergencia() {
        return contatoEmergencia;
    }

    public void setContatoEmergencia(String contatoEmergencia) {
        this.contatoEmergencia = contatoEmergencia;
    }

    public String getTelefoneEmergencia() {
        return telefoneEmergencia;
    }

    public void setTelefoneEmergencia(String telefoneEmergencia) {
        this.telefoneEmergencia = telefoneEmergencia;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Integer getPrioridadeVisita() {
        return prioridadeVisita;
    }

    public void setPrioridadeVisita(Integer prioridadeVisita) {
        this.prioridadeVisita = prioridadeVisita;
    }

    public Integer getDiasEntreVisitas() {
        return diasEntreVisitas;
    }

    public void setDiasEntreVisitas(Integer diasEntreVisitas) {
        this.diasEntreVisitas = diasEntreVisitas;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    public Boolean getRequerVisitaUrgente() {
        return requerVisitaUrgente;
    }

    public void setRequerVisitaUrgente(Boolean requerVisitaUrgente) {
        this.requerVisitaUrgente = requerVisitaUrgente;
    }

    public String getMotivoUrgencia() {
        return motivoUrgencia;
    }

    public void setMotivoUrgencia(String motivoUrgencia) {
        this.motivoUrgencia = motivoUrgencia;
    }

    public List<MedidaProtetiva> getMedidasProtetivas() {
        return medidasProtetivas;
    }

    public void setMedidasProtetivas(List<MedidaProtetiva> medidasProtetivas) {
        this.medidasProtetivas = medidasProtetivas;
    }

    public List<AgressorMariaPenha> getAgressores() {
        return agressores;
    }

    public void setAgressores(List<AgressorMariaPenha> agressores) {
        this.agressores = agressores;
    }

    public List<VisitaMariaPenha> getVisitas() {
        return visitas;
    }

    public void setVisitas(List<VisitaMariaPenha> visitas) {
        this.visitas = visitas;
    }

    public List<OcorrenciaMariaPenha> getOcorrencias() {
        return ocorrencias;
    }

    public void setOcorrencias(List<OcorrenciaMariaPenha> ocorrencias) {
        this.ocorrencias = ocorrencias;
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

    public Usuario getCadastradoPor() {
        return cadastradoPor;
    }

    public void setCadastradoPor(Usuario cadastradoPor) {
        this.cadastradoPor = cadastradoPor;
    }

    // Helper methods
    public boolean temCoordenadas() {
        return latitude != null && longitude != null;
    }

    public String getEnderecoCompleto() {
        StringBuilder sb = new StringBuilder();
        if (endereco != null) sb.append(endereco);
        if (bairro != null) sb.append(", ").append(bairro);
        if (cidade != null) sb.append(" - ").append(cidade);
        if (uf != null) sb.append("/").append(uf);
        if (cep != null) sb.append(" - CEP: ").append(cep);
        return sb.toString();
    }

    public boolean temFoto() {
        return foto != null && foto.length > 0;
    }

    public boolean temMedidaVigente() {
        return medidasProtetivas.stream()
                .anyMatch(m -> m.getStatus() != null && m.getStatus().isAtiva());
    }

    public MedidaProtetiva getMedidaVigente() {
        return medidasProtetivas.stream()
                .filter(m -> m.getStatus() != null && m.getStatus().isAtiva())
                .findFirst()
                .orElse(null);
    }

    public long countMedidasVigentes() {
        return medidasProtetivas.stream()
                .filter(m -> m.getStatus() != null && m.getStatus().isAtiva())
                .count();
    }

    public VisitaMariaPenha getUltimaVisita() {
        return visitas.isEmpty() ? null : visitas.get(0);
    }

    public LocalDateTime getDataUltimaVisita() {
        VisitaMariaPenha ultima = getUltimaVisita();
        return ultima != null ? ultima.getDataHora() : null;
    }

    public boolean visitaAtrasada() {
        if (diasEntreVisitas == null || diasEntreVisitas <= 0) return false;
        LocalDateTime ultimaVisita = getDataUltimaVisita();
        if (ultimaVisita == null) return true;
        return ultimaVisita.plusDays(diasEntreVisitas).isBefore(LocalDateTime.now());
    }

    public long getDiasDesdeUltimaVisita() {
        LocalDateTime ultimaVisita = getDataUltimaVisita();
        if (ultimaVisita == null) return -1;
        return java.time.temporal.ChronoUnit.DAYS.between(ultimaVisita.toLocalDate(), LocalDate.now());
    }

    public String getStatusVisita() {
        if (requerVisitaUrgente != null && requerVisitaUrgente) {
            return "URGENTE";
        }
        if (visitaAtrasada()) {
            return "ATRASADA";
        }
        long dias = getDiasDesdeUltimaVisita();
        if (dias < 0) {
            return "PENDENTE";
        }
        if (diasEntreVisitas != null && dias >= diasEntreVisitas - 1) {
            return "PROXIMA";
        }
        return "EM_DIA";
    }

    public String getStatusVisitaDescricao() {
        String status = getStatusVisita();
        switch (status) {
            case "URGENTE": return "Urgente";
            case "ATRASADA": return "Atrasada";
            case "PENDENTE": return "Pendente";
            case "PROXIMA": return "Proxima";
            case "EM_DIA": return "Em dia";
            default: return status;
        }
    }

    public Integer getIdade() {
        if (dataNascimento == null) return null;
        return java.time.Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public String getTelefoneNumerico() {
        if (telefone == null) return "";
        return telefone.replaceAll("[^0-9]", "");
    }

    public String getUltimaVisitaFormatada() {
        LocalDateTime ultimaVisita = getDataUltimaVisita();
        if (ultimaVisita == null) return "Nunca visitada";
        return ultimaVisita.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy"));
    }

    public boolean isUrgente() {
        return "URGENTE".equals(getStatusVisita());
    }

    public boolean isAtrasada() {
        return "ATRASADA".equals(getStatusVisita());
    }

    public boolean isEmDia() {
        return "EM_DIA".equals(getStatusVisita());
    }

    public void addAgressor(AgressorMariaPenha agressor) {
        agressores.add(agressor);
        agressor.setVitima(this);
    }

    public void removeAgressor(AgressorMariaPenha agressor) {
        agressores.remove(agressor);
        agressor.setVitima(null);
    }

    public void addMedidaProtetiva(MedidaProtetiva medida) {
        medidasProtetivas.add(medida);
        medida.setVitima(this);
    }

    public void removeMedidaProtetiva(MedidaProtetiva medida) {
        medidasProtetivas.remove(medida);
        medida.setVitima(null);
    }

    public void addVisita(VisitaMariaPenha visita) {
        visitas.add(visita);
        visita.setVitima(this);
    }

    public void addOcorrencia(OcorrenciaMariaPenha ocorrencia) {
        ocorrencias.add(ocorrencia);
        ocorrencia.setVitima(this);
    }
}
