package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.mariapenha.repository.MedidaProtetivaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.VitimaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.repository.OcorrenciaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.AgressorMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.VisitaMariaPenhaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;

import com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoVisita;
import com.demo.MVPGCM.modules.mariapenha.model.VisitaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.OcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.AgressorMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VinculoAgressor;
import com.demo.MVPGCM.modules.mariapenha.model.TipoMedidaProtetiva;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@Order(3) // Executa apos DataInitializer
@Profile("dev") // SEGURANCA: Apenas em ambiente de desenvolvimento
public class MariaPenhaDataInitializer implements CommandLineRunner {

    @Autowired
    private VitimaMariaPenhaRepository vitimaRepository;

    @Autowired
    private AgressorMariaPenhaRepository agressorRepository;

    @Autowired
    private MedidaProtetivaRepository medidaRepository;

    @Autowired
    private VisitaMariaPenhaRepository visitaRepository;

    @Autowired
    private OcorrenciaMariaPenhaRepository ocorrenciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Value("${app.demo.forcar-dados:false}")
    private boolean forcarDadosDemo;

    private Random random = new Random();

    @Override
    public void run(String... args) {
        log.info("\n========================================");
        log.info("  INICIALIZANDO DADOS - MARIA DA PENHA");
        log.info("========================================\n");

        if (vitimaRepository.count() > 0 && !forcarDadosDemo) {
            log.info("Dados do Maria da Penha ja existem, pulando...\n");
            return;
        }

        try {
            criarVitimas();
            criarAgressores();
            criarMedidasProtetivas();
            criarVisitas();
            criarOcorrencias();

            log.info("\n========================================");
            log.info("  MARIA DA PENHA - DADOS CRIADOS!");
            log.info("========================================\n");
        } catch (Exception e) {
            log.error("Erro ao criar dados do Maria da Penha: {}", e.getMessage());
            log.error("Verifique se as tabelas estao corretas no banco de dados.");
        }
    }

