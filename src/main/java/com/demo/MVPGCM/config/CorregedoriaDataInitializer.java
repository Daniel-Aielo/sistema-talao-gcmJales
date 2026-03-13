package com.demo.MVPGCM.config;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.*;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@Order(5) // Executa apos DataInitializer
@Profile("dev")
public class CorregedoriaDataInitializer implements CommandLineRunner {

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    private SindicanciaRepository sindicanciaRepository;

    @Autowired
    private PADRepository padRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Random random = new Random();

    @Override
    public void run(String... args) {
        log.info("\n========================================");
        log.info("  INICIALIZANDO DADOS DA CORREGEDORIA");
        log.info("========================================\n");

        log.info("Estado atual:");
        log.info("  - Denuncias: {}", denunciaRepository.count());
        log.info("  - Sindicancias: {}", sindicanciaRepository.count());
        log.info("  - PADs: {}", padRepository.count());

        if (denunciaRepository.count() > 0) {
            log.info("\nDados de Corregedoria ja existem, pulando...");
            return;
        }

        List<Gcm> gcms = gcmRepository.findByAtivoTrueOrderByNomeAsc();
        Usuario corregedor = usuarioRepository.findByLogin("corregedor").orElse(null);

        if (gcms.size() < 5) {
            log.info("Poucos GCMs cadastrados. Execute primeiro com dados de GCM.");
            return;
        }

        criarDenuncias(gcms, corregedor);
        criarSindicancias(gcms, corregedor);

        log.info("\n========================================");
        log.info("  DADOS DA CORREGEDORIA INICIALIZADOS!");
        log.info("========================================\n");
    }

    private void criarDenuncias(List<Gcm> gcms, Usuario corregedor) {
        log.info("[1/2] Criando denuncias...");

        // Denuncias recebidas (urgentes - sem analise ha mais de 7 dias)
        criarDenuncia("DEN-20260215-001", TipoDenuncia.EXTERNA, StatusDenuncia.RECEBIDA,
            gcms.get(5), null,
            "Joao Carlos Silva", null, "(17) 99999-1234",
            "Comportamento inadequado durante abordagem na Praca da Matriz. " +
            "O agente teria sido grosseiro e usado linguagem impropria com cidadao idoso.",
            LocalDateTime.now().minusDays(12), null, null);

        criarDenuncia("DEN-20260220-002", TipoDenuncia.ANONIMA, StatusDenuncia.RECEBIDA,
            gcms.get(7), null,
            null, null, null,
            "GCM estaria dormindo durante o turno noturno na base operacional. " +
            "Fato teria ocorrido por volta das 03h da madrugada.",
            LocalDateTime.now().minusDays(8), null, null);

        // Denuncias em analise
        criarDenuncia("DEN-20260225-003", TipoDenuncia.INTERNA, StatusDenuncia.EM_ANALISE,
            gcms.get(9), corregedor,
            "Inspetor Fernando Alves", null, null,
            "Uso inadequado de viatura para fins particulares. " +
            "GCM teria utilizado viatura GCM-03 para transportar materiais pessoais.",
            LocalDateTime.now().minusDays(5), LocalDateTime.now().minusDays(3),
            "Denuncia admitida para analise. Fatos narrados merecem apuracao.");

        criarDenuncia("DEN-20260228-004", TipoDenuncia.EXTERNA, StatusDenuncia.EM_ANALISE,
            gcms.get(11), corregedor,
            "Maria Aparecida Santos", null, "(17) 98888-5678",
            "Excesso no uso da forca durante ocorrencia no Jardim America. " +
            "Denuncia acompanhada de video gravado por testemunha.",
            LocalDateTime.now().minusDays(3), LocalDateTime.now().minusDays(1),
            "Situacao grave que requer investigacao aprofundada.");

        // Denuncias que geraram sindicancia
        criarDenuncia("DEN-20260201-005", TipoDenuncia.EXTERNA, StatusDenuncia.SINDICANCIA_INSTAURADA,
            gcms.get(13), corregedor,
            "Pedro Henrique Oliveira", null, "(17) 97777-9012",
            "Desvio de materiais do almoxarifado da GCM. " +
            "Sumiram 5 coletes balisticos e 3 radios comunicadores.",
            LocalDateTime.now().minusDays(25), LocalDateTime.now().minusDays(20),
            "Fatos graves comprovados. Instaurada sindicancia para apuracao completa.");

        // Denuncias arquivadas
        criarDenuncia("DEN-20260115-006", TipoDenuncia.ANONIMA, StatusDenuncia.ARQUIVADA,
            gcms.get(15), corregedor,
            null, null, null,
            "GCM estaria recebendo propina de comerciantes do centro.",
            LocalDateTime.now().minusDays(45), LocalDateTime.now().minusDays(30),
            "Denuncia generica sem elementos minimos de prova. Arquivada por falta de justa causa.");

        criarDenuncia("DEN-20260120-007", TipoDenuncia.EXTERNA, StatusDenuncia.ARQUIVADA,
            gcms.get(17), corregedor,
            "Antonio Jose Ferreira", null, "(17) 96666-3456",
            "Reclamacao sobre tempo de resposta em ocorrencia.",
            LocalDateTime.now().minusDays(40), LocalDateTime.now().minusDays(35),
            "Nao caracteriza falta disciplinar. Tempo de resposta dentro do padrao operacional.");

        log.info("    > 7 denuncias criadas!");
    }

