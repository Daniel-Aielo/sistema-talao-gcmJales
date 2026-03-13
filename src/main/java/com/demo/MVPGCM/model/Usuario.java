package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome e obrigatorio")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Login e obrigatorio")
    @Size(min = 3, max = 50, message = "Login deve ter entre 3 e 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Login deve conter apenas letras, numeros, ponto, hifen ou underline")
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @NotBlank(message = "Senha e obrigatoria")
    @Size(min = 6, max = 255, message = "Senha deve ter no minimo 6 caracteres")
    @Column(nullable = false)
    private String senha;

    @NotNull(message = "Perfil e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Perfil perfil;

    @Column(nullable = false)
    private Boolean ativo = true;

    // Vinculo com GCM (opcional - nem todo usuario e um GCM)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", unique = true)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Gcm gcm;

    // Verifica se o usuario esta vinculado a um GCM
    public boolean isVinculadoGcm() {
        return gcm != null;
    }

    // Retorna o nome de exibicao (nome do GCM se vinculado, senao nome do usuario)
    public String getNomeExibicao() {
        if (gcm != null) {
            return gcm.getNomeCompleto();
        }
        return nome;
    }

    // Retorna a matricula do GCM vinculado (se houver)
    public String getMatriculaGcm() {
        if (gcm != null) {
            return gcm.getMatricula();
        }
        return null;
    }
}
