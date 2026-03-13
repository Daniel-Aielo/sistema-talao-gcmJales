package com.demo.MVPGCM.config;

import com.demo.MVPGCM.modules.rondaescolar.model.*;
import com.demo.MVPGCM.modules.rondaescolar.repository.EscolaRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.RondaEscolarRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.OcorrenciaEscolarRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Component
@Order(4) // Executa apos MariaPenhaDataInitializer
@Profile("dev") // SEGURANCA: Apenas em ambiente de desenvolvimento
public class RondaEscolarDataInitializer implements CommandLineRunner {

    @Autowired
    private EscolaRepository escolaRepository;

    @Autowired
    private RondaEscolarRepository rondaRepository;

    @Autowired
    private OcorrenciaEscolarRepository ocorrenciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private ViaturaRepository viaturaRepository;

    @Value("${app.demo.forcar-dados:false}")
    private boolean forcarDadosDemo;

    private Random random = new Random();

    @Override
    public void run(String... args) {
        log.info("\n========================================");
        log.info("  INICIALIZANDO DADOS - RONDA ESCOLAR");
        log.info("========================================\n");

        if (escolaRepository.count() > 0 && !forcarDadosDemo) {
            log.info("Dados do Ronda Escolar ja existem, pulando...\n");
            return;
        }

        try {
            criarEscolas();
            criarRondas();
            criarOcorrencias();

            log.info("\n========================================");
            log.info("  RONDA ESCOLAR - DADOS CRIADOS!");
            log.info("========================================\n");
        } catch (Exception e) {
            log.error("Erro ao criar dados do Ronda Escolar: {}", e.getMessage());
            log.error("Verifique se as tabelas estao corretas no banco de dados.");
        }
    }

