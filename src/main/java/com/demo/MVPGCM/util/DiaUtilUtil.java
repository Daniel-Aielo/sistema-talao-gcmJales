package com.demo.MVPGCM.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Utilitario para calculos envolvendo dias uteis.
 * Considera dias uteis: Segunda a Sexta (exclui sabados e domingos).
 *
 * Nota: Feriados podem ser adicionados futuramente atraves de integracao
 * com uma tabela de feriados no banco de dados.
 */
public class DiaUtilUtil {

    /**
     * Calcula quantos dias uteis existem entre duas datas.
     * A contagem NAO inclui a data inicial, mas INCLUI a data final.
     *
     * Exemplo:
     * - Sexta (05/01) para Segunda (08/01) = 1 dia util (so conta a segunda)
     * - Segunda (08/01) para Sexta (12/01) = 4 dias uteis (ter, qua, qui, sex)
     *
     * @param inicio Data inicial (exclusiva)
     * @param fim Data final (inclusiva)
     * @return Quantidade de dias uteis entre as datas
     */
    public static int diasUteisEntre(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            return 0;
        }

        if (inicio.isAfter(fim) || inicio.equals(fim)) {
            return 0;
        }

        int diasUteis = 0;
        LocalDate data = inicio.plusDays(1);

        while (!data.isAfter(fim)) {
            if (isDiaUtil(data)) {
                diasUteis++;
            }
            data = data.plusDays(1);
        }

        return diasUteis;
    }

    /**
     * Adiciona N dias uteis a uma data.
     * Se a data inicial for fim de semana, comeca a contar do proximo dia util.
     *
     * Exemplo:
     * - Sexta + 1 dia util = Segunda
     * - Sexta + 2 dias uteis = Terca
     * - Sabado + 1 dia util = Segunda
     *
     * @param data Data inicial
     * @param diasUteis Quantidade de dias uteis a adicionar
     * @return Data resultante
     */
    public static LocalDate adicionarDiasUteis(LocalDate data, int diasUteis) {
        if (data == null || diasUteis <= 0) {
            return data;
        }

        LocalDate resultado = data;
        int adicionados = 0;

        while (adicionados < diasUteis) {
            resultado = resultado.plusDays(1);
            if (isDiaUtil(resultado)) {
                adicionados++;
            }
        }

        return resultado;
    }

    /**
     * Verifica se uma data e dia util (segunda a sexta).
     *
     * @param data Data a verificar
     * @return true se for dia util, false caso contrario
     */
    public static boolean isDiaUtil(LocalDate data) {
        if (data == null) {
            return false;
        }
        DayOfWeek dia = data.getDayOfWeek();
        return dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY;
    }

    /**
     * Calcula a data limite dada uma data inicial e quantidade de dias uteis.
     * Alias para adicionarDiasUteis, usado para clareza semantica.
     *
     * @param dataInicial Data de referencia
     * @param diasUteis Quantidade de dias uteis de prazo
     * @return Data limite
     */
    public static LocalDate calcularDataLimite(LocalDate dataInicial, int diasUteis) {
        return adicionarDiasUteis(dataInicial, diasUteis);
    }

    /**
     * Retorna o proximo dia util a partir de uma data.
     * Se a data ja for dia util, retorna a propria data.
     *
     * @param data Data de referencia
     * @return Proximo dia util (ou a propria data se ja for util)
     */
    public static LocalDate proximoDiaUtil(LocalDate data) {
        if (data == null) {
            return null;
        }
        LocalDate resultado = data;
        while (!isDiaUtil(resultado)) {
            resultado = resultado.plusDays(1);
        }
        return resultado;
    }

    /**
     * Verifica se a antecedencia em dias uteis e suficiente.
     *
     * @param dataSolicitacao Data da solicitacao
     * @param dataEvento Data do evento
     * @param minimoRequerido Minimo de dias uteis requeridos
     * @return true se a antecedencia for suficiente
     */
    public static boolean temAntecedenciaSuficiente(LocalDate dataSolicitacao,
                                                     LocalDate dataEvento,
                                                     int minimoRequerido) {
        int diasUteis = diasUteisEntre(dataSolicitacao, dataEvento);
        return diasUteis >= minimoRequerido;
    }
}
