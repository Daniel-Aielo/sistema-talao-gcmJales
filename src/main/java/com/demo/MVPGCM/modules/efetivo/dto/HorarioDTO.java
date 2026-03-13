package com.demo.MVPGCM.modules.efetivo.dto;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO para representar um horario (Diurno ou Noturno) em um dia.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorarioDTO {

    private String tipo;  // "DIURNO" ou "NOTURNO"

    private Turno turnoAtivo;  // Qual turno trabalha (Alfa, Bravo, etc.)

    @Builder.Default
    private List<Gcm> gcmsEscalados = new ArrayList<>();  // GCMs em servico

    @Builder.Default
    private List<Gcm> gcmsAusentes = new ArrayList<>();   // GCMs em ferias/licenca/falta

    private int minimoAgentes;

    private int totalEscalados;

    private boolean temDeficit;

    private String horarioInicio;  // "06:00"
    private String horarioFim;     // "18:00"

    private Long escalaId;  // ID da escala para link

    // === Metodos utilitarios ===

    public int getDeficit() {
        return Math.max(0, minimoAgentes - totalEscalados);
    }

    public String getCobertura() {
        return totalEscalados + "/" + minimoAgentes;
    }

    public String getCoberturaClasse() {
        if (totalEscalados >= minimoAgentes) {
            return "cobertura-ok";
        } else if (totalEscalados >= minimoAgentes - 1) {
            return "cobertura-alerta";
        }
        return "cobertura-deficit";
    }

    public boolean temAusencias() {
        return gcmsAusentes != null && !gcmsAusentes.isEmpty();
    }

    public int getTotalAusencias() {
        return gcmsAusentes != null ? gcmsAusentes.size() : 0;
    }

    /**
     * Retorna lista de nomes dos GCMs escalados (compacta).
     */
    public List<String> getNomesGcms() {
        if (gcmsEscalados == null) return List.of();
        return gcmsEscalados.stream()
            .map(Gcm::getNome)
            .toList();
    }

    /**
     * Retorna nomes compactos (primeiro e ultimo nome).
     */
    public List<String> getNomesCompactos() {
        if (gcmsEscalados == null) return List.of();
        return gcmsEscalados.stream()
            .map(gcm -> {
                String[] partes = gcm.getNome().split(" ");
                if (partes.length > 1) {
                    return partes[0] + " " + partes[partes.length - 1];
                }
                return gcm.getNome();
            })
            .toList();
    }

    // === Metodos para serialização JSON (evita circular refs) ===

    /**
     * Retorna dados simplificados do turno ativo para JSON.
     */
    public java.util.Map<String, Object> getTurnoAtivoJson() {
        if (turnoAtivo == null) return null;
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", turnoAtivo.getId());
        map.put("nome", turnoAtivo.getNome());
        map.put("cor", turnoAtivo.getCor());
        return map;
    }

    /**
     * Retorna lista simplificada dos GCMs escalados para JSON.
     */
    public List<java.util.Map<String, Object>> getGcmsEscaladosJson() {
        if (gcmsEscalados == null) return List.of();
        return gcmsEscalados.stream()
            .map(gcm -> {
                java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
                map.put("id", gcm.getId());
                map.put("nome", gcm.getNome());
                map.put("posto", gcm.getPosto() != null ? gcm.getPosto().getDescricao() : "");
                return map;
            })
            .toList();
    }
}
