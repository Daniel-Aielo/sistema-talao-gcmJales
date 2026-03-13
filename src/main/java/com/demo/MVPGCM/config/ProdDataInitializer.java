package com.demo.MVPGCM.config;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inicializador para ambientes de producao/deploy.
 * Cria APENAS o usuario administrador inicial.
 * NAO cria dados de demonstracao.
 */
@Slf4j
@Component
@Order(1)
@Profile({"prod", "deploy"})
public class ProdDataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("\n========================================");
        log.info("  INICIALIZACAO DE PRODUCAO");
        log.info("========================================\n");

        criarUsuarioAdmin();

        log.info("\n========================================");
        log.info("  SISTEMA PRONTO PARA USO");
        log.info("========================================\n");
    }

    private void criarUsuarioAdmin() {
        if (usuarioRepository.findByLogin("admin").isEmpty()) {
            log.info("Criando usuario administrador inicial...");

            Usuario admin = new Usuario();
            admin.setLogin("admin");
            admin.setNome("Administrador");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setPerfil(Perfil.ADMIN);
            admin.setAtivo(true);

            usuarioRepository.save(admin);

            log.info(">>> Usuario admin criado com sucesso!");
            log.info(">>> Login: admin");
            log.info(">>> Senha: admin123");
            log.info(">>> IMPORTANTE: Altere a senha apos o primeiro acesso!");
        } else {
            log.info("Usuario admin ja existe - nenhuma acao necessaria");
        }
    }
}