    private void criarVitimas() {
        log.info("[1/5] Criando vitimas...");

        // Dados ficticios para teste - Vitimas
        Object[][] vitimas = {
            // Nome, CPF, DataNasc, Telefone, Endereco, Bairro, Prioridade, DiasVisita, Urgente
            {"Maria Silva Santos", "123.456.789-01", LocalDate.of(1985, 3, 15), "(17) 99123-4567", "Rua Sao Paulo, 450", "Centro", 1, 3, false},
            {"Ana Paula Oliveira", "234.567.890-12", LocalDate.of(1990, 7, 22), "(17) 99234-5678", "Av. Brasil, 1200", "Jardim America", 1, 5, true},
            {"Juliana Costa Ferreira", "345.678.901-23", LocalDate.of(1988, 11, 8), "(17) 99345-6789", "Rua Minas Gerais, 320", "Vila Maria", 2, 7, false},
            {"Fernanda Rodrigues Lima", "456.789.012-34", LocalDate.of(1992, 5, 30), "(17) 99456-7890", "Av. Antonio Olympio, 850", "Centro", 2, 7, false},
            {"Carla Aparecida Souza", "567.890.123-45", LocalDate.of(1980, 9, 12), "(17) 99567-8901", "Rua XV de Novembro, 180", "Jardim Paulista", 1, 5, true},
            {"Patricia Helena Martins", "678.901.234-56", LocalDate.of(1995, 1, 25), "(17) 99678-9012", "Rua Rio de Janeiro, 520", "Vila Uniao", 3, 10, false},
            {"Luciana Alves Pereira", "789.012.345-67", LocalDate.of(1987, 4, 18), "(17) 99789-0123", "Av. Francisco Jalles, 1450", "Jardim Oiti", 2, 7, false},
            {"Sandra Regina Gomes", "890.123.456-78", LocalDate.of(1975, 8, 5), "(17) 99890-1234", "Rua Parana, 280", "Centro", 1, 3, false},
            {"Cristiane Dias Nunes", "901.234.567-89", LocalDate.of(1993, 12, 3), "(17) 99901-2345", "Av. 7 de Setembro, 920", "Vila Industrial", 2, 7, false},
            {"Roberta Freitas Castro", "012.345.678-90", LocalDate.of(1982, 6, 28), "(17) 99012-3456", "Rua Jose Bonifacio, 340", "Jardim Trianon", 3, 14, false}
        };

        String[] profissoes = {"Domestica", "Comerciaria", "Professora", "Autonoma", "Cabeleireira", "Vendedora", "Diarista", "Cozinheira", "Auxiliar Administrativa", "Costureira"};

        // Coordenadas reais de Jales
        double[][] coordenadas = {
            {-20.26905, -50.54628}, {-20.26784, -50.54512}, {-20.27156, -50.54215},
            {-20.26321, -50.55012}, {-20.26842, -50.54789}, {-20.26189, -50.55234},
            {-20.27512, -50.53856}, {-20.26978, -50.54856}, {-20.25923, -50.55612},
            {-20.26923, -50.54289}
        };

        for (int i = 0; i < vitimas.length; i++) {
            Object[] v = vitimas[i];
            VitimaMariaPenha vitima = new VitimaMariaPenha();
            vitima.setNome((String) v[0]);
            vitima.setCpf((String) v[1]);
            vitima.setDataNascimento((LocalDate) v[2]);
            vitima.setTelefone((String) v[3]);
            vitima.setEndereco((String) v[4]);
            vitima.setBairro((String) v[5]);
            vitima.setCidade("Jales");
            vitima.setUf("SP");
            vitima.setCep("15700-" + String.format("%03d", random.nextInt(999)));
            vitima.setPrioridadeVisita((Integer) v[6]);
            vitima.setDiasEntreVisitas((Integer) v[7]);
            vitima.setRequerVisitaUrgente((Boolean) v[8]);
            vitima.setAtiva(true);
            vitima.setLatitude(coordenadas[i][0]);
            vitima.setLongitude(coordenadas[i][1]);
            vitima.setProfissao(profissoes[i]);
            vitima.setQuantidadeFilhos(random.nextInt(4));
            vitima.setFilhosMenores(random.nextBoolean());
            vitima.setTelefoneSos("(17) 99999-" + String.format("%04d", random.nextInt(10000)));
            vitima.setContatoEmergencia("Mae de " + ((String) v[0]).split(" ")[0]);
            vitima.setTelefoneEmergencia("(17) 98888-" + String.format("%04d", random.nextInt(10000)));
            vitima.setEmail(((String) v[0]).split(" ")[0].toLowerCase() + "@email.com");
            vitima.setDataCadastro(LocalDateTime.now().minusDays(random.nextInt(180)));

            if ((Boolean) v[8]) {
                vitima.setMotivoUrgencia("Agressor foi visto nas proximidades nos ultimos dias");
            }

            vitimaRepository.save(vitima);
        }
        log.info("    > {} vitimas criadas!", vitimas.length);
    }

