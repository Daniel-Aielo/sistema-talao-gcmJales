package com.demo.MVPGCM.modules.frota.model;

public enum TipoEquipamento {
    RADIO("Rádio Comunicador"),
    GIROFLEX("Giroflex"),
    SIRENE("Sirene"),
    COLETE_BALISTICO("Colete Balístico"),
    EXTINTOR("Extintor"),
    CONE("Cone de Sinalização"),
    TRIANGULO("Triângulo"),
    LANTERNA("Lanterna"),
    MEGAFONE("Megafone"),
    GPS("GPS/Rastreador"),
    CAMERA("Câmera"),
    KIT_PRIMEIROS_SOCORROS("Kit Primeiros Socorros"),
    ALGEMA("Algema"),
    COBERTOR("Cobertor"),
    OUTRO("Outro");

    private final String descricao;

    TipoEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
