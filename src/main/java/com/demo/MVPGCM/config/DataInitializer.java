package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.repository.UsuarioRepository;
import com.demo.MVPGCM.repository.NaturezaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.RegimeTurno;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import com.demo.MVPGCM.modules.frota.model.TipoCombustivel;
import com.demo.MVPGCM.model.Perfil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Component
@Order(2) // Executa apos NaturezaDataInitializer
@Profile("dev") // SEGURANCA: Apenas em ambiente de desenvolvimento
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NaturezaRepository naturezaRepository;

    @Autowired
    private ViaturaRepository viaturaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private ManutencaoRepository manutencaoRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    @Autowired
    private AbastecimentoRepository abastecimentoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.demo.forcar-dados:false}")
    private boolean forcarDadosDemo;

    private Random random = new Random();
    private Usuario operadorPadrao;

    @Override
    public void run(String... args) {
        log.info("\n========================================");
        log.info("  INICIALIZANDO DADOS DO SISTEMA");
        log.info("========================================\n");

        if (forcarDadosDemo) {
            log.info(">>> MODO DEMO ATIVADO - Forcando criacao de dados <<<\n");
        }

        // Log do estado atual
        log.info("Estado atual do banco:");
        log.info("  - Usuarios: {}", usuarioRepository.count());
        log.info("  - Naturezas: {}", naturezaRepository.count());
        log.info("  - Viaturas: {}", viaturaRepository.count());
        log.info("  - GCMs: {}", gcmRepository.count());
        log.info("  - Turnos: {}", turnoRepository.count());
        log.info("  - Manutencoes: {}", manutencaoRepository.count());
        log.info("  - Abastecimentos: {}", abastecimentoRepository.count());
        log.info("  - Taloes: {}", talaoRepository.count());
        log.info("");

        criarUsuarios();
        criarViaturas();
        criarGcms();
        criarTurnos();
        criarManutencoes();
        criarAbastecimentos();
        criarTaloes();

        log.info("\n========================================");
        log.info("  DADOS INICIALIZADOS COM SUCESSO!");
        log.info("========================================\n");
    }

    // ========== USUARIOS ==========
    private void criarUsuarios() {
        log.info("[1/7] Criando usuarios...");

        // Admin
        if (!usuarioRepository.existsByLogin("admin")) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador do Sistema");
            admin.setLogin("admin");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setPerfil(Perfil.ADMIN);
            admin.setAtivo(true);
            usuarioRepository.save(admin);
            log.info("    > Usuario ADMIN criado (troque a senha no primeiro acesso)");
        }

        // Comandante
        if (!usuarioRepository.existsByLogin("comandante")) {
            Usuario cmd = new Usuario();
            cmd.setNome("Marcelo Augusto Ribeiro");
            cmd.setLogin("comandante");
            cmd.setSenha(passwordEncoder.encode("cmd123"));
            cmd.setPerfil(Perfil.COMANDANTE);
            cmd.setAtivo(true);
            usuarioRepository.save(cmd);
            log.info("    > Usuario COMANDANTE criado");
        }

        // Subcomandante
        if (!usuarioRepository.existsByLogin("subcomandante")) {
            Usuario subcmd = new Usuario();
            subcmd.setNome("Patricia Helena Costa");
            subcmd.setLogin("subcomandante");
            subcmd.setSenha(passwordEncoder.encode("sub123"));
            subcmd.setPerfil(Perfil.SUBCOMANDANTE);
            subcmd.setAtivo(true);
            usuarioRepository.save(subcmd);
            log.info("    > Usuario SUBCOMANDANTE criado");
        }

        // Corregedor
        if (!usuarioRepository.existsByLogin("corregedor")) {
            Usuario corr = new Usuario();
            corr.setNome("Roberto Carlos Mendes");
            corr.setLogin("corregedor");
            corr.setSenha(passwordEncoder.encode("corr123"));
            corr.setPerfil(Perfil.CORREGEDOR);
            corr.setAtivo(true);
            usuarioRepository.save(corr);
            log.info("    > Usuario CORREGEDOR criado");
        }

        // Inspetor
        if (!usuarioRepository.existsByLogin("inspetor")) {
            Usuario insp = new Usuario();
            insp.setNome("Fernando Alves da Silva");
            insp.setLogin("inspetor");
            insp.setSenha(passwordEncoder.encode("insp123"));
            insp.setPerfil(Perfil.INSPETOR);
            insp.setAtivo(true);
            usuarioRepository.save(insp);
            log.info("    > Usuario INSPETOR criado");
        }

        // Operador/Agente padrao
        if (!usuarioRepository.existsByLogin("operador")) {
            Usuario operador = new Usuario();
            operador.setNome("Central de Operacoes");
            operador.setLogin("operador");
            operador.setSenha(passwordEncoder.encode("operador123"));
            operador.setPerfil(Perfil.AGENTE);
            operador.setAtivo(true);
            usuarioRepository.save(operador);
            log.info("    > Usuario OPERADOR criado");
        }

        operadorPadrao = usuarioRepository.findByLogin("operador").orElse(null);
    }

    // ========== VIATURAS ==========
    private void criarViaturas() {
        if (viaturaRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[2/7] Viaturas ja existem, pulando...");
            return;
        }
        log.info("[2/7] Criando viaturas...");

        Object[][] viaturas = {
            // Prefixo, Placa, Modelo, Marca, Cor, AnoFab, AnoMod, KmAtual, Status
            {"GCM-01", "FRX5A23", "Spin LT 1.8", "Chevrolet", "Branco", 2022, 2023, 45230, StatusViatura.OPERACIONAL},
            {"GCM-02", "GBH8B45", "Spin LT 1.8", "Chevrolet", "Branco", 2022, 2023, 38450, StatusViatura.OPERACIONAL},
            {"GCM-03", "FVT3C67", "Strada Freedom 1.3", "Fiat", "Branco", 2021, 2022, 62100, StatusViatura.OPERACIONAL},
            {"GCM-04", "GKL2D89", "Duster 1.6", "Renault", "Prata", 2021, 2021, 55800, StatusViatura.OPERACIONAL},
            {"GCM-05", "FSS9E12", "Ranger XLS 2.2", "Ford", "Branco", 2020, 2021, 78900, StatusViatura.EM_MANUTENCAO},
            {"GCM-06", "FXP4F34", "S10 LT 2.8", "Chevrolet", "Prata", 2019, 2020, 95200, StatusViatura.OPERACIONAL},
            {"MOTO-01", "GHJ1G56", "CG 160 Start", "Honda", "Branco", 2023, 2024, 12500, StatusViatura.OPERACIONAL},
            {"MOTO-02", "FTR7H78", "XRE 190", "Honda", "Vermelho", 2022, 2023, 28300, StatusViatura.OPERACIONAL},
            {"ROMU-01", "GLP6J90", "Hilux SRV 2.7", "Toyota", "Preto", 2021, 2022, 67400, StatusViatura.OPERACIONAL},
            {"ADM-01", "FWQ0K12", "Onix Plus LTZ", "Chevrolet", "Prata", 2023, 2024, 15600, StatusViatura.RESERVA}
        };

        for (Object[] v : viaturas) {
            Viatura viatura = new Viatura();
            viatura.setPrefixo((String) v[0]);
            viatura.setPlaca((String) v[1]);
            viatura.setModelo((String) v[2]);
            viatura.setMarca((String) v[3]);
            viatura.setCor((String) v[4]);
            viatura.setAnoFabricacao((Integer) v[5]);
            viatura.setAnoModelo((Integer) v[6]);
            viatura.setKmAtual((Integer) v[7]);
            viatura.setStatus((StatusViatura) v[8]);
            viatura.setAtivo(true);
            viatura.setDataAquisicao(LocalDate.of((Integer) v[5], random.nextInt(12) + 1, random.nextInt(28) + 1));
            viatura.setVencimentoLicenciamento(LocalDate.now().plusMonths(random.nextInt(12)));
            viatura.setVencimentoSeguro(LocalDate.now().plusMonths(random.nextInt(6) + 3));
            viatura.setKmProximaTrocaOleo((Integer) v[7] + 5000);
            viatura.setKmProximaRevisao((Integer) v[7] + 10000);
            viaturaRepository.save(viatura);
        }
        log.info("    > {} viaturas criadas!", viaturas.length);
    }

    // ========== GCMs ==========
    private void criarGcms() {
        if (gcmRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[3/7] GCMs ja existem, pulando...");
            return;
        }
        log.info("[3/7] Criando GCMs (agentes)...");

        Object[][] gcms = {
            // Matricula, Nome, Posto, Situacao, Lotacao, DataAdmissao, CNH, PorteArma
            {"001", "Marcelo Augusto Ribeiro", PostoGcm.COMANDANTE, SituacaoGcm.ATIVO, "Comando", LocalDate.of(2005, 3, 15), "AB", true},
            {"002", "Patricia Helena Costa", PostoGcm.SUBCOMANDANTE, SituacaoGcm.ATIVO, "Comando", LocalDate.of(2007, 6, 20), "B", true},
            {"003", "Roberto Carlos Mendes", PostoGcm.INSPETOR_CLASSE_A, SituacaoGcm.ATIVO, "Corregedoria", LocalDate.of(2008, 9, 10), "AB", true},
            {"004", "Fernando Alves da Silva", PostoGcm.INSPETOR, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2010, 1, 5), "AB", true},
            {"005", "Carlos Eduardo Santos", PostoGcm.INSPETOR, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2010, 4, 18), "AB", true},
            {"006", "Anderson Luiz Pereira", PostoGcm.GCM_CLASSE_A, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2012, 7, 22), "AB", true},
            {"007", "Marcos Vinicius Oliveira", PostoGcm.GCM_CLASSE_A, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2012, 8, 30), "B", true},
            {"008", "Rafael Henrique Costa", PostoGcm.GCM_CLASSE_B, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2014, 2, 14), "AB", true},
            {"009", "Lucas Gabriel Martins", PostoGcm.GCM_CLASSE_B, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2014, 5, 8), "AB", true},
            {"010", "Thiago Souza Lima", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2016, 3, 12), "AB", true},
            {"011", "Bruno Rodrigues Almeida", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2016, 6, 25), "B", true},
            {"012", "Gustavo Ferreira Nunes", PostoGcm.GCM, SituacaoGcm.ATIVO, "ROMU", LocalDate.of(2017, 9, 5), "AB", true},
            {"013", "Leandro Dias Castro", PostoGcm.GCM, SituacaoGcm.ATIVO, "ROMU", LocalDate.of(2017, 11, 18), "AB", true},
            {"014", "Ricardo Moreira Campos", PostoGcm.GCM, SituacaoGcm.FERIAS, "Operacional", LocalDate.of(2018, 4, 7), "B", true},
            {"015", "Daniel Barbosa Pinto", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2018, 8, 20), "AB", true},
            {"016", "Felipe Goncalves Ramos", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2019, 1, 15), "B", false},
            {"017", "Eduardo Nascimento Reis", PostoGcm.GCM, SituacaoGcm.LICENCA_MEDICA, "Operacional", LocalDate.of(2019, 5, 28), "AB", true},
            {"018", "Alexandre Teixeira Filho", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2020, 2, 10), "AB", true},
            {"019", "Pedro Henrique Cardoso", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2020, 7, 3), "B", false},
            {"020", "Joao Paulo Monteiro", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2021, 3, 22), "AB", true},
            {"021", "Vinicius Carvalho Lopes", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2021, 9, 14), "B", false},
            {"022", "Gabriel Santos Rocha", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2022, 4, 5), "AB", true},
            {"023", "Matheus Lima Freitas", PostoGcm.GCM, SituacaoGcm.ATIVO, "Administrativo", LocalDate.of(2022, 8, 18), "B", false},
            {"024", "Rodrigo Alves Cunha", PostoGcm.GCM, SituacaoGcm.AFASTADO, "Operacional", LocalDate.of(2023, 1, 10), "AB", true},
            {"025", "Caio Cesar Borges", PostoGcm.GCM, SituacaoGcm.ATIVO, "Operacional", LocalDate.of(2023, 6, 28), "B", false}
        };

        String[] tiposSanguineos = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

        int criados = 0;
        for (Object[] g : gcms) {
            String matricula = (String) g[0];

            // Verificar se ja existe pelo matricula
            if (gcmRepository.findByMatricula(matricula).isPresent()) {
                continue; // Pula se ja existe
            }

            Gcm gcm = new Gcm();
            gcm.setMatricula(matricula);
            gcm.setNome((String) g[1]);
            gcm.setPosto((PostoGcm) g[2]);
            gcm.setSituacao((SituacaoGcm) g[3]);
            gcm.setLotacao((String) g[4]);
            gcm.setDataAdmissao((LocalDate) g[5]);
            gcm.setCnhCategoria((String) g[6]);
            gcm.setPossuiPorteArma((Boolean) g[7]);
            gcm.setAtivo(true);

            // Dados pessoais aleatorios
            gcm.setDataNascimento(LocalDate.now().minusYears(30 + random.nextInt(20)));
            gcm.setCpf(String.format("%03d.%03d.%03d-%02d",
                random.nextInt(1000), random.nextInt(1000), random.nextInt(1000), random.nextInt(100)));
            gcm.setTelefone(String.format("(17) 9%04d-%04d", random.nextInt(10000), random.nextInt(10000)));
            gcm.setEmail(((String) g[1]).toLowerCase().replace(" ", ".").split(" ")[0] + "@gcmjales.sp.gov.br");
            gcm.setTipoSanguineo(tiposSanguineos[random.nextInt(tiposSanguineos.length)]);

            // CNH
            gcm.setCnhValidade(LocalDate.now().plusMonths(random.nextInt(24) + 6));

            // Porte de arma
            if ((Boolean) g[7]) {
                gcm.setValidadePorte(LocalDate.now().plusMonths(random.nextInt(36) + 6));
                gcm.setAptoServicoArmado(true);
                gcm.setArmaModelo("Taurus G2C");
                gcm.setArmaCalibre("9mm");
            }

            // Avaliacoes
            gcm.setUltimaAvaliacaoPsicologica(LocalDate.now().minusMonths(random.nextInt(6) + 1));
            gcm.setProximaAvaliacaoPsicologica(LocalDate.now().plusMonths(random.nextInt(12) + 1));
            gcm.setUltimoTreinamentoTiro(LocalDate.now().minusMonths(random.nextInt(3) + 1));
            gcm.setProximoTreinamentoTiro(LocalDate.now().plusMonths(random.nextInt(6) + 1));

            // Contato emergencia
            gcm.setContatoEmergenciaNome("Familiar de " + ((String) g[1]).split(" ")[0]);
            gcm.setContatoEmergenciaTelefone(String.format("(17) 9%04d-%04d", random.nextInt(10000), random.nextInt(10000)));
            gcm.setContatoEmergenciaParentesco("Conjuge");

            gcmRepository.save(gcm);
            criados++;
        }
        log.info("    > {} agentes GCM criados (de {} definidos)!", criados, gcms.length);
    }

    // ========== TURNOS ==========
    private void criarTurnos() {
        if (turnoRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[4/7] Turnos ja existem, pulando...");
            return;
        }
        log.info("[4/7] Criando turnos...");

        Object[][] turnos = {
            {"Alfa", "Turno Diurno A", LocalTime.of(6, 0), LocalTime.of(18, 0), "Operacional", "#2E7D32"},
            {"Bravo", "Turno Noturno A", LocalTime.of(18, 0), LocalTime.of(6, 0), "Operacional", "#1565C0"},
            {"Charlie", "Turno Diurno B", LocalTime.of(6, 0), LocalTime.of(18, 0), "Operacional", "#F57C00"},
            {"Delta", "Turno Noturno B", LocalTime.of(18, 0), LocalTime.of(6, 0), "Operacional", "#7B1FA2"},
            {"ROMU", "Rondas Ostensivas", LocalTime.of(18, 0), LocalTime.of(6, 0), "ROMU", "#C62828"},
            {"Administrativo", "Expediente Admin", LocalTime.of(8, 0), LocalTime.of(17, 0), "Administrativo", "#455A64"}
        };

        for (Object[] t : turnos) {
            Turno turno = new Turno();
            turno.setNome((String) t[0]);
            turno.setDescricao((String) t[1]);
            turno.setHorarioInicio((LocalTime) t[2]);
            turno.setHorarioFim((LocalTime) t[3]);
            turno.setSetor((String) t[4]);
            turno.setCor((String) t[5]);
            turno.setRegime(RegimeTurno.REGIME_12X36);
            turno.setMinimoAgentes(((String) t[0]).equals("ROMU") ? 4 : 6);
            turno.setAtivo(true);
            turnoRepository.save(turno);
        }
        log.info("    > {} turnos criados!", turnos.length);
    }

    // ========== MANUTENCOES ==========
    private void criarManutencoes() {
        if (manutencaoRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[5/7] Manutencoes ja existem, pulando...");
            return;
        }
        log.info("[5/7] Criando manutencoes...");

        List<Viatura> viaturas = viaturaRepository.findAll();
        if (viaturas.isEmpty()) return;

        String[][] tiposManutencao = {
            {"Troca de Oleo", "Troca de oleo e filtro"},
            {"Freios", "Troca de pastilhas e discos"},
            {"Pneus", "Troca de pneus"},
            {"Alinhamento", "Alinhamento e balanceamento"},
            {"Bateria", "Troca de bateria"},
            {"Revisao Geral", "Revisao preventiva completa"},
            {"Suspensao", "Reparo no sistema de suspensao"},
            {"Eletrica", "Reparo no sistema eletrico"}
        };

        String[] oficinas = {"Auto Center Jales", "Freios e Suspensao Jales", "Pneus & Cia",
                             "Concessionaria Chevrolet", "Oficina do Carlinhos", "Auto Eletrica Central"};

        int count = 0;
        for (int i = 0; i < 15; i++) {
            Viatura viatura = viaturas.get(random.nextInt(viaturas.size()));
            String[] tipo = tiposManutencao[random.nextInt(tiposManutencao.length)];

            Manutencao m = new Manutencao();
            m.setViatura(viatura);
            m.setData(LocalDate.now().minusDays(random.nextInt(60)));
            m.setTipo(tipo[0]);
            m.setDescricao(tipo[1] + " - " + viatura.getPrefixo());
            m.setCusto(new BigDecimal(100 + random.nextInt(900)));
            m.setKmAtual(viatura.getKmAtual() - random.nextInt(5000));
            m.setOficina(oficinas[random.nextInt(oficinas.length)]);
            m.setConcluida(random.nextBoolean());
            manutencaoRepository.save(m);
            count++;
        }

        // Adicionar algumas manutencoes futuras/pendentes
        for (int i = 0; i < 5; i++) {
            Viatura viatura = viaturas.get(random.nextInt(viaturas.size()));
            String[] tipo = tiposManutencao[random.nextInt(tiposManutencao.length)];

            Manutencao m = new Manutencao();
            m.setViatura(viatura);
            m.setData(LocalDate.now().plusDays(random.nextInt(30)));
            m.setTipo(tipo[0]);
            m.setDescricao(tipo[1] + " agendada - " + viatura.getPrefixo());
            m.setCusto(new BigDecimal(150 + random.nextInt(800)));
            m.setOficina(oficinas[random.nextInt(oficinas.length)]);
            m.setConcluida(false);
            manutencaoRepository.save(m);
            count++;
        }
        log.info("    > {} manutencoes criadas!", count);
    }

    // ========== ABASTECIMENTOS ==========
    private void criarAbastecimentos() {
        if (abastecimentoRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[6/7] Abastecimentos ja existem, pulando...");
            return;
        }
        if (operadorPadrao == null) {
            log.info("[6/7] ERRO: Operador padrao nao encontrado!");
            return;
        }
        log.info("[6/7] Criando abastecimentos...");

        List<Viatura> viaturas = viaturaRepository.findAll();
        if (viaturas.isEmpty()) return;

        String[] postos = {"Posto Shell Centro", "Posto Ipiranga Av. Brasil", "Posto BR Entrada",
                          "Auto Posto Jales", "Posto Petrobras Rodoviaria"};

        int count = 0;
        for (int i = 0; i < 40; i++) {
            Viatura viatura = viaturas.get(random.nextInt(viaturas.size()));
            BigDecimal litros = new BigDecimal(20 + random.nextInt(40));
            BigDecimal precoLitro = new BigDecimal("5." + (50 + random.nextInt(50)));
            BigDecimal valorTotal = litros.multiply(precoLitro).setScale(2, java.math.RoundingMode.HALF_UP);

            Abastecimento a = new Abastecimento();
            a.setViatura(viatura);
            a.setDataHora(LocalDateTime.now().minusDays(random.nextInt(30)).minusHours(random.nextInt(12)));
            a.setLitros(litros);
            a.setPrecoLitro(precoLitro);
            a.setValorTotal(valorTotal);
            a.setKmAtual(viatura.getKmAtual() - random.nextInt(3000));
            a.setPosto(postos[random.nextInt(postos.length)]);
            a.setTipoCombustivel(TipoCombustivel.GASOLINA);
            a.setResponsavel(operadorPadrao);
            abastecimentoRepository.save(a);
            count++;
        }
        log.info("    > {} abastecimentos criados!", count);
    }

    // ========== TALOES ==========
    private void criarTaloes() {
        if (talaoRepository.count() > 0 && !forcarDadosDemo) {
            log.info("[7/7] Taloes ja existem, pulando...");
            return;
        }
        if (operadorPadrao == null) {
            log.info("[7/7] ERRO: Operador padrao nao encontrado!");
            return;
        }

        // Se forcarDadosDemo, apagar taloes existentes primeiro
        if (forcarDadosDemo && talaoRepository.count() > 0) {
            log.info("[7/7] Apagando {} taloes existentes para recriar com coordenadas corretas...", talaoRepository.count());
            talaoRepository.deleteAll();
        }

        log.info("[7/7] Criando taloes de ocorrencia com coordenadas reais de Jales-SP...");

        List<Natureza> naturezas = naturezaRepository.findByAtivoTrue();
        List<Viatura> viaturas = viaturaRepository.findByAtivoTrueOrderByPrefixoAsc();
        List<Gcm> gcms = gcmRepository.findByAtivoTrueOrderByNomeAsc();

        log.info("    > Naturezas disponiveis: {}", naturezas.size());
        log.info("    > Viaturas disponiveis: {}", viaturas.size());
        log.info("    > GCMs disponiveis: {}", gcms.size());

        if (naturezas.isEmpty() || viaturas.isEmpty() || gcms.isEmpty()) {
            log.info("    > ERRO: Faltam dados para criar taloes!");
            return;
        }

        // Locais reais de Jales-SP com coordenadas corretas
        // Formato: {endereco, latitude, longitude}
        String[][] locaisJales = {
            {"Praca da Matriz - Centro", "-20.26905", "-50.54628"},
            {"Av. Brasil, 1500 - Centro", "-20.26784", "-50.54512"},
            {"Rua Sao Paulo, 1200 - Jardim America", "-20.27156", "-50.54215"},
            {"Av. Antonio Olympio, 850 - Vila Maria", "-20.26321", "-50.55012"},
            {"Rua XV de Novembro, 600 - Centro", "-20.26842", "-50.54789"},
            {"Praca da Republica - Centro", "-20.26756", "-50.54685"},
            {"Av. Francisco Jalles, 2100 - Jardim Paulista", "-20.27512", "-50.53856"},
            {"Rua Minas Gerais, 480 - Vila Uniao", "-20.26189", "-50.55234"},
            {"Terminal Rodoviario - Jardim Elizabeth", "-20.27607", "-50.54805"},
            {"Praca do CEU - Jardim Paraiso", "-20.28156", "-50.53512"},
            {"Av. 7 de Setembro, 1800 - Vila Industrial", "-20.25923", "-50.55612"},
            {"Rua Rio de Janeiro, 350 - Centro", "-20.26978", "-50.54856"},
            {"Lago Municipal - Centro", "-20.26612", "-50.54923"},
            {"CAIC - Vila Maria", "-20.26234", "-50.55145"},
            {"Parque de Exposicoes - Jales", "-20.25678", "-50.56012"},
            {"UPA 24h - Jardim America", "-20.27423", "-50.54089"},
            {"Santa Casa de Jales - Centro", "-20.26534", "-50.54745"},
            {"Prefeitura Municipal - Centro", "-20.26823", "-50.54534"},
            {"Estadio Municipal - Vila Maria", "-20.26089", "-50.55345"},
            {"FATEC Jales - Jardim Trianon", "-20.27856", "-50.53234"},
            {"ETEC Jales - Centro", "-20.26456", "-50.54412"},
            {"Corpo de Bombeiros - Centro", "-20.26712", "-50.54612"},
            {"Delegacia de Policia - Centro", "-20.26634", "-50.54523"},
            {"Forum de Jales - Centro", "-20.26789", "-50.54678"},
            {"Mercado Municipal - Centro", "-20.26856", "-50.54734"},
            {"Ginasio de Esportes - Vila Industrial", "-20.25812", "-50.55423"},
            {"Cemiterio Municipal - Vila Uniao", "-20.26023", "-50.55534"},
            {"Av. Jose Bonifacio, 1200 - Centro", "-20.26923", "-50.54289"},
            {"Rua Parana, 800 - Jardim Oiti", "-20.27312", "-50.54567"},
            {"Av. dos Pioneiros, 500 - Centro", "-20.26567", "-50.54834"}
        };

        String[] narrativas = {
            "Solicitante informou que havia individuos em atitude suspeita nas proximidades.",
            "Ao chegar no local, a equipe constatou a situacao e tomou as devidas providencias.",
            "Populares acionaram a GCM informando sobre a ocorrencia.",
            "Durante patrulhamento preventivo, a equipe identificou a situacao.",
            "Apos verificacao, a situacao foi normalizada sem maiores intercorrencias.",
            "Partes envolvidas foram orientadas e a ordem foi restabelecida.",
            "Foi realizado o registro da ocorrencia para fins de documentacao.",
            "A equipe permaneceu no local ate a total normalizacao da situacao."
        };

        int count = 0;
        int numeroTalao = 2024001;

        // Criar taloes dos ultimos 30 dias
        for (int dia = 30; dia >= 0; dia--) {
            LocalDate data = LocalDate.now().minusDays(dia);
            int qtdTaloesDia = 3 + random.nextInt(8); // 3 a 10 taloes por dia

            for (int i = 0; i < qtdTaloesDia; i++) {
                Natureza natureza = naturezas.get(random.nextInt(naturezas.size()));
                Viatura viatura = viaturas.get(random.nextInt(Math.min(6, viaturas.size()))); // Viaturas operacionais
                Gcm gcm = gcms.get(random.nextInt(gcms.size()));

                int hora = 6 + random.nextInt(18); // Entre 6h e 24h
                int minuto = random.nextInt(60);
                LocalDateTime abertura = data.atTime(hora, minuto);

                Talao talao = new Talao();
                talao.setNumero(String.valueOf(numeroTalao++));
                talao.setDataHoraAbertura(abertura);
                talao.setNatureza(natureza);
                // Selecionar local com coordenadas reais
                int localIndex = random.nextInt(locaisJales.length);
                String[] localData = locaisJales[localIndex];
                talao.setLocal(localData[0]);
                talao.setLatitude(Double.parseDouble(localData[1]));
                talao.setLongitude(Double.parseDouble(localData[2]));

                talao.setKmInicial(viatura.getKmAtual() - random.nextInt(100));
                talao.setViatura(viatura);
                talao.setGcmSolicitante(gcm);
                talao.setOperador(operadorPadrao);

                // 90% fechados, 10% abertos (apenas nos ultimos 2 dias)
                boolean fechado = dia > 2 || random.nextInt(10) < 9;
                if (fechado) {
                    talao.setStatus(StatusTalao.FECHADO);
                    int duracaoMinutos = 15 + random.nextInt(90); // 15 a 105 minutos
                    talao.setDataHoraFechamento(abertura.plusMinutes(duracaoMinutos));
                    talao.setKmFinal(talao.getKmInicial() + random.nextInt(20));
                    talao.setNarrativa(narrativas[random.nextInt(narrativas.length)]);
                } else {
                    talao.setStatus(StatusTalao.ABERTO);
                }

                talao.setObservacoes("Atendimento de rotina - " + natureza.getDescricao());

                talaoRepository.save(talao);
                count++;
            }
        }
        log.info("    > {} taloes de ocorrencia criados!", count);
    }
}
