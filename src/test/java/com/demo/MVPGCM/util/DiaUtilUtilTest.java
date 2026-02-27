package com.demo.MVPGCM.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DiaUtilUtil - Testes")
class DiaUtilUtilTest {

    @Nested
    @DisplayName("isDiaUtil")
    class IsDiaUtilTest {

        @Test
        @DisplayName("Segunda a sexta sao dias uteis")
        void diasUteisSemana() {
            // Segunda
            assertTrue(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 8)));
            // Terca
            assertTrue(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 9)));
            // Quarta
            assertTrue(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 10)));
            // Quinta
            assertTrue(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 11)));
            // Sexta
            assertTrue(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 12)));
        }

        @Test
        @DisplayName("Sabado e domingo nao sao dias uteis")
        void fimDeSemana() {
            // Sabado
            assertFalse(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 6)));
            // Domingo
            assertFalse(DiaUtilUtil.isDiaUtil(LocalDate.of(2024, 1, 7)));
        }

        @Test
        @DisplayName("Null retorna false")
        void dataNull() {
            assertFalse(DiaUtilUtil.isDiaUtil(null));
        }
    }

    @Nested
    @DisplayName("diasUteisEntre")
    class DiasUteisEntreTest {

        @Test
        @DisplayName("Sexta para segunda = 1 dia util")
        void sextaParaSegunda() {
            LocalDate sexta = LocalDate.of(2024, 1, 5);   // Sexta
            LocalDate segunda = LocalDate.of(2024, 1, 8); // Segunda

            assertEquals(1, DiaUtilUtil.diasUteisEntre(sexta, segunda));
        }

        @Test
        @DisplayName("Segunda para sexta = 4 dias uteis")
        void segundaParaSexta() {
            LocalDate segunda = LocalDate.of(2024, 1, 8);  // Segunda
            LocalDate sexta = LocalDate.of(2024, 1, 12);   // Sexta

            assertEquals(4, DiaUtilUtil.diasUteisEntre(segunda, sexta));
        }

        @Test
        @DisplayName("Segunda para segunda seguinte = 5 dias uteis")
        void segundaParaProximaSegunda() {
            LocalDate segunda1 = LocalDate.of(2024, 1, 8);  // Segunda
            LocalDate segunda2 = LocalDate.of(2024, 1, 15); // Segunda seguinte

            assertEquals(5, DiaUtilUtil.diasUteisEntre(segunda1, segunda2));
        }

        @Test
        @DisplayName("Quinta para proxima quarta = 5 dias uteis")
        void quintaParaQuarta() {
            LocalDate quinta = LocalDate.of(2024, 1, 11);  // Quinta
            LocalDate quarta = LocalDate.of(2024, 1, 17);  // Quarta seguinte

            assertEquals(4, DiaUtilUtil.diasUteisEntre(quinta, quarta));
        }

        @Test
        @DisplayName("Mesmo dia = 0 dias uteis")
        void mesmoDia() {
            LocalDate data = LocalDate.of(2024, 1, 10);

            assertEquals(0, DiaUtilUtil.diasUteisEntre(data, data));
        }

        @Test
        @DisplayName("Fim antes do inicio = 0 dias uteis")
        void ordemInvertida() {
            LocalDate inicio = LocalDate.of(2024, 1, 12);
            LocalDate fim = LocalDate.of(2024, 1, 8);

            assertEquals(0, DiaUtilUtil.diasUteisEntre(inicio, fim));
        }

        @Test
        @DisplayName("Datas null = 0 dias uteis")
        void datasNull() {
            assertEquals(0, DiaUtilUtil.diasUteisEntre(null, LocalDate.now()));
            assertEquals(0, DiaUtilUtil.diasUteisEntre(LocalDate.now(), null));
            assertEquals(0, DiaUtilUtil.diasUteisEntre(null, null));
        }

        @Test
        @DisplayName("Sabado para domingo = 0 dias uteis")
        void sabadoParaDomingo() {
            LocalDate sabado = LocalDate.of(2024, 1, 6);
            LocalDate domingo = LocalDate.of(2024, 1, 7);

            assertEquals(0, DiaUtilUtil.diasUteisEntre(sabado, domingo));
        }
    }

    @Nested
    @DisplayName("adicionarDiasUteis")
    class AdicionarDiasUteisTest {

        @Test
        @DisplayName("Sexta + 1 dia util = segunda")
        void sextaMais1() {
            LocalDate sexta = LocalDate.of(2024, 1, 5);
            LocalDate resultado = DiaUtilUtil.adicionarDiasUteis(sexta, 1);

            assertEquals(DayOfWeek.MONDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 8), resultado);
        }

        @Test
        @DisplayName("Sexta + 2 dias uteis = terca")
        void sextaMais2() {
            LocalDate sexta = LocalDate.of(2024, 1, 5);
            LocalDate resultado = DiaUtilUtil.adicionarDiasUteis(sexta, 2);

            assertEquals(DayOfWeek.TUESDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 9), resultado);
        }

        @Test
        @DisplayName("Sabado + 1 dia util = segunda")
        void sabadoMais1() {
            LocalDate sabado = LocalDate.of(2024, 1, 6);
            LocalDate resultado = DiaUtilUtil.adicionarDiasUteis(sabado, 1);

            assertEquals(DayOfWeek.MONDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 8), resultado);
        }

        @Test
        @DisplayName("Segunda + 5 dias uteis = segunda seguinte")
        void segundaMais5() {
            LocalDate segunda = LocalDate.of(2024, 1, 8);
            LocalDate resultado = DiaUtilUtil.adicionarDiasUteis(segunda, 5);

            assertEquals(DayOfWeek.MONDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 15), resultado);
        }

        @Test
        @DisplayName("0 dias uteis = mesma data")
        void zeroDias() {
            LocalDate data = LocalDate.of(2024, 1, 10);
            LocalDate resultado = DiaUtilUtil.adicionarDiasUteis(data, 0);

            assertEquals(data, resultado);
        }

        @Test
        @DisplayName("Null retorna null")
        void dataNull() {
            assertNull(DiaUtilUtil.adicionarDiasUteis(null, 3));
        }
    }

    @Nested
    @DisplayName("proximoDiaUtil")
    class ProximoDiaUtilTest {

        @Test
        @DisplayName("Segunda retorna mesma data")
        void segundaRetornaSegunda() {
            LocalDate segunda = LocalDate.of(2024, 1, 8);
            assertEquals(segunda, DiaUtilUtil.proximoDiaUtil(segunda));
        }

        @Test
        @DisplayName("Sabado retorna segunda")
        void sabadoRetornaSegunda() {
            LocalDate sabado = LocalDate.of(2024, 1, 6);
            LocalDate resultado = DiaUtilUtil.proximoDiaUtil(sabado);

            assertEquals(DayOfWeek.MONDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 8), resultado);
        }

        @Test
        @DisplayName("Domingo retorna segunda")
        void domingoRetornaSegunda() {
            LocalDate domingo = LocalDate.of(2024, 1, 7);
            LocalDate resultado = DiaUtilUtil.proximoDiaUtil(domingo);

            assertEquals(DayOfWeek.MONDAY, resultado.getDayOfWeek());
            assertEquals(LocalDate.of(2024, 1, 8), resultado);
        }

        @Test
        @DisplayName("Null retorna null")
        void nullRetornaNull() {
            assertNull(DiaUtilUtil.proximoDiaUtil(null));
        }
    }

    @Nested
    @DisplayName("temAntecedenciaSuficiente")
    class TemAntecedenciaSuficienteTest {

        @Test
        @DisplayName("3 dias uteis de antecedencia com minimo 3 = true")
        void antecedenciaExata() {
            LocalDate hoje = LocalDate.of(2024, 1, 8);  // Segunda
            LocalDate evento = LocalDate.of(2024, 1, 11); // Quinta (3 dias uteis depois)

            assertTrue(DiaUtilUtil.temAntecedenciaSuficiente(hoje, evento, 3));
        }

        @Test
        @DisplayName("2 dias uteis de antecedencia com minimo 3 = false")
        void antecedenciaInsuficiente() {
            LocalDate hoje = LocalDate.of(2024, 1, 8);  // Segunda
            LocalDate evento = LocalDate.of(2024, 1, 10); // Quarta (2 dias uteis depois)

            assertFalse(DiaUtilUtil.temAntecedenciaSuficiente(hoje, evento, 3));
        }

        @Test
        @DisplayName("5 dias uteis de antecedencia com minimo 3 = true")
        void antecedenciaSobra() {
            LocalDate hoje = LocalDate.of(2024, 1, 8);  // Segunda
            LocalDate evento = LocalDate.of(2024, 1, 15); // Segunda seguinte (5 dias uteis)

            assertTrue(DiaUtilUtil.temAntecedenciaSuficiente(hoje, evento, 3));
        }

        @Test
        @DisplayName("Sexta para segunda seguinte com minimo 3 = false (so 1 dia util)")
        void sextaParaSegundaInsuficiente() {
            LocalDate sexta = LocalDate.of(2024, 1, 5);   // Sexta
            LocalDate segunda = LocalDate.of(2024, 1, 8); // Segunda (apenas 1 dia util)

            assertFalse(DiaUtilUtil.temAntecedenciaSuficiente(sexta, segunda, 3));
        }
    }

    @Nested
    @DisplayName("calcularDataLimite")
    class CalcularDataLimiteTest {

        @Test
        @DisplayName("Alias para adicionarDiasUteis funciona")
        void aliasCorreto() {
            LocalDate inicio = LocalDate.of(2024, 1, 8);
            int diasUteis = 2;

            LocalDate esperado = DiaUtilUtil.adicionarDiasUteis(inicio, diasUteis);
            LocalDate resultado = DiaUtilUtil.calcularDataLimite(inicio, diasUteis);

            assertEquals(esperado, resultado);
        }
    }
}
