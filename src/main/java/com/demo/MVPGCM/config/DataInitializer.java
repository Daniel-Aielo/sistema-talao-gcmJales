package com.demo.MVPGCM.config;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NaturezaRepository naturezaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Criar admin padrao se nao existir
        if (!usuarioRepository.existsByLogin("admin")) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setLogin("admin");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setPerfil(Perfil.ADMIN);
            admin.setAtivo(true);
            usuarioRepository.save(admin);
            System.out.println("Usuario admin criado: admin / admin123");
        }

        // Criar operador padrao se nao existir
        if (!usuarioRepository.existsByLogin("operador")) {
            Usuario operador = new Usuario();
            operador.setNome("Operador Padrao");
            operador.setLogin("operador");
            operador.setSenha(passwordEncoder.encode("operador123"));
            operador.setPerfil(Perfil.OPERADOR);
            operador.setAtivo(true);
            usuarioRepository.save(operador);
            System.out.println("Usuario operador criado: operador / operador123");
        }

        // Criar naturezas basicas se nao existirem
        if (naturezaRepository.count() == 0) {
            String[] naturezas = {
                "Patrulhamento Preventivo",
                "Auxilio ao Municipe",
                "Ocorrencia de Transito",
                "Perturbacao do Sossego",
                "Averiguacao de Denuncia",
                "Apoio a Fiscalizacao",
                "Ronda Escolar",
                "Escolta",
                "Atendimento de Alarme",
                "Apoio a Outros Orgaos"
            };

            for (String desc : naturezas) {
                Natureza natureza = new Natureza();
                natureza.setDescricao(desc);
                natureza.setAtivo(true);
                naturezaRepository.save(natureza);
            }
            System.out.println("Naturezas basicas criadas!");
        }
    }
}