    private void criarDenuncia(String protocolo, TipoDenuncia tipo, StatusDenuncia status,
                               Gcm gcmDenunciado, Usuario usuarioParecer,
                               String denuncianteNome, String denuncianteCpf, String denuncianteTelefone,
                               String descricao, LocalDateTime dataRecebimento,
                               LocalDateTime dataParecer, String parecer) {
        Denuncia d = new Denuncia();
        d.setProtocolo(protocolo);
        d.setTipo(tipo);
        d.setStatus(status);
        d.setGcmDenunciado(gcmDenunciado);
        d.setDenuncianteNome(denuncianteNome);
        d.setDenuncianteCpf(denuncianteCpf);
        d.setDenuncianteTelefone(denuncianteTelefone);
        d.setDescricao(descricao);
        d.setDataRecebimento(dataRecebimento);
        d.setDataFatos(dataRecebimento.toLocalDate().minusDays(random.nextInt(5)));
        d.setLocalFatos("Jales-SP");
        if (dataParecer != null) {
            d.setDataParecer(dataParecer);
            d.setUsuarioParecer(usuarioParecer);
            d.setParecerAdmissibilidade(parecer);
        }
        denunciaRepository.save(d);
    }

    private void criarSindicancias(List<Gcm> gcms, Usuario corregedor) {
        log.info("[2/2] Criando sindicancias...");

        // Sindicancia em andamento - prazo proximo
        Sindicancia s1 = new Sindicancia();
        s1.setNumero("SIN-2026-001");
        s1.setGcmSindicado(gcms.get(13));
        s1.setGcmSindicante(gcms.get(3)); // Inspetor
        s1.setDataAbertura(LocalDate.now().minusDays(25));
        s1.setPrazo(LocalDate.now().plusDays(5));
        s1.setFatos("Apurar responsabilidade pelo desaparecimento de 5 coletes balisticos e 3 radios " +
                   "comunicadores do almoxarifado da GCM, conforme denuncia DEN-20260201-005. " +
                   "O servidor era responsavel pelo controle de materiais no periodo.");
        s1.setEnquadramento("Art. 132, X da Lei 8.112/90 - Lesao aos cofres publicos");
        s1.setStatus(StatusSindicancia.EM_ANDAMENTO);
        s1.setProrrogada(false);
        sindicanciaRepository.save(s1);

        // Sindicancia em andamento - atrasada
        Sindicancia s2 = new Sindicancia();
        s2.setNumero("SIN-2026-002");
        s2.setGcmSindicado(gcms.get(8));
        s2.setGcmSindicante(gcms.get(4));
        s2.setDataAbertura(LocalDate.now().minusDays(40));
        s2.setPrazo(LocalDate.now().minusDays(5));
        s2.setFatos("Apurar possivel uso indevido de viatura oficial para fins particulares. " +
                   "Segundo relatos, o servidor teria utilizado viatura GCM-02 para transporte de " +
                   "materiais de construcao para sua residencia em horario de servico.");
        s2.setStatus(StatusSindicancia.EM_ANDAMENTO);
        s2.setProrrogada(false);
        sindicanciaRepository.save(s2);

        // Sindicancia prorrogada
        Sindicancia s3 = new Sindicancia();
        s3.setNumero("SIN-2026-003");
        s3.setGcmSindicado(gcms.get(10));
        s3.setGcmSindicante(gcms.get(3));
        s3.setDataAbertura(LocalDate.now().minusDays(50));
        s3.setPrazo(LocalDate.now().plusDays(15));
        s3.setFatos("Investigar conduta do servidor durante ocorrencia de perturbacao do sossego. " +
                   "Ha denuncia de que o agente teria agido com truculencia e usado forca desproporcional " +
                   "contra moradores de um condominio.");
        s3.setStatus(StatusSindicancia.PRORROGADA);
        s3.setProrrogada(true);
        s3.setDataProrrogacao(LocalDate.now().minusDays(5));
        s3.setMotivoProrrogacao("Necessidade de oitiva de testemunhas adicionais identificadas.");
        sindicanciaRepository.save(s3);

        // Sindicancia concluida - arquivada
        Sindicancia s4 = new Sindicancia();
        s4.setNumero("SIN-2026-004");
        s4.setGcmSindicado(gcms.get(6));
        s4.setGcmSindicante(gcms.get(4));
        s4.setDataAbertura(LocalDate.now().minusDays(70));
        s4.setPrazo(LocalDate.now().minusDays(40));
        s4.setDataConclusao(LocalDate.now().minusDays(42));
        s4.setFatos("Apurar denuncia de atraso habitual no inicio do turno de servico.");
        s4.setStatus(StatusSindicancia.ARQUIVADA);
        s4.setConclusao("Apos analise de livros de ponto e depoimentos, constatou-se que os atrasos " +
                       "foram esporadicos e justificados. O servidor foi orientado sobre a importancia " +
                       "da pontualidade. Nao ha elementos para caracterizar falta disciplinar grave. " +
                       "Recomenda-se o arquivamento sem aplicacao de penalidade.");
        sindicanciaRepository.save(s4);

        // Sindicancia concluida - convertida em PAD
        Sindicancia s5 = new Sindicancia();
        s5.setNumero("SIN-2025-015");
        s5.setGcmSindicado(gcms.get(12));
        s5.setGcmSindicante(gcms.get(3));
        s5.setDataAbertura(LocalDate.now().minusDays(90));
        s5.setPrazo(LocalDate.now().minusDays(60));
        s5.setDataConclusao(LocalDate.now().minusDays(58));
        s5.setFatos("Apurar conduta de servidor que teria se envolvido em briga em bar, " +
                   "fora do horario de servico, mas identificando-se como GCM.");
        s5.setStatus(StatusSindicancia.CONVERTIDA_PAD);
        s5.setConclusao("Restou comprovado que o servidor se envolveu em altercacao fisica em " +
                       "estabelecimento comercial, usando sua condicao funcional para intimidar " +
                       "os envolvidos. Conduta passivel de pena mais grave que advertencia. " +
                       "Recomenda-se a instauracao de PAD.");
        sindicanciaRepository.save(s5);

        log.info("    > 5 sindicancias criadas!");
    }
}
