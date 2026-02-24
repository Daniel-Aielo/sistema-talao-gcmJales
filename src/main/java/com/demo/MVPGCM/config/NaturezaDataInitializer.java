package com.demo.MVPGCM.config;

import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import com.demo.MVPGCM.repository.NaturezaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1) // Executa primeiro para criar naturezas antes dos taloes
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

        System.out.println("[0/7] Verificando naturezas...");
        System.out.println("    > Grupos existentes: " + countGrupos);
        System.out.println("    > Naturezas existentes: " + countNaturezas);

        if (countGrupos == 0 || forcarDadosDemo) {
            if (countGrupos > 0 && forcarDadosDemo) {
                System.out.println("    > Modo demo ativo, mas naturezas ja existem. Mantendo...");
                return;
            }
            System.out.println("    > Criando grupos e naturezas de ocorrencia...");
            criarGruposENaturezas();
            System.out.println("    > Grupos e naturezas criados com sucesso!");
        } else {
            System.out.println("    > Naturezas ja existem, pulando...");
        }
    }

    private void criarGruposENaturezas() {
        // Grupo A - Contra a Pessoa e a Vida
        GrupoNatureza grupoA = criarGrupo("A", "Contra a Pessoa e a Vida", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoA, "A01", "Homicidio Culposo");
        criarNatureza(grupoA, "A02", "Homicidio Doloso");
        criarNatureza(grupoA, "A03", "Homicidio Tentativa");
        criarNatureza(grupoA, "A04", "Aborto");
        criarNatureza(grupoA, "A05", "Agressao");
        criarNatureza(grupoA, "A06", "Infanticidio");
        criarNatureza(grupoA, "A07", "Periclitacao de Vida");
        criarNatureza(grupoA, "A08", "Abandono");
        criarNatureza(grupoA, "A09", "Omissao de Socorro");
        criarNatureza(grupoA, "A10", "Ameaca");
        criarNatureza(grupoA, "A11", "Sequestro e Carcere Privado");
        criarNatureza(grupoA, "A12", "Violacao de Domicilio");
        criarNatureza(grupoA, "A13", "Maus-Tratos a Pessoa");
        criarNatureza(grupoA, "A14", "Rixa");
        criarNatureza(grupoA, "A15", "Calunia");
        criarNatureza(grupoA, "A16", "Difamacao");
        criarNatureza(grupoA, "A17", "Injuria");
        criarNatureza(grupoA, "A18", "Constrangimento Ilegal");
        criarNatureza(grupoA, "A19", "Racismo");
        criarNatureza(grupoA, "A20", "Pedido de Socorro");
        criarNatureza(grupoA, "A21", "Encontro de Cadaver");
        criarNatureza(grupoA, "A22", "Suicidio");
        criarNatureza(grupoA, "A23", "Tentativa de Suicidio");
        criarNatureza(grupoA, "A24", "Afogamento em Curso");
        criarNatureza(grupoA, "A25", "Tortura");
        criarNatureza(grupoA, "A26", "Abandono Material");
        criarNatureza(grupoA, "A27", "Abandono Intelectual");
        criarNatureza(grupoA, "A28", "Entrega de Filho Menor a Pessoa Inidonea");
        criarNatureza(grupoA, "A29", "Subtracao de Incapaz");
        criarNatureza(grupoA, "A30", "Lesao Corporal");
        criarNatureza(grupoA, "A31", "Menor Desacompanhado");
        criarNatureza(grupoA, "A32", "Condutas Discriminatorias");
        criarNatureza(grupoA, "A98", "Violencia Domestica");
        criarNatureza(grupoA, "A99", "Violencia Domestica - App SOS Mulher");

        // Grupo B - Contra o Patrimonio
        GrupoNatureza grupoB = criarGrupo("B", "Contra o Patrimonio", "#C2410C", "#FFF7ED");
        criarNatureza(grupoB, "B01", "Furto");
        criarNatureza(grupoB, "B02", "Furto Tentativa");
        criarNatureza(grupoB, "B03", "Roubo Tentativa");
        criarNatureza(grupoB, "B04", "Roubo");
        criarNatureza(grupoB, "B05", "Extorsao");
        criarNatureza(grupoB, "B06", "Posse / Invasao de Propriedade");
        criarNatureza(grupoB, "B07", "Dano Material");
        criarNatureza(grupoB, "B08", "Apropriacao Indebita");
        criarNatureza(grupoB, "B09", "Estelionato / Fraude");
        criarNatureza(grupoB, "B10", "Receptacao");
        criarNatureza(grupoB, "B11", "Latrocinio");
        criarNatureza(grupoB, "B12", "Alarme Disparado");

        // Grupo C - Contra a Tranquilidade e os Mortos
        GrupoNatureza grupoC = criarGrupo("C", "Contra a Tranquilidade e os Mortos", "#A16207", "#FEFCE8");
        criarNatureza(grupoC, "C01", "Perturbacao do Sossego");
        criarNatureza(grupoC, "C02", "Conduta Inconveniente");
        criarNatureza(grupoC, "C03", "Embriaguez");
        criarNatureza(grupoC, "C04", "Desinteligencia");
        criarNatureza(grupoC, "C05", "Averiguacao de Atitude Suspeita");
        criarNatureza(grupoC, "C06", "Perturbacao de Cerimonia Funeraria");
        criarNatureza(grupoC, "C07", "Violacao de Sepultura");
        criarNatureza(grupoC, "C08", "Destruicao/Subtracao/Ocultacao de Cadaver");
        criarNatureza(grupoC, "C09", "Vilipendio de Cadaver");
        criarNatureza(grupoC, "C99", "Pancadao / Funk / Esquenta");

        // Grupo D - Contra os Costumes
        GrupoNatureza grupoD = criarGrupo("D", "Contra os Costumes", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoD, "D01", "Estupro");
        criarNatureza(grupoD, "D02", "Estupro Tentativa");
        criarNatureza(grupoD, "D03", "Ato Obsceno");
        criarNatureza(grupoD, "D04", "Escrita ou Objeto Obsceno");
        criarNatureza(grupoD, "D06", "Corrupcao de Menores");
        criarNatureza(grupoD, "D07", "Rapto");
        criarNatureza(grupoD, "D08", "Exploracao do Lenocinio");
        criarNatureza(grupoD, "D09", "Jogos de Azar");
        criarNatureza(grupoD, "D10", "Vadiagem");
        criarNatureza(grupoD, "D11", "Mendicancia");
        criarNatureza(grupoD, "D13", "Importunacao Ofensiva ao Pudor");

        // Grupo E - Contra a Administracao Publica
        GrupoNatureza grupoE = criarGrupo("E", "Contra a Administracao Publica", "#5C6678", "#F0F2F5");
        criarNatureza(grupoE, "E01", "Peculato");
        criarNatureza(grupoE, "E02", "Concussao");
        criarNatureza(grupoE, "E03", "Corrupcao");
        criarNatureza(grupoE, "E04", "Prevaricacao");
        criarNatureza(grupoE, "E05", "Violencia Arbitraria");
        criarNatureza(grupoE, "E06", "Usurpacao de Funcao Publica");
        criarNatureza(grupoE, "E07", "Apoio");
        criarNatureza(grupoE, "E08", "Desobediencia");
        criarNatureza(grupoE, "E09", "Desacato");
        criarNatureza(grupoE, "E10", "Contrabando / Descaminho");
        criarNatureza(grupoE, "E11", "Abuso de Autoridade");
        criarNatureza(grupoE, "E13", "Resistencia");
        criarNatureza(grupoE, "E14", "NUMEC - Nucleo de Mediacao Comunitaria");
        criarNatureza(grupoE, "E99", "Policial em Perigo");

        // Grupo F - Com Entorpecentes
        GrupoNatureza grupoF = criarGrupo("F", "Com Entorpecentes", "#7C3AED", "#F5F3FF");
        criarNatureza(grupoF, "F01", "Ocorrencia com Entorpecente");
        criarNatureza(grupoF, "F02", "Uso de Entorpecentes");

        // Grupo G - Com Presos
        GrupoNatureza grupoG = criarGrupo("G", "Com Presos", "#5C6678", "#F0F2F5");
        criarNatureza(grupoG, "G01", "Ocorrencia com Preso");
        criarNatureza(grupoG, "G02", "Comunicacao Falsa de Crime / Trote");
        criarNatureza(grupoG, "G03", "Escolta / Transporte / Guarda de Presos");
        criarNatureza(grupoG, "G04", "Descumprimento de Medida Cautelar");
        criarNatureza(grupoG, "G05", "Captura de Procurado");

        // Grupo H - Contra a Organizacao do Trabalho
        GrupoNatureza grupoH = criarGrupo("H", "Contra a Organizacao do Trabalho", "#A16207", "#FEFCE8");
        criarNatureza(grupoH, "H01", "Greve");
        criarNatureza(grupoH, "H02", "Piquete");
        criarNatureza(grupoH, "H03", "Tumulto");
        criarNatureza(grupoH, "H04", "Passeata");
        criarNatureza(grupoH, "H05", "Saque / Arrastao");
        criarNatureza(grupoH, "H06", "Manifestacao Publica");

        // Grupo I - Contra o Meio Ambiente
        GrupoNatureza grupoI = criarGrupo("I", "Contra o Meio Ambiente", "#15803D", "#F0FDF4");
        criarNatureza(grupoI, "I01", "Degradacao Ambiental");
        criarNatureza(grupoI, "I02", "Ocorrencia Ambiental GCM");
        criarNatureza(grupoI, "I03", "Outras Ocorrencias Ambientais");
        criarNatureza(grupoI, "I04", "Outras Atividades Ambientais");
        criarNatureza(grupoI, "I05", "Vistoria Ambiental");
        criarNatureza(grupoI, "I06", "Descarte Irregular");
        criarNatureza(grupoI, "I99", "Outras Ocorrencias Ambientais GCM");

        // Grupo J - Contra a Incolumidade, Paz e Fe Publica
        GrupoNatureza grupoJ = criarGrupo("J", "Contra a Incolumidade, Paz e Fe Publica", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoJ, "J01", "Exercicio Ilegal de Profissao");
        criarNatureza(grupoJ, "J02", "Envenenamento de Agua Potavel");
        criarNatureza(grupoJ, "J03", "Detencao de Suspeito");
        criarNatureza(grupoJ, "J04", "Subversao / Terrorismo");
        criarNatureza(grupoJ, "J05", "Crime Contra a Economia Popular");
        criarNatureza(grupoJ, "J06", "Falsa Identidade");
        criarNatureza(grupoJ, "J07", "Uso de Documento Falso");
        criarNatureza(grupoJ, "J08", "Falsidade Ideologica");
        criarNatureza(grupoJ, "J09", "Arma de Fogo");
        criarNatureza(grupoJ, "J10", "Ocorrencia de Falsificacao");
        criarNatureza(grupoJ, "J11", "Associacao Criminosa");
        criarNatureza(grupoJ, "J12", "Soltura de Baloes / Fogos");

        // Grupo K - Com Caes (Canil)
        GrupoNatureza grupoK = criarGrupo("K", "Com Caes - Canil", "#1D4ED8", "#EFF6FF");
        criarNatureza(grupoK, "K01", "Patrulhamento com Caes");
        criarNatureza(grupoK, "K02", "Posto Fixo com Caes");
        criarNatureza(grupoK, "K03", "Treinamento de Caes");
        criarNatureza(grupoK, "K05", "Averiguacao de Atitude Suspeita com Caes");
        criarNatureza(grupoK, "K11", "Busca de Armas e Entorpecentes com Caes");
        criarNatureza(grupoK, "K99", "Outras Ocorrencias com Caes");

        // Grupo L - Transito
        GrupoNatureza grupoL = criarGrupo("L", "Transito", "#C2410C", "#FFF7ED");
        criarNatureza(grupoL, "L01", "Veiculo");
        criarNatureza(grupoL, "L02", "Estacionamento Irregular");
        criarNatureza(grupoL, "L03", "Direcao de Veiculo");
        criarNatureza(grupoL, "L04", "Congestionamento");
        criarNatureza(grupoL, "L05", "Infracoes e Crimes de Transito");
        criarNatureza(grupoL, "L06", "Interdicao de Via Publica");
        criarNatureza(grupoL, "L07", "Atropelamento");
        criarNatureza(grupoL, "L08", "Sinistro de Transito c/ Vitima");
        criarNatureza(grupoL, "L09", "Sinistro de Transito s/ Vitima");
        criarNatureza(grupoL, "L10", "Sinistro de Transito com PM");
        criarNatureza(grupoL, "L12", "Sinistro de Transito com Moto");
        criarNatureza(grupoL, "L13", "Racha");
        criarNatureza(grupoL, "L14", "Remocao de Barricada");
        criarNatureza(grupoL, "L15", "Desobstrucao de Via Publica");
        criarNatureza(grupoL, "L16", "Ordenamento de Transito");

        // Grupo M - De Auxilio ao Publico
        GrupoNatureza grupoM = criarGrupo("M", "De Auxilio ao Publico", "#15803D", "#F0FDF4");
        criarNatureza(grupoM, "M01", "Ocorrencia com Pessoa");
        criarNatureza(grupoM, "M02", "Choque Eletrico");
        criarNatureza(grupoM, "M03", "Mergulho / Salto na Agua Causa Trauma");
        criarNatureza(grupoM, "M04", "Inseto Agressivo");
        criarNatureza(grupoM, "M05", "Overdose");
        criarNatureza(grupoM, "M06", "Ingestao / Injecao / Inalacao de Substancia");
        criarNatureza(grupoM, "M07", "Intoxicacao por Exposicao a Gases");
        criarNatureza(grupoM, "M08", "Lesao por Exposicao a PP (Exc. Explosao/Fogo)");
        criarNatureza(grupoM, "M09", "Queimadura Outros");
        criarNatureza(grupoM, "M10", "Desmoronamento");
        criarNatureza(grupoM, "M11", "Auxilio a Gestante");
        criarNatureza(grupoM, "M12", "Desaparecimento de Pessoa");
        criarNatureza(grupoM, "M13", "Orientacao ao Municipe");
        criarNatureza(grupoM, "M14", "Mal Subito");
        criarNatureza(grupoM, "M15", "Queda de Pessoa");
        criarNatureza(grupoM, "M16", "Queimadura");
        criarNatureza(grupoM, "M18", "Outras Ocorrencias com Patrimonio");
        criarNatureza(grupoM, "M19", "Pessoa em Local de Risco");
        criarNatureza(grupoM, "M21", "Emergencia Cardiaca");
        criarNatureza(grupoM, "M22", "Emergencia Clinica");
        criarNatureza(grupoM, "M23", "Ocorrencia Policial Envolvendo Coronavirus");
        criarNatureza(grupoM, "M24", "Abordagem de Individuo");
        criarNatureza(grupoM, "M25", "Documento Encontrado");

        // Grupo N - Incendio e Salvamento
        GrupoNatureza grupoN = criarGrupo("N", "Incendio e Salvamento", "#B91C1C", "#FEF2F2");
        criarNatureza(grupoN, "N01", "Incendio");
        criarNatureza(grupoN, "N02", "Explosao");
        criarNatureza(grupoN, "N03", "Superaquecimento de Equipamento");
        criarNatureza(grupoN, "N04", "Vazamento");
        criarNatureza(grupoN, "N06", "Ocorrencia com Arvore");
        criarNatureza(grupoN, "N08", "Acidente com Meio de Transporte");
        criarNatureza(grupoN, "N10", "Desmoronamento");
        criarNatureza(grupoN, "N12", "Animal Agressivo");
        criarNatureza(grupoN, "N13", "Ocorrencia com Objeto");
        criarNatureza(grupoN, "N14", "Inundacao / Enchente");
        criarNatureza(grupoN, "N15", "Queda");
        criarNatureza(grupoN, "N16", "Embarcacao de Risco");
        criarNatureza(grupoN, "N17", "Ocorrencia de Produto Quimico");
        criarNatureza(grupoN, "N21", "Queda de Arvore");
        criarNatureza(grupoN, "N22", "Risco Iminente de Explosao");
        criarNatureza(grupoN, "N23", "Situacao de Risco / Vazamento de GLP");
        criarNatureza(grupoN, "N25", "Vistoria Tecnica Operacional");
        criarNatureza(grupoN, "N26", "Animal em Risco");
        criarNatureza(grupoN, "N28", "Animal Ferido");
        criarNatureza(grupoN, "N29", "Trinca / Rachadura");
        criarNatureza(grupoN, "N30", "Atividade Educativa de Bombeiro");
        criarNatureza(grupoN, "N31", "Ocorrencia Bombeiro Envolvendo Coronavirus");

        // Grupo T - Ocorrencia de Teste
        GrupoNatureza grupoT = criarGrupo("T", "Ocorrencia de Teste", "#8B95A5", "#F8F9FB");
        criarNatureza(grupoT, "T01", "Ocorrencia de Teste");

        // Grupo Z - Ocorrencias Nao Cadastradas
        GrupoNatureza grupoZ = criarGrupo("Z", "Ocorrencias Nao Cadastradas", "#1D4ED8", "#EFF6FF");
        criarNatureza(grupoZ, "Z01", "Em Via Publica, Calcada ou Praca");
        criarNatureza(grupoZ, "Z02", "Em Imovel Privado");
        criarNatureza(grupoZ, "Z03", "Em Imovel Publico");
        criarNatureza(grupoZ, "Z04", "Em Equipamento de Concessao de Servico Publico");
        criarNatureza(grupoZ, "Z05", "No Meio Ambiente");
        criarNatureza(grupoZ, "Z06", "Em Escola");
        criarNatureza(grupoZ, "Z07", "Relacionado a Prostituicao");
        criarNatureza(grupoZ, "Z08", "Relacionado a Populacao de Rua");
        criarNatureza(grupoZ, "Z09", "Relacionado a Eventos Nao Autorizados");
        criarNatureza(grupoZ, "Z10", "Relacionado a Atividades Irregulares");
        criarNatureza(grupoZ, "Z11", "Relacionado a Falta de Autorizacao de Funcionamento");
        criarNatureza(grupoZ, "Z12", "Funcionamento sem Autorizacao - COVID-19");
        criarNatureza(grupoZ, "Z13", "Registro de Evidencia Digital");
        criarNatureza(grupoZ, "Z14", "Apoio Fiscalizacao Comercio Quarentena");
        criarNatureza(grupoZ, "Z15", "Patrulhamento Preventivo");
        criarNatureza(grupoZ, "Z16", "Patrulhamento POP Livre");
        criarNatureza(grupoZ, "Z18", "Patrulhamento Comando");
        criarNatureza(grupoZ, "Z19", "RDO - Rondas Disciplinares Ostensivas");
        criarNatureza(grupoZ, "Z20", "Manutencao de Equipamento");
        criarNatureza(grupoZ, "Z21", "Averiguacao Preventiva em Imovel Publico");
        criarNatureza(grupoZ, "Z99", "Ocorrencia Nao Cadastrada");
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