    private void criarAgressores() {
        log.info("[2/5] Criando agressores...");

        List<VitimaMariaPenha> vitimas = vitimaRepository.findAll();

        // Nomes masculinos para agressores
        String[] nomes = {"Jose", "Carlos", "Antonio", "Paulo", "Marcos", "Roberto", "Fernando", "Ricardo", "Eduardo", "Luiz"};
        String[] sobrenomes = {"Silva", "Santos", "Oliveira", "Souza", "Pereira", "Costa", "Rodrigues", "Almeida", "Nascimento", "Lima"};
        String[] profissoes = {"Pedreiro", "Motorista", "Vendedor", "Autonomo", "Mecanico", "Eletricista", "Pintor", "Seguranca", "Comerciante", "Desempregado"};
        VinculoAgressor[] vinculos = {VinculoAgressor.EX_MARIDO, VinculoAgressor.EX_COMPANHEIRO, VinculoAgressor.EX_NAMORADO, VinculoAgressor.MARIDO, VinculoAgressor.COMPANHEIRO};

        int count = 0;
        for (VitimaMariaPenha vitima : vitimas) {
            // Cada vitima tem 1 ou 2 agressores
            int numAgressores = 1 + random.nextInt(2);
            for (int j = 0; j < numAgressores; j++) {
                AgressorMariaPenha agressor = new AgressorMariaPenha();
                agressor.setVitima(vitima);
                agressor.setNome(nomes[random.nextInt(nomes.length)] + " " + sobrenomes[random.nextInt(sobrenomes.length)]);
                agressor.setCpf(String.format("%03d.%03d.%03d-%02d", random.nextInt(1000), random.nextInt(1000), random.nextInt(1000), random.nextInt(100)));
                agressor.setDataNascimento(LocalDate.now().minusYears(30 + random.nextInt(20)));
                agressor.setVinculo(vinculos[random.nextInt(vinculos.length)]);
                agressor.setTelefone("(17) 9" + String.format("%04d-%04d", random.nextInt(10000), random.nextInt(10000)));
                agressor.setProfissao(profissoes[random.nextInt(profissoes.length)]);
                agressor.setEndereco("Rua " + sobrenomes[random.nextInt(sobrenomes.length)] + ", " + (100 + random.nextInt(900)));
                agressor.setBairro(vitima.getBairro());
                agressor.setCidade("Jales");
                agressor.setUf("SP");
                agressor.setCaracteristicas("Altura aprox. 1," + (65 + random.nextInt(20)) + "m, " + (random.nextBoolean() ? "magro" : "forte") + ", cabelo " + (random.nextBoolean() ? "curto" : "raspado"));
                agressor.setPortaArma(random.nextInt(10) < 2);
                agressor.setHistoricoAlcool(random.nextInt(10) < 4);
                agressor.setHistoricoDrogas(random.nextInt(10) < 2);
                agressor.setHistoricoViolencia(random.nextInt(10) < 6);
                agressor.setPreso(random.nextInt(10) < 1);
                agressor.setDataCadastro(LocalDateTime.now().minusDays(random.nextInt(150)));

                agressorRepository.save(agressor);
                count++;
            }
        }
        log.info("    > {} agressores criados!", count);
    }

    private void criarMedidasProtetivas() {
        log.info("[3/5] Criando medidas protetivas...");

        List<VitimaMariaPenha> vitimas = vitimaRepository.findAll();
        List<AgressorMariaPenha> todosAgressores = agressorRepository.findAll();

        TipoMedidaProtetiva[] tipos = TipoMedidaProtetiva.values();
        String[] juizos = {"Juizado de Violencia Domestica de Jales", "Vara Criminal de Jales", "Vara da Familia de Jales"};
        String[] varas = {"1a Vara", "2a Vara", "3a Vara"};
        String[] juizes = {"Dr. Carlos Alberto Mendes", "Dra. Patricia Helena Silva", "Dr. Roberto Ferreira Costa"};

        int count = 0;
        int numeroProcesso = 1001;

        for (VitimaMariaPenha vitima : vitimas) {
            // 70% das vitimas tem medida protetiva
            if (random.nextInt(10) < 7) {
                List<AgressorMariaPenha> agressoresDaVitima = todosAgressores.stream()
                    .filter(a -> a.getVitima().getId().equals(vitima.getId()))
                    .toList();

                if (agressoresDaVitima.isEmpty()) continue;

                MedidaProtetiva medida = new MedidaProtetiva();
                medida.setVitima(vitima);
                medida.setAgressor(agressoresDaVitima.get(0));
                medida.setNumeroProcesso("0000" + numeroProcesso++ + "-" + (50 + random.nextInt(30)) + ".2024.8.26.0297");
                medida.setTipo(tipos[random.nextInt(Math.min(4, tipos.length))]); // Tipos mais comuns
                medida.setDataExpedicao(LocalDate.now().minusDays(30 + random.nextInt(180)));

                // 80% tem validade, 20% indeterminada
                if (random.nextInt(10) < 8) {
                    medida.setDataValidade(medida.getDataExpedicao().plusMonths(6));
                }

                // Status baseado na validade
                if (medida.getDataValidade() != null && medida.getDataValidade().isBefore(LocalDate.now())) {
                    medida.setStatus(random.nextBoolean() ? StatusMedidaProtetiva.VENCIDA : StatusMedidaProtetiva.RENOVADA);
                } else {
                    medida.setStatus(StatusMedidaProtetiva.VIGENTE);
                }

                medida.setJuizo(juizos[random.nextInt(juizos.length)]);
                medida.setVara(varas[random.nextInt(varas.length)]);
                medida.setJuiz(juizes[random.nextInt(juizes.length)]);
                medida.setDistanciaMinima(100 + random.nextInt(200));
                medida.setDescricaoMedida("Proibido ao agressor aproximar-se da vitima e de seus familiares, devendo manter distancia minima de " + medida.getDistanciaMinima() + " metros.");
                medida.setDataCadastro(LocalDateTime.now().minusDays(random.nextInt(150)));

                medidaRepository.save(medida);
                count++;
            }
        }
        log.info("    > {} medidas protetivas criadas!", count);
    }

