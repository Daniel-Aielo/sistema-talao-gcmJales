package com.demo.MVPGCM.modules.efetivo.service;

import com.demo.MVPGCM.modules.efetivo.model.ConfiguracaoEscala;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.repository.ConfiguracaoEscalaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfiguracaoEscalaService {

    private final ConfiguracaoEscalaRepository repository;
    private final TurnoService turnoService;

    /**
     * Busca a configuracao atual ou cria uma vazia.
     */
    public ConfiguracaoEscala getConfiguracao() {
        return repository.findConfiguracao()
            .orElseGet(() -> {
                ConfiguracaoEscala config = new ConfiguracaoEscala();
                config.setId(1L);
                return repository.save(config);
            });
    }

    /**
     * Verifica se a configuracao esta completa.
     */
    public boolean isConfigurada() {
        return repository.findConfiguracao()
            .map(ConfiguracaoEscala::isConfigurada)
            .orElse(false);
    }

    /**
     * Salva a configuracao.
     */
    @Transactional
    public ConfiguracaoEscala salvar(ConfiguracaoEscala config) {
        config.setId(1L);  // Garante singleton
        log.info("Salvando configuracao de escala: Par1={}, Par2={}",
            config.getDescricaoPar1(),
            config.getDescricaoPar2());
        return repository.save(config);
    }

    /**
     * Configura os pares de turnos.
     */
    @Transactional
    public ConfiguracaoEscala configurarPares(
            Long turnoDiurnoPar1Id,
            Long turnoNoturnoPar1Id,
            Long turnoDiurnoPar2Id,
            Long turnoNoturnoPar2Id) {

        ConfiguracaoEscala config = getConfiguracao();

        if (turnoDiurnoPar1Id != null) {
            config.setTurnoDiurnoPar1(turnoService.buscarPorId(turnoDiurnoPar1Id).orElse(null));
        }
        if (turnoNoturnoPar1Id != null) {
            config.setTurnoNoturnoPar1(turnoService.buscarPorId(turnoNoturnoPar1Id).orElse(null));
        }
        if (turnoDiurnoPar2Id != null) {
            config.setTurnoDiurnoPar2(turnoService.buscarPorId(turnoDiurnoPar2Id).orElse(null));
        }
        if (turnoNoturnoPar2Id != null) {
            config.setTurnoNoturnoPar2(turnoService.buscarPorId(turnoNoturnoPar2Id).orElse(null));
        }

        return salvar(config);
    }

    /**
     * Retorna qual par trabalha em uma data.
     * @return 1 ou 2
     */
    public int getParAtivo(LocalDate data) {
        ConfiguracaoEscala config = getConfiguracao();
        return config.getParAtivo(data);
    }

    /**
     * Retorna o turno diurno ativo para uma data.
     */
    public Optional<Turno> getTurnoDiurnoAtivo(LocalDate data) {
        ConfiguracaoEscala config = getConfiguracao();
        return Optional.ofNullable(config.getTurnoDiurnoAtivo(data));
    }

    /**
     * Retorna o turno noturno ativo para uma data.
     */
    public Optional<Turno> getTurnoNoturnoAtivo(LocalDate data) {
        ConfiguracaoEscala config = getConfiguracao();
        return Optional.ofNullable(config.getTurnoNoturnoAtivo(data));
    }

    /**
     * Retorna ambos os turnos ativos para uma data.
     */
    public TurnoPar getTurnosAtivos(LocalDate data) {
        ConfiguracaoEscala config = getConfiguracao();
        return new TurnoPar(
            config.getTurnoDiurnoAtivo(data),
            config.getTurnoNoturnoAtivo(data),
            config.getParAtivo(data)
        );
    }

    /**
     * Record para representar um par de turnos.
     */
    public record TurnoPar(Turno diurno, Turno noturno, int numeroPar) {
        public boolean isCompleto() {
            return diurno != null && noturno != null;
        }
    }

    /**
     * Inicializa configuracao padrao se nao existir.
     * Busca turnos por nome (Alfa, Bravo, Charlie, Delta).
     */
    @Transactional
    public void inicializarPadrao() {
        if (isConfigurada()) {
            log.debug("Configuracao de escala ja existe");
            return;
        }

        log.info("Inicializando configuracao padrao de escala...");

        ConfiguracaoEscala config = getConfiguracao();

        // Buscar turnos por nome
        turnoService.buscarPorNome("Alfa").ifPresent(config::setTurnoDiurnoPar1);
        turnoService.buscarPorNome("Bravo").ifPresent(config::setTurnoNoturnoPar1);
        turnoService.buscarPorNome("Charlie").ifPresent(config::setTurnoDiurnoPar2);
        turnoService.buscarPorNome("Delta").ifPresent(config::setTurnoNoturnoPar2);

        salvar(config);
        log.info("Configuracao padrao de escala criada");
    }
}
