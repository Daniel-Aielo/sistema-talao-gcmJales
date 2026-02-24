package com.demo.MVPGCM.dto;

import com.demo.MVPGCM.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO resumido para usuarios.
 * Nao expoe senha ou dados sensiveis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumoDTO {

    private Long id;
    private String login;
    private String nome;
    private String perfilDescricao;
    private Boolean ativo;
    private String gcmNome;
    private String gcmMatricula;

    public static UsuarioResumoDTO fromEntity(Usuario usuario) {
        if (usuario == null) return null;

        UsuarioResumoDTOBuilder builder = UsuarioResumoDTO.builder()
                .id(usuario.getId())
                .login(usuario.getLogin())
                .nome(usuario.getNome())
                .perfilDescricao(usuario.getPerfil() != null ? usuario.getPerfil().getDescricao() : null)
                .ativo(usuario.getAtivo());

        if (usuario.getGcm() != null) {
            builder.gcmNome(usuario.getGcm().getNome())
                   .gcmMatricula(usuario.getGcm().getMatricula());
        }

        return builder.build();
    }
}