    private void criarVisitas() {
        log.info("[4/5] Criando visitas...");

        List<VitimaMariaPenha> vitimas = vitimaRepository.findAll();
        List<Gcm> gcms = gcmRepository.findByAtivoTrueOrderByNomeAsc();

        if (gcms.isEmpty()) {
            log.info("    > ERRO: Nenhum GCM encontrado!");
            return;
        }

        SituacaoVisita[] situacoes = SituacaoVisita.values();
        String[] relatos = {
            "Vitima encontrada em casa, sem sinais de violencia recente. Relata estar bem e seguindo medidas de seguranca.",
            "Visita realizada com sucesso. Vitima agradeceu o acompanhamento da GCM.",
            "Vitima estava trabalhando no momento da visita. Vizinha informou que esta tudo tranquilo.",
            "Residencia visitada, vitima estava acompanhada de familiar. Sem ocorrencias a relatar.",
            "Vitima relata estar receosa, pois viu o agressor passando pela rua ontem. Orientada a ligar 190 caso aconteca novamente.",
            "Visita preventiva realizada. Vitima seguindo todas as orientacoes passadas anteriormente.",
            "Vitima encontrada em bom estado. Filhos estavam na escola no momento da visita."
        };

        int count = 0;
        for (VitimaMariaPenha vitima : vitimas) {
            // Cada vitima tem de 2 a 6 visitas nos ultimos 60 dias
            int numVisitas = 2 + random.nextInt(5);
            for (int i = 0; i < numVisitas; i++) {
                VisitaMariaPenha visita = new VisitaMariaPenha();
                visita.setVitima(vitima);
                visita.setGcm(gcms.get(random.nextInt(gcms.size())));
                visita.setDataHora(LocalDateTime.now().minusDays(random.nextInt(60)).minusHours(random.nextInt(12)));
                visita.setSituacao(situacoes[random.nextInt(situacoes.length)]);
                visita.setObservacoes(relatos[random.nextInt(relatos.length)]);
                visita.setVitimaPresente(random.nextInt(10) < 8);
                visita.setAgressorVisto(random.nextInt(10) < 1);

                if (visita.getAgressorVisto()) {
                    visita.setObservacoes("ATENCAO: Agressor foi avistado nas proximidades durante a visita!");
                }

                // Coordenadas da vitima + pequena variacao
                if (vitima.getLatitude() != null) {
                    visita.setLatitudeCheckin(vitima.getLatitude() + (random.nextDouble() * 0.001 - 0.0005));
                    visita.setLongitudeCheckin(vitima.getLongitude() + (random.nextDouble() * 0.001 - 0.0005));
                }

                visita.setDataCadastro(visita.getDataHora());

                visitaRepository.save(visita);
                count++;
            }
        }
        log.info("    > {} visitas criadas!", count);
    }