    private void criarEscolas() {
        log.info("[1/3] Criando escolas...");

        // Escolas reais e ficticias de Jales-SP
        Object[][] escolas = {
            // Nome, Tipo, Endereco, Bairro, Lat, Lng, Prioridade, Alunos, Telefone, Diretor
            {"EMEF Prof. Alfredo Machado", TipoEscola.MUNICIPAL, "Rua Sao Paulo, 1200", "Centro", -20.26842, -50.54628, 2, 450, "(17) 3632-1001", "Maria Helena Santos"},
            {"EMEF Coronel Jose Venancio", TipoEscola.MUNICIPAL, "Av. Brasil, 890", "Jardim America", -20.26705, -50.54312, 3, 520, "(17) 3632-1002", "Carlos Eduardo Lima"},
            {"EMEF Prof. Maria Thereza", TipoEscola.MUNICIPAL, "Rua Minas Gerais, 450", "Vila Maria", -20.27156, -50.54215, 2, 380, "(17) 3632-1003", "Ana Paula Ferreira"},
            {"EMEI Vovo Lucinda", TipoEscola.CMEI, "Rua XV de Novembro, 320", "Centro", -20.26921, -50.54856, 1, 180, "(17) 3632-1004", "Juliana Costa"},
            {"EMEI Crianca Feliz", TipoEscola.CMEI, "Av. Antonio Olympio, 1050", "Jardim Oiti", -20.26321, -50.55012, 1, 150, "(17) 3632-1005", "Fernanda Rodrigues"},
            {"EE Prof. Joaquim de Oliveira", TipoEscola.ESTADUAL, "Rua Jose Bonifacio, 780", "Jardim Trianon", -20.26189, -50.55234, 3, 890, "(17) 3632-2001", "Roberto Almeida"},
            {"EE Dr. Jorge Americano", TipoEscola.ESTADUAL, "Av. Francisco Jalles, 1890", "Centro", -20.27512, -50.53856, 3, 1100, "(17) 3632-2002", "Patricia Helena Silva"},
            {"EE Profa. Maria de Lourdes", TipoEscola.ESTADUAL, "Rua Parana, 540", "Vila Uniao", -20.26978, -50.54789, 2, 720, "(17) 3632-2003", "Marcos Antonio Costa"},
            {"Colegio Objetivo Jales", TipoEscola.PARTICULAR, "Av. 7 de Setembro, 1200", "Centro", -20.25923, -50.55612, 1, 400, "(17) 3632-3001", "Eduardo Ferreira"},
            {"Colegio Dom Bosco", TipoEscola.PARTICULAR, "Rua Rio de Janeiro, 890", "Jardim Paulista", -20.26923, -50.54289, 1, 350, "(17) 3632-3002", "Sandra Regina Nunes"},
            {"Creche Municipal Pequeno Principe", TipoEscola.CRECHE, "Rua Goias, 230", "Vila Industrial", -20.27234, -50.54567, 2, 80, "(17) 3632-1006", "Luciana Alves"},
            {"Creche Cantinho do Saber", TipoEscola.CRECHE, "Rua Bahia, 450", "Jardim Prado", -20.27456, -50.54123, 2, 60, "(17) 3632-1007", "Cristiane Dias"},
            {"CEI Esperanca", TipoEscola.CEI, "Av. Getulio Vargas, 890", "Conjunto Habitacional", -20.27789, -50.53456, 3, 120, "(17) 3632-1008", "Roberta Freitas"},
            {"EMEF Nelson Mandela", TipoEscola.MUNICIPAL, "Rua Amazonas, 670", "Jardim Aeroporto", -20.26567, -50.55789, 2, 410, "(17) 3632-1009", "Jose Carlos Oliveira"},
            {"EE Prof. Sebastiao Pereira", TipoEscola.ESTADUAL, "Av. Jales, 2100", "Vila Nova", -20.26123, -50.53234, 3, 950, "(17) 3632-2004", "Carla Aparecida Souza"}
        };

        String[] turnos = {"Manha e Tarde", "Manha, Tarde e Noite", "Integral", "Manha e Tarde"};
        String[] horarios = {"07:00 - 17:00", "07:00 - 22:00", "07:00 - 18:00", "06:30 - 17:30"};

        for (Object[] e : escolas) {
            Escola escola = new Escola();
            escola.setNome((String) e[0]);
            escola.setTipo((TipoEscola) e[1]);
            escola.setEndereco((String) e[2]);
            escola.setBairro((String) e[3]);
            escola.setLatitude((Double) e[4]);
            escola.setLongitude((Double) e[5]);
            escola.setPrioridadeRonda((Integer) e[6]);
            escola.setQuantidadeAlunos((Integer) e[7]);
            escola.setTelefone((String) e[8]);
            escola.setDiretor((String) e[9]);
            escola.setCep("15700-" + String.format("%03d", random.nextInt(999)));
            escola.setTurnoFuncionamento(turnos[random.nextInt(turnos.length)]);
            escola.setHorarioFuncionamento(horarios[random.nextInt(horarios.length)]);
            escola.setPossuiVigilancia(random.nextInt(10) < 3); // 30% tem vigilancia
            escola.setAtiva(true);
            escola.setEmail(((String) e[0]).toLowerCase()
                .replaceAll("[^a-z0-9]", "")
                .substring(0, Math.min(15, ((String) e[0]).length())) + "@educacao.jales.sp.gov.br");

            if (random.nextInt(10) < 3) {
                escola.setObservacoes("Escola com historico de ocorrencias. Requer atencao especial.");
            }

            escolaRepository.save(escola);
        }
        log.info("    > {} escolas criadas!", escolas.length);
    }

