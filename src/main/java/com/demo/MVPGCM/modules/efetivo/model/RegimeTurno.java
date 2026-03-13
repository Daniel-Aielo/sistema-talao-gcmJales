package com.demo.MVPGCM.modules.efetivo.model;

/**
 * Regimes de trabalho comuns para Guardas Civis Municipais no Brasil.
 * Baseado na CLT, acordos coletivos e práticas das GCMs brasileiras.
 */
public enum RegimeTurno {
    // Escalas de 12 horas (mais comuns)
    REGIME_12X36("12x36", "12h trabalho, 36h folga", "info", 1, 1),
    REGIME_12X24("12x24", "12h trabalho, 24h folga", "info", 1, 1),
    REGIME_12X48("12x48", "12h trabalho, 48h folga", "info", 1, 2),

    // Escalas de 24 horas
    REGIME_24X48("24x48", "24h trabalho, 48h folga", "primary", 1, 2),
    REGIME_24X72("24x72", "24h trabalho, 72h folga", "primary", 1, 3),

    // Escalas semanais
    REGIME_5X1("5x1", "5 dias trabalho, 1 folga", "warning", 5, 1),
    REGIME_5X2("5x2", "Segunda a sexta", "secondary", 5, 2),
    REGIME_6X1("6x1", "6 dias trabalho, 1 folga", "warning", 6, 1),
    REGIME_4X2("4x2", "4 dias trabalho, 2 folgas", "success", 4, 2),

    // Administrativo e especiais
    ADMINISTRATIVO("Administrativo", "Horário comercial 8h", "secondary", 5, 2),
    PLANTAO("Plantão Especial", "Escala variável", "danger", 1, 1);

    private final String descricao;
    private final String detalhe;
    private final String badge;
    private final int diasServico;  // Dias consecutivos de servico
    private final int diasFolga;    // Dias consecutivos de folga

    RegimeTurno(String descricao, String detalhe, String badge, int diasServico, int diasFolga) {
        this.descricao = descricao;
        this.detalhe = detalhe;
        this.badge = badge;
        this.diasServico = diasServico;
        this.diasFolga = diasFolga;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getDetalhe() {
        return detalhe;
    }

    public String getBadge() {
        return badge;
    }

    public int getDiasServico() {
        return diasServico;
    }

    public int getDiasFolga() {
        return diasFolga;
    }

    // Retorna o ciclo completo (servico + folga)
    public int getCicloTotal() {
        return diasServico + diasFolga;
    }

    // Verifica se um dia do ciclo e de servico (0-indexed)
    public boolean isDiaServico(int diaNoCliclo) {
        return diaNoCliclo < diasServico;
    }
}
