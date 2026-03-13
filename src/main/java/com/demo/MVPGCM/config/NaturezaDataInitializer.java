package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;

import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import com.demo.MVPGCM.repository.NaturezaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Order(1) // Executa primeiro para criar naturezas antes dos taloes
@Profile("dev") // SEGURANCA: Apenas em ambiente de desenvolvimento
public class NaturezaDataInitializer implements CommandLineRunner {

    @Autowired
    private GrupoNaturezaRepository grupoRepository;

    @Autowired
    private NaturezaRepository naturezaRepository;

    @Value("${app.demo.forcar-dados:false}")
    private boolean forcarDadosDemo;

    @Override
    @Transactional
    public void run(String... args) {
        long countGrupos = grupoRepository.count();
        long countNaturezas = naturezaRepository.count();

        log.info("[0/7] Verificando naturezas...");
        log.info("    > Grupos existentes: {}", countGrupos);
        log.info("    > Naturezas existentes: {}", countNaturezas);

        if (countGrupos == 0 || forcarDadosDemo) {
            if (countGrupos > 0 && forcarDadosDemo) {
                log.info("    > Modo demo ativo, mas naturezas ja existem. Mantendo...");
                return;
            }
            log.info("    > Criando grupos e naturezas de ocorrencia...");
            criarGruposENaturezas();
            log.info("    > Grupos e naturezas criados com sucesso!");
        } else {
            log.info("    > Naturezas ja existem, pulando...");
        }
    }