    private void criarRondas() {
        log.info("[2/3] Criando rondas...");

        List<Escola> escolas = escolaRepository.findAll();
        List<Gcm> gcms = gcmRepository.findByAtivoTrueOrderByNomeAsc();
        List<Viatura> viaturas = viaturaRepository.findByAtivoTrue();

        if (gcms.isEmpty()) {
            log.info("    > ERRO: Nenhum GCM encontrado!");
            return;
        }

        SituacaoLocal[] situacoes = SituacaoLocal.values();
        String[] observacoes = {
            "Ronda realizada sem intercorrencias. Escola funcionando normalmente.",
            "Verificado portoes e cercas. Tudo em ordem.",
            "Conversado com vigia da escola. Sem ocorrencias a relatar.",
            "Realizada ronda perimetral. Nenhuma irregularidade detectada.",
            "Escola fechada no momento. Verificado portas e janelas.",
            "Horario de entrada de alunos. Acompanhado o fluxo.",
            "Horario de saida. Muita movimentacao de pais. Tudo tranquilo.",
            "Verificado iluminacao externa. Uma lampada queimada - informado direcao.",
            "Ronda preventiva noturna. Sem movimentacao suspeita.",
            "Encontrado grupo de jovens nas proximidades. Abordados e orientados.",
            "Verificado estacionamento. Veiculos de funcionarios identificados.",
            "Carro suspeito nas proximidades. Placa anotada, veiculo se afastou.",
            null, null, null // Algumas rondas sem observacoes
        };

        int count = 0;

        // Criar rondas dos ultimos 30 dias
        for (int dia = 0; dia < 30; dia++) {
            LocalDateTime dataBase = LocalDateTime.now().minusDays(dia);

            // 3 a 8 rondas por dia
            int rondasNoDia = 3 + random.nextInt(6);

            for (int r = 0; r < rondasNoDia; r++) {
                Escola escola = escolas.get(random.nextInt(escolas.size()));
                Gcm gcm = gcms.get(random.nextInt(gcms.size()));
                Viatura viatura = viaturas.isEmpty() ? null : viaturas.get(random.nextInt(viaturas.size()));

                // Horarios tipicos de ronda: 06-08h, 11-13h, 17-19h, 21-23h
                int[] horasRonda = {6, 7, 11, 12, 17, 18, 21, 22};
                int hora = horasRonda[random.nextInt(horasRonda.length)];
                int minuto = random.nextInt(60);

                LocalDateTime dataHora = dataBase.with(LocalTime.of(hora, minuto));

                RondaEscolar ronda = new RondaEscolar();
                ronda.setEscola(escola);
                ronda.setGcm(gcm);
                ronda.setViatura(viatura);
                ronda.setDataHora(dataHora);
                ronda.setHoraChegada(dataHora);

                // 90% das rondas sao realizadas, 8% pendentes, 2% canceladas
                int statusRnd = random.nextInt(100);
                if (statusRnd < 90) {
                    ronda.setStatus(StatusRonda.REALIZADA);
                    ronda.setHoraSaida(dataHora.plusMinutes(5 + random.nextInt(20)));
                    ronda.calcularDuracao();
                } else if (statusRnd < 98) {
                    ronda.setStatus(StatusRonda.PENDENTE);
                } else {
                    ronda.setStatus(StatusRonda.CANCELADA);
                    ronda.setObservacoes("Ronda cancelada - chamada de emergencia em outro local");
                }

                // Coordenadas GPS (escola + pequena variacao)
                if (escola.getLatitude() != null) {
                    double latVariacao = (random.nextDouble() * 0.0005) - 0.00025;
                    double lngVariacao = (random.nextDouble() * 0.0005) - 0.00025;
                    ronda.setLatitudeCheckin(escola.getLatitude() + latVariacao);
                    ronda.setLongitudeCheckin(escola.getLongitude() + lngVariacao);
                    ronda.setPrecisaoGps(10.0 + random.nextDouble() * 50); // 10-60m
                    ronda.calcularDistanciaEscola();
                }

                // Situacao no local (maioria normal)
                int sitRnd = random.nextInt(100);
                if (sitRnd < 85) {
                    ronda.setSituacaoLocal(SituacaoLocal.NORMAL);
                } else if (sitRnd < 95) {
                    ronda.setSituacaoLocal(SituacaoLocal.ATENCAO);
                } else {
                    ronda.setSituacaoLocal(SituacaoLocal.CRITICO);
                }

                // Observacoes
                String obs = observacoes[random.nextInt(observacoes.length)];
                if (obs != null) {
                    ronda.setObservacoes(obs);
                }

                rondaRepository.save(ronda);
                count++;
            }
        }
        log.info("    > {} rondas criadas!", count);
    }

