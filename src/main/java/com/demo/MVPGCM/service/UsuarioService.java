package com.demo.MVPGCM.service;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final GcmRepository gcmRepository;
    private final PasswordEncoder passwordEncoder;

    private static final int SENHA_MINIMO_CARACTERES = 8;

    /**
     * Valida a forca da senha
     * @throws ValidationException se a senha nao atender aos requisitos
     */
    public void validarForcaSenha(String senha) {
        if (senha == null || senha.length() < SENHA_MINIMO_CARACTERES) {
            throw new com.demo.MVPGCM.exception.ValidationException("senha",
                "Senha deve ter no minimo " + SENHA_MINIMO_CARACTERES + " caracteres");
        }
        if (!senha.matches(".*[A-Z].*")) {
            throw new com.demo.MVPGCM.exception.ValidationException("senha",
                "Senha deve conter ao menos uma letra maiuscula");
        }
        if (!senha.matches(".*[a-z].*")) {
            throw new com.demo.MVPGCM.exception.ValidationException("senha",
                "Senha deve conter ao menos uma letra minuscula");
        }
        if (!senha.matches(".*\\d.*")) {
            throw new com.demo.MVPGCM.exception.ValidationException("senha",
                "Senha deve conter ao menos um numero");
        }
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarAtivos() {
        return usuarioRepository.findByAtivoTrue();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login);
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuario.getId() == null) {
            // Novo usuario - validar forca da senha
            validarForcaSenha(usuario.getSenha());
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
            log.info("Criando novo usuario: {}", usuario.getLogin());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Usuario usuario, String novaSenha) {
        if (novaSenha != null && !novaSenha.isEmpty()) {
            // Alteracao de senha - validar forca
            validarForcaSenha(novaSenha);
            usuario.setSenha(passwordEncoder.encode(novaSenha));
            log.info("Senha alterada para usuario: {}", usuario.getLogin());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void desativar(Long id) {
        usuarioRepository.findById(id).ifPresent(usuario -> {
            log.info("Desativando usuario: {}", usuario.getLogin());
            usuario.setAtivo(false);
            usuarioRepository.save(usuario);
        });
    }

    public boolean existeLogin(String login) {
        return usuarioRepository.existsByLogin(login);
    }

    // === VINCULO GCM-USUARIO ===

    /**
     * Vincula um GCM a um usuario
     */
    @Transactional
    public void vincularGcm(Long usuarioId, Long gcmId) {
        usuarioRepository.findById(usuarioId).ifPresent(usuario -> {
            gcmRepository.findById(gcmId).ifPresent(gcm -> {
                log.info("Vinculando GCM {} ao usuario {}", gcm.getNome(), usuario.getLogin());
                usuario.setGcm(gcm);
                usuarioRepository.save(usuario);
            });
        });
    }

    /**
     * Remove o vinculo entre um usuario e um GCM
     */
    @Transactional
    public void desvincularGcm(Long usuarioId) {
        usuarioRepository.findById(usuarioId).ifPresent(usuario -> {
            log.info("Desvinculando GCM do usuario {}", usuario.getLogin());
            usuario.setGcm(null);
            usuarioRepository.save(usuario);
        });
    }

    /**
     * Busca o usuario vinculado a um GCM
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorGcm(Long gcmId) {
        return usuarioRepository.findByGcmId(gcmId);
    }

    /**
     * Verifica se um GCM ja esta vinculado a algum usuario
     */
    @Transactional(readOnly = true)
    public boolean gcmJaVinculado(Long gcmId) {
        return usuarioRepository.existsByGcmId(gcmId);
    }

    /**
     * Verifica se um GCM esta vinculado a outro usuario (que nao o informado)
     */
    @Transactional(readOnly = true)
    public boolean gcmVinculadoOutroUsuario(Long gcmId, Long usuarioId) {
        return usuarioRepository.existsByGcmIdAndIdNot(gcmId, usuarioId);
    }

    /**
     * Lista usuarios com GCM vinculado
     */
    @Transactional(readOnly = true)
    public List<Usuario> listarComGcmVinculado() {
        return usuarioRepository.findAllWithGcm();
    }

    /**
     * Lista usuarios sem GCM vinculado
     */
    @Transactional(readOnly = true)
    public List<Usuario> listarSemGcmVinculado() {
        return usuarioRepository.findAllWithoutGcm();
    }

    /**
     * Lista GCMs disponiveis para vinculo (ativos e sem usuario vinculado)
     */
    @Transactional(readOnly = true)
    public List<Gcm> listarGcmsDisponiveisParaVinculo() {
        return gcmRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .filter(gcm -> !gcmJaVinculado(gcm.getId()))
                .toList();
    }

    /**
     * Lista GCMs disponiveis para vinculo a um usuario especifico
     * (inclui o GCM atualmente vinculado ao usuario, se houver)
     */
    @Transactional(readOnly = true)
    public List<Gcm> listarGcmsDisponiveisParaVinculo(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        Long gcmAtualId = usuarioOpt.map(u -> u.getGcm() != null ? u.getGcm().getId() : null).orElse(null);

        return gcmRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .filter(gcm -> !gcmJaVinculado(gcm.getId()) || gcm.getId().equals(gcmAtualId))
                .toList();
    }

    /**
     * Altera a senha do usuario apos verificar a senha atual
     */
    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));

        // Verificar se senha atual esta correta
        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new RuntimeException("Senha atual incorreta");
        }

        // Validar forca da nova senha
        validarForcaSenha(novaSenha);

        // Atualizar senha
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
        log.info("Senha alterada para usuario: {}", usuario.getLogin());
    }
}