    private void criarGruposENaturezas() {
        // Grupo A - Contra a Pessoa e a Vida
        GrupoNatureza grupoA = criarGrupo("A", "Contra a Pessoa e a Vida", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoA, "A01", "Homicídio Culposo");
        criarNatureza(grupoA, "A02", "Homicídio Doloso");
        criarNatureza(grupoA, "A03", "Homicídio Tentativa");
        criarNatureza(grupoA, "A04", "Aborto");
        criarNatureza(grupoA, "A05", "Agressão");
        criarNatureza(grupoA, "A06", "Infanticídio");
        criarNatureza(grupoA, "A07", "Periclitação de Vida");
        criarNatureza(grupoA, "A08", "Abandono");
        criarNatureza(grupoA, "A09", "Omissão de Socorro");
        criarNatureza(grupoA, "A10", "Ameaça");
        criarNatureza(grupoA, "A11", "Sequestro e Cárcere Privado");
        criarNatureza(grupoA, "A12", "Violação de Domicílio");
        criarNatureza(grupoA, "A13", "Maus-Tratos a Pessoa");
        criarNatureza(grupoA, "A14", "Rixa");
        criarNatureza(grupoA, "A15", "Calúnia");
        criarNatureza(grupoA, "A16", "Difamação");
        criarNatureza(grupoA, "A17", "Injúria");
        criarNatureza(grupoA, "A18", "Constrangimento Ilegal");
        criarNatureza(grupoA, "A19", "Racismo");
        criarNatureza(grupoA, "A20", "Pedido de Socorro");
        criarNatureza(grupoA, "A21", "Encontro de Cadáver");
        criarNatureza(grupoA, "A22", "Suicídio");
        criarNatureza(grupoA, "A23", "Tentativa de Suicídio");
        criarNatureza(grupoA, "A24", "Afogamento em Curso");
        criarNatureza(grupoA, "A25", "Tortura");
        criarNatureza(grupoA, "A26", "Abandono Material");
        criarNatureza(grupoA, "A27", "Abandono Intelectual");
        criarNatureza(grupoA, "A28", "Entrega de Filho Menor a Pessoa Inidônea");
        criarNatureza(grupoA, "A29", "Subtração de Incapaz");
        criarNatureza(grupoA, "A30", "Lesão Corporal");
        criarNatureza(grupoA, "A31", "Menor Desacompanhado");
        criarNatureza(grupoA, "A32", "Condutas Discriminatórias");
        criarNatureza(grupoA, "A98", "Violência Doméstica");
        criarNatureza(grupoA, "A99", "Violência Doméstica - App SOS Mulher");

        // Grupo B - Contra o Patrimônio
        GrupoNatureza grupoB = criarGrupo("B", "Contra o Patrimônio", "#C2410C", "#FFF7ED");
        criarNatureza(grupoB, "B01", "Furto");
        criarNatureza(grupoB, "B02", "Furto Tentativa");
        criarNatureza(grupoB, "B03", "Roubo Tentativa");
        criarNatureza(grupoB, "B04", "Roubo");
        criarNatureza(grupoB, "B05", "Extorsão");
        criarNatureza(grupoB, "B06", "Posse / Invasão de Propriedade");
        criarNatureza(grupoB, "B07", "Dano Material");
        criarNatureza(grupoB, "B08", "Apropriação Indébita");
        criarNatureza(grupoB, "B09", "Estelionato / Fraude");
        criarNatureza(grupoB, "B10", "Receptação");
        criarNatureza(grupoB, "B11", "Latrocínio");
        criarNatureza(grupoB, "B12", "Alarme Disparado");

        // Grupo C - Contra a Tranquilidade e os Mortos
        GrupoNatureza grupoC = criarGrupo("C", "Contra a Tranquilidade e os Mortos", "#A16207", "#FEFCE8");
        criarNatureza(grupoC, "C01", "Perturbação do Sossego");
        criarNatureza(grupoC, "C02", "Conduta Inconveniente");
        criarNatureza(grupoC, "C03", "Embriaguez");
        criarNatureza(grupoC, "C04", "Desinteligência");
        criarNatureza(grupoC, "C05", "Averiguação de Atitude Suspeita");
        criarNatureza(grupoC, "C06", "Perturbação de Cerimônia Funerária");
        criarNatureza(grupoC, "C07", "Violação de Sepultura");
        criarNatureza(grupoC, "C08", "Destruição/Subtração/Ocultação de Cadáver");
        criarNatureza(grupoC, "C09", "Vilipêndio de Cadáver");
        criarNatureza(grupoC, "C99", "Pancadão / Funk / Esquenta");

        // Grupo D - Contra os Costumes
        GrupoNatureza grupoD = criarGrupo("D", "Contra os Costumes", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoD, "D01", "Estupro");
        criarNatureza(grupoD, "D02", "Estupro Tentativa");
        criarNatureza(grupoD, "D03", "Ato Obsceno");
        criarNatureza(grupoD, "D04", "Escrita ou Objeto Obsceno");
        criarNatureza(grupoD, "D06", "Corrupção de Menores");
        criarNatureza(grupoD, "D07", "Rapto");
        criarNatureza(grupoD, "D08", "Exploração do Lenocínio");
        criarNatureza(grupoD, "D09", "Jogos de Azar");
        criarNatureza(grupoD, "D10", "Vadiagem");
        criarNatureza(grupoD, "D11", "Mendicância");
        criarNatureza(grupoD, "D13", "Importunação Ofensiva ao Pudor");

        // Grupo E - Contra a Administração Pública
        GrupoNatureza grupoE = criarGrupo("E", "Contra a Administração Pública", "#5C6678", "#F0F2F5");
        criarNatureza(grupoE, "E01", "Peculato");
        criarNatureza(grupoE, "E02", "Concussão");
        criarNatureza(grupoE, "E03", "Corrupção");
        criarNatureza(grupoE, "E04", "Prevaricação");
        criarNatureza(grupoE, "E05", "Violência Arbitrária");
        criarNatureza(grupoE, "E06", "Usurpação de Função Pública");
        criarNatureza(grupoE, "E07", "Apoio");
        criarNatureza(grupoE, "E08", "Desobediência");
        criarNatureza(grupoE, "E09", "Desacato");
        criarNatureza(grupoE, "E10", "Contrabando / Descaminho");
        criarNatureza(grupoE, "E11", "Abuso de Autoridade");
        criarNatureza(grupoE, "E13", "Resistência");
        criarNatureza(grupoE, "E14", "NUMEC - Núcleo de Mediação Comunitária");
        criarNatureza(grupoE, "E99", "Policial em Perigo");

        // Grupo F - Com Entorpecentes
        GrupoNatureza grupoF = criarGrupo("F", "Com Entorpecentes", "#7C3AED", "#F5F3FF");
        criarNatureza(grupoF, "F01", "Ocorrência com Entorpecente");
        criarNatureza(grupoF, "F02", "Uso de Entorpecentes");

        // Grupo G - Com Presos
        GrupoNatureza grupoG = criarGrupo("G", "Com Presos", "#5C6678", "#F0F2F5");
        criarNatureza(grupoG, "G01", "Ocorrência com Preso");
        criarNatureza(grupoG, "G02", "Comunicação Falsa de Crime / Trote");
        criarNatureza(grupoG, "G03", "Escolta / Transporte / Guarda de Presos");
        criarNatureza(grupoG, "G04", "Descumprimento de Medida Cautelar");
        criarNatureza(grupoG, "G05", "Captura de Procurado");

        // Grupo H - Contra a Organização do Trabalho
        GrupoNatureza grupoH = criarGrupo("H", "Contra a Organização do Trabalho", "#A16207", "#FEFCE8");
        criarNatureza(grupoH, "H01", "Greve");
        criarNatureza(grupoH, "H02", "Piquete");
        criarNatureza(grupoH, "H03", "Tumulto");
        criarNatureza(grupoH, "H04", "Passeata");
        criarNatureza(grupoH, "H05", "Saque / Arrastão");
        criarNatureza(grupoH, "H06", "Manifestação Pública");

        // Grupo I - Contra o Meio Ambiente
        GrupoNatureza grupoI = criarGrupo("I", "Contra o Meio Ambiente", "#15803D", "#F0FDF4");
        criarNatureza(grupoI, "I01", "Degradação Ambiental");
        criarNatureza(grupoI, "I02", "Ocorrência Ambiental GCM");
        criarNatureza(grupoI, "I03", "Outras Ocorrências Ambientais");
        criarNatureza(grupoI, "I04", "Outras Atividades Ambientais");
        criarNatureza(grupoI, "I05", "Vistoria Ambiental");
        criarNatureza(grupoI, "I06", "Descarte Irregular");
        criarNatureza(grupoI, "I99", "Outras Ocorrências Ambientais GCM");

        // Grupo J - Contra a Incolumidade, Paz e Fé Pública
        GrupoNatureza grupoJ = criarGrupo("J", "Contra a Incolumidade, Paz e Fé Pública", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoJ, "J01", "Exercício Ilegal de Profissão");
        criarNatureza(grupoJ, "J02", "Envenenamento de Água Potável");
        criarNatureza(grupoJ, "J03", "Detenção de Suspeito");
        criarNatureza(grupoJ, "J04", "Subversão / Terrorismo");
        criarNatureza(grupoJ, "J05", "Crime Contra a Economia Popular");
        criarNatureza(grupoJ, "J06", "Falsa Identidade");
        criarNatureza(grupoJ, "J07", "Uso de Documento Falso");
        criarNatureza(grupoJ, "J08", "Falsidade Ideológica");
        criarNatureza(grupoJ, "J09", "Arma de Fogo");
        criarNatureza(grupoJ, "J10", "Ocorrência de Falsificação");
        criarNatureza(grupoJ, "J11", "Associação Criminosa");
        criarNatureza(grupoJ, "J12", "Soltura de Balões / Fogos");

        // Grupo K - Com Cães (Canil)
        GrupoNatureza grupoK = criarGrupo("K", "Com Cães - Canil", "#1D4ED8", "#EFF6FF");
        criarNatureza(grupoK, "K01", "Patrulhamento com Cães");
        criarNatureza(grupoK, "K02", "Posto Fixo com Cães");
        criarNatureza(grupoK, "K03", "Treinamento de Cães");
        criarNatureza(grupoK, "K05", "Averiguação de Atitude Suspeita com Cães");
        criarNatureza(grupoK, "K11", "Busca de Armas e Entorpecentes com Cães");
        criarNatureza(grupoK, "K99", "Outras Ocorrências com Cães");

        // Grupo L - Trânsito
        GrupoNatureza grupoL = criarGrupo("L", "Trânsito", "#C2410C", "#FFF7ED");
        criarNatureza(grupoL, "L01", "Veículo");
        criarNatureza(grupoL, "L02", "Estacionamento Irregular");
        criarNatureza(grupoL, "L03", "Direção de Veículo");
        criarNatureza(grupoL, "L04", "Congestionamento");
        criarNatureza(grupoL, "L05", "Infrações e Crimes de Trânsito");
        criarNatureza(grupoL, "L06", "Interdição de Via Pública");
        criarNatureza(grupoL, "L07", "Atropelamento");
        criarNatureza(grupoL, "L08", "Sinistro de Trânsito c/ Vítima");
        criarNatureza(grupoL, "L09", "Sinistro de Trânsito s/ Vítima");
        criarNatureza(grupoL, "L10", "Sinistro de Trânsito com PM");
        criarNatureza(grupoL, "L12", "Sinistro de Trânsito com Moto");
        criarNatureza(grupoL, "L13", "Racha");
        criarNatureza(grupoL, "L14", "Remoção de Barricada");
        criarNatureza(grupoL, "L15", "Desobstrução de Via Pública");
        criarNatureza(grupoL, "L16", "Ordenamento de Trânsito");

        // Grupo M - De Auxílio ao Público
        GrupoNatureza grupoM = criarGrupo("M", "De Auxílio ao Público", "#15803D", "#F0FDF4");
        criarNatureza(grupoM, "M01", "Ocorrência com Pessoa");
        criarNatureza(grupoM, "M02", "Choque Elétrico");
        criarNatureza(grupoM, "M03", "Mergulho / Salto na Água Causa Trauma");
        criarNatureza(grupoM, "M04", "Inseto Agressivo");
        criarNatureza(grupoM, "M05", "Overdose");
        criarNatureza(grupoM, "M06", "Ingestão / Injeção / Inalação de Substância");
        criarNatureza(grupoM, "M07", "Intoxicação por Exposição a Gases");
        criarNatureza(grupoM, "M08", "Lesão por Exposição a PP (Exc. Explosão/Fogo)");
        criarNatureza(grupoM, "M09", "Queimadura Outros");
        criarNatureza(grupoM, "M10", "Desmoronamento");
        criarNatureza(grupoM, "M11", "Auxílio a Gestante");
        criarNatureza(grupoM, "M12", "Desaparecimento de Pessoa");
        criarNatureza(grupoM, "M13", "Orientação ao Munícipe");
        criarNatureza(grupoM, "M14", "Mal Súbito");
        criarNatureza(grupoM, "M15", "Queda de Pessoa");
        criarNatureza(grupoM, "M16", "Queimadura");
        criarNatureza(grupoM, "M18", "Outras Ocorrências com Patrimônio");
        criarNatureza(grupoM, "M19", "Pessoa em Local de Risco");
        criarNatureza(grupoM, "M21", "Emergência Cardíaca");
        criarNatureza(grupoM, "M22", "Emergência Clínica");
        criarNatureza(grupoM, "M23", "Ocorrência Policial Envolvendo Coronavírus");
        criarNatureza(grupoM, "M24", "Abordagem de Indivíduo");
        criarNatureza(grupoM, "M25", "Documento Encontrado");

        // Grupo N - Incêndio e Salvamento
        GrupoNatureza grupoN = criarGrupo("N", "Incêndio e Salvamento", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoN, "N01", "Incêndio");
        criarNatureza(grupoN, "N02", "Explosão");
        criarNatureza(grupoN, "N03", "Superaquecimento de Equipamento");
        criarNatureza(grupoN, "N04", "Vazamento");
        criarNatureza(grupoN, "N06", "Ocorrência com Árvore");
        criarNatureza(grupoN, "N08", "Acidente com Meio de Transporte");
        criarNatureza(grupoN, "N10", "Desmoronamento");
        criarNatureza(grupoN, "N12", "Animal Agressivo");
        criarNatureza(grupoN, "N13", "Ocorrência com Objeto");
        criarNatureza(grupoN, "N14", "Inundação / Enchente");
        criarNatureza(grupoN, "N15", "Queda");
        criarNatureza(grupoN, "N16", "Embarcação de Risco");
        criarNatureza(grupoN, "N17", "Ocorrência de Produto Químico");
        criarNatureza(grupoN, "N21", "Queda de Árvore");
        criarNatureza(grupoN, "N22", "Risco Iminente de Explosão");
        criarNatureza(grupoN, "N23", "Situação de Risco / Vazamento de GLP");
        criarNatureza(grupoN, "N25", "Vistoria Técnica Operacional");
        criarNatureza(grupoN, "N26", "Animal em Risco");
        criarNatureza(grupoN, "N28", "Animal Ferido");
        criarNatureza(grupoN, "N29", "Trinca / Rachadura");
        criarNatureza(grupoN, "N30", "Atividade Educativa de Bombeiro");
        criarNatureza(grupoN, "N31", "Ocorrência Bombeiro Envolvendo Coronavírus");

        // Grupo T - Ocorrência de Teste
        GrupoNatureza grupoT = criarGrupo("T", "Ocorrência de Teste", "#8B95A5", "#F8F9FB");
        criarNatureza(grupoT, "T01", "Ocorrência de Teste");

        // Grupo Z - Ocorrências Não Cadastradas
        GrupoNatureza grupoZ = criarGrupo("Z", "Ocorrências Não Cadastradas", "#1D4ED8", "#EFF6FF");
        criarNatureza(grupoZ, "Z01", "Em Via Pública, Calçada ou Praça");
        criarNatureza(grupoZ, "Z02", "Em Imóvel Privado");
        criarNatureza(grupoZ, "Z03", "Em Imóvel Público");
        criarNatureza(grupoZ, "Z04", "Em Equipamento de Concessão de Serviço Público");
        criarNatureza(grupoZ, "Z05", "No Meio Ambiente");
        criarNatureza(grupoZ, "Z06", "Em Escola");
        criarNatureza(grupoZ, "Z07", "Relacionado a Prostituição");
        criarNatureza(grupoZ, "Z08", "Relacionado a População de Rua");
        criarNatureza(grupoZ, "Z09", "Relacionado a Eventos Não Autorizados");
        criarNatureza(grupoZ, "Z10", "Relacionado a Atividades Irregulares");
        criarNatureza(grupoZ, "Z11", "Relacionado a Falta de Autorização de Funcionamento");
        criarNatureza(grupoZ, "Z12", "Funcionamento sem Autorização - COVID-19");
        criarNatureza(grupoZ, "Z13", "Registro de Evidência Digital");
        criarNatureza(grupoZ, "Z14", "Apoio Fiscalização Comércio Quarentena");
        criarNatureza(grupoZ, "Z15", "Patrulhamento Preventivo");
        criarNatureza(grupoZ, "Z16", "Patrulhamento POP Livre");
        criarNatureza(grupoZ, "Z18", "Patrulhamento Comando");
        criarNatureza(grupoZ, "Z19", "RDO - Rondas Disciplinares Ostensivas");
        criarNatureza(grupoZ, "Z20", "Manutenção de Equipamento");
        criarNatureza(grupoZ, "Z21", "Averiguação Preventiva em Imóvel Público");
        criarNatureza(grupoZ, "Z99", "Ocorrência Não Cadastrada");
    }

    private GrupoNatureza criarGrupo(String codigo, String nome, String corTexto, String corFundo) {
        GrupoNatureza grupo = new GrupoNatureza(codigo, nome, corTexto, corFundo);
        return grupoRepository.save(grupo);
    }

    private void criarNatureza(GrupoNatureza grupo, String codigo, String nome) {
        Natureza natureza = new Natureza(grupo, codigo, nome);
        naturezaRepository.save(natureza);
    }
}