    private void criarOcorrencias() {
        log.info("[3/3] Criando ocorrencias...");

        List<RondaEscolar> rondas = rondaRepository.findAllByOrderByDataHoraDesc();

        if (rondas.isEmpty()) {
            log.info("    > ERRO: Nenhuma ronda encontrada!");
            return;
        }

        TipoOcorrenciaEscolar[] tipos = TipoOcorrenciaEscolar.values();
        GravidadeOcorrencia[] gravidades = GravidadeOcorrencia.values();

        String[] descricoes = {
            "Encontrado individuo suspeito nas proximidades da escola. Abordado e orientado a se retirar do local.",
            "Verificado tentativa de pichacao no muro da escola. Suspeitos fugiram ao avistar a viatura.",
            "Portao lateral encontrado danificado. Possivel tentativa de invasao. Direcao notificada.",
            "Grupo de jovens fazendo uso de substancias ilicitas nas proximidades. Encaminhados a delegacia.",
            "Vidro de janela quebrado. Aparentemente por pedra. Nao houve invasao.",
            "Veiculo abandonado em frente a escola. Verificado e aguardando guincho.",
            "Briga entre alunos no horario de saida. Situacao controlada. Pais acionados.",
            "Lampadas externas quebradas. Possivel vandalismo. Registrado para providencias.",
            "Individuo tentando vender produtos aos alunos na saida. Abordado e orientado.",
            "Cachorro agressivo nas proximidades. Centro de Zoonoses acionado."
        };

        String[] providencias = {
            "Registro fotografico realizado. BO eletronico lavrado. Patrulhamento redobrado na area.",
            "Suspeitos identificados. Encaminhados a delegacia. Pais dos menores acionados.",
            "Direcao da escola notificada. Solicitado reparo urgente. Intensificada vigilancia.",
            "Apreensao de material ilicito. Conduzidos a delegacia para lavratura de BO.",
            "Registrado boletim de ocorrencia. Fotos anexadas. Seguro da escola acionado.",
            "Proprietario do veiculo identificado. Guincho particular providenciado.",
            "Pais notificados. Direcao ciente. Conselho Tutelar informado.",
            "Fotos registradas. Direcao notificada para acionar manutencao.",
            "Individuo identificado e advertido. Proibido de circular nas proximidades.",
            "Zoonoses capturou o animal. Sem feridos. Area liberada."
        };

        int count = 0;

        // 10% das rondas tem ocorrencias
        for (RondaEscolar ronda : rondas) {
            if (random.nextInt(100) < 10 && ronda.getStatus() == StatusRonda.REALIZADA) {
                OcorrenciaEscolar ocorrencia = new OcorrenciaEscolar();
                ocorrencia.setRonda(ronda);
                ocorrencia.setDataHora(ronda.getDataHora().plusMinutes(random.nextInt(15)));
                ocorrencia.setTipo(tipos[random.nextInt(tipos.length)]);

                int idx = random.nextInt(descricoes.length);
                ocorrencia.setDescricao(descricoes[idx]);
                ocorrencia.setProvidencias(providencias[idx]);

                // Gravidade
                int gravRnd = random.nextInt(100);
                if (gravRnd < 60) {
                    ocorrencia.setGravidade(GravidadeOcorrencia.LEVE);
                } else if (gravRnd < 85) {
                    ocorrencia.setGravidade(GravidadeOcorrencia.MEDIA);
                } else {
                    ocorrencia.setGravidade(GravidadeOcorrencia.GRAVE);
                    ocorrencia.setRequerAcompanhamento(true);
                    ocorrencia.setAcompanhamentoConcluido(random.nextBoolean());
                }

                // Envolvidos
                if (random.nextInt(10) < 7) {
                    String[] envolvidos = {"Desconhecido(s)", "Menor(es) de idade", "Aluno(s) da escola", "Individuo identificado", "Grupo de 3-4 pessoas"};
                    ocorrencia.setEnvolvidos(envolvidos[random.nextInt(envolvidos.length)]);
                }

                ocorrenciaRepository.save(ocorrencia);
                count++;
            }
        }
        log.info("    > {} ocorrencias criadas!", count);
    }
}
