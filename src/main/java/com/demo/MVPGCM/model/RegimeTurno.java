package com.demo.MVPGCM.model;

public enum RegimeTurno {
    REGIME_12X36("12x36", "Trabalha 12h, folga 36h", "info", 1, 1),
    REGIME_24X72("24x72", "Trabalha 24h, folga 72h", "primary", 1, 3),
    ADMINISTRATIVO("Administrativo", "Horario comercial", "secondary", 5, 2),
    PLANTAO("Plantao", "Escala especial", "warning", 1, 1);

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