    private void criarOcorrencias() {
        log.info("[5/5] Criando ocorrencias...");

        List<VitimaMariaPenha> vitimas = vitimaRepository.findAll();
        List<Gcm> gcms = gcmRepository.findByAtivoTrueOrderByNomeAsc();

        if (gcms.isEmpty()) {
            log.info("    > ERRO: Nenhum GCM encontrado!");
            return;
        }

        TipoOcorrenciaMariaPenha[] tipos = TipoOcorrenciaMariaPenha.values();
        String[] gravidades = {"LEVE", "MODERADA", "GRAVE", "GRAVISSIMA"};

        String[] descricoes = {
            "Vitima acionou a GCM relatando que o agressor estava tentando invadir a residencia.",
            "Ligacao de vizinhos informando discussao acalorada e gritos vindos da casa da vitima.",
            "Vitima relata ter recebido mensagens ameacadoras do agressor pelo celular.",
            "Agressor foi visto rondando as proximidades da casa da vitima.",
            "Vitima procurou a GCM relatando ter sido seguida pelo agressor quando voltava do trabalho.",
            "Descumprimento de medida protetiva - agressor se aproximou da vitima no mercado.",
            "Vitima relata que agressor tentou contato por meio de terceiros.",
            "Vizinha relatou ter visto o agressor estacionado em frente a casa da vitima."
        };

        String[] providencias = {
            "Patrulhamento redobrado na regiao. Vitima orientada sobre medidas de seguranca.",
            "Conduzido o agressor a delegacia para lavratura de BO.",
            "Registrado BO eletronico. Encaminhado para o Juizado de Violencia Domestica.",
            "Vitima encaminhada ao hospital para exames. Registrado BO.",
            "Patrulha permaneceu no local ate a vitima se sentir segura.",
            "Agressor localizado e conduzido a delegacia por descumprimento de medida protetiva.",
            "Vitima orientada a registrar todas as tentativas de contato como prova.",
            "Intensificada a ronda ostensiva no bairro."
        };

        int count = 0;
        for (VitimaMariaPenha vitima : vitimas) {
            // 50% das vitimas tem ocorrencias
            if (random.nextInt(10) < 5) {
                int numOcorrencias = 1 + random.nextInt(3);
                for (int i = 0; i < numOcorrencias; i++) {
                    OcorrenciaMariaPenha ocorrencia = new OcorrenciaMariaPenha();
                    ocorrencia.setVitima(vitima);
                    ocorrencia.setGcm(gcms.get(random.nextInt(gcms.size())));

                    LocalDateTime dataOcorrencia = LocalDateTime.now().minusDays(random.nextInt(90));
                    ocorrencia.setDataHora(dataOcorrencia);

                    int tipoIdx = random.nextInt(tipos.length);
                    ocorrencia.setTipo(tipos[tipoIdx]);
                    ocorrencia.setGravidade(gravidades[random.nextInt(gravidades.length)]);
                    ocorrencia.setDescricao(descricoes[random.nextInt(descricoes.length)]);
                    ocorrencia.setProvidencias(providencias[random.nextInt(providencias.length)]);
                    ocorrencia.setLocalOcorrencia(vitima.getEndereco() + ", " + vitima.getBairro());

                    // 30% tem encaminhamento para delegacia
                    if (random.nextInt(10) < 3) {
                        ocorrencia.setEncaminhadoDelegacia(true);
                        ocorrencia.setDelegacia("Delegacia de Policia de Jales");
                        ocorrencia.setBoletimOcorrencia("BO-" + String.format("%06d", random.nextInt(1000000)) + "/2024");
                    }

                    // 10% com encaminhamento hospitalar
                    if (random.nextInt(10) < 1) {
                        ocorrencia.setEncaminhadoHospital(true);
                        ocorrencia.setHospital("Santa Casa de Jales");
                    }

                    // 5% com prisao do agressor
                    ocorrencia.setAgressorPreso(random.nextInt(20) < 1);

                    // 20% requer acompanhamento
                    if (random.nextInt(10) < 2) {
                        ocorrencia.setRequerAcompanhamento(true);
                        ocorrencia.setAcompanhamentoConcluido(random.nextBoolean());
                    }

                    // Coordenadas
                    if (vitima.getLatitude() != null) {
                        ocorrencia.setLatitude(vitima.getLatitude() + (random.nextDouble() * 0.002 - 0.001));
                        ocorrencia.setLongitude(vitima.getLongitude() + (random.nextDouble() * 0.002 - 0.001));
                    }

                    ocorrencia.setDataCadastro(dataOcorrencia.plusMinutes(30 + random.nextInt(60)));

                    ocorrenciaRepository.save(ocorrencia);
                    count++;
                }
            }
        }
        log.info("    > {} ocorrencias criadas!", count);
    }
}
