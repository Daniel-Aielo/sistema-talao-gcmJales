package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.BancoHorasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BancoHorasServiceTest {

    @Mock
    private BancoHorasRepository bancoHorasRepository;

    @InjectMocks
    private BancoHorasService bancoHorasService;

    private Gcm gcmSolicitante;
    private Gcm gcmSubstituto;
    private TrocaPlantao troca;
    private Escala escala;

    @BeforeEach
    void setUp() {
        gcmSolicitante = new Gcm();
        gcmSolicitante.setId(1L);
        gcmSolicitante.setNome("GCM Solicitante");
        gcmSolicitante.setMatricula("1001");

        gcmSubstituto = new Gcm();
        gcmSubstituto.setId(2L);
        gcmSubstituto.setNome("GCM Substituto");
        gcmSubstituto.setMatricula("1002");

        Turno turno = new Turno();
        turno.setId(1L);
        turno.setNome("Alfa");

        escala = new Escala();
        escala.setId(1L);
        escala.setMes(2);
        escala.setAno(2026);
        escala.setTurno(turno);

        troca = new TrocaPlantao();
        troca.setId(1L);
        troca.setEscala(escala);
        troca.setSolicitante(gcmSolicitante);
        troca.setSubstituto(gcmSubstituto);
        troca.setData(LocalDate.of(2026, 2, 15));
        troca.setStatus(StatusTroca.APROVADA);
    }

    @Test
    void deveRegistrarDebitoParaTrocaDataUnica() {
        // Given
        when(bancoHorasRepository.existsByTrocaOrigem(troca)).thenReturn(false);
        when(bancoHorasRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        // When
        List<BancoHoras> registros = bancoHorasService.registrarDebitoTroca(troca);

        // Then
        assertEquals(1, registros.size());
        BancoHoras bh = registros.get(0);
        assertEquals(gcmSolicitante, bh.getDevedor());
        assertEquals(gcmSubstituto, bh.getCredor());
        assertEquals(LocalDate.of(2026, 2, 15), bh.getDataPlantao());
        assertEquals(1, bh.getQuantidade());
        assertEquals(StatusBancoHoras.PENDENTE, bh.getStatus());
        assertEquals(troca, bh.getTrocaOrigem());

        verify(bancoHorasRepository).saveAll(anyList());
    }

    @Test
    void deveRegistrarDebitoParaTrocaMultiplasDatas() {
        // Given
        TrocaPlantaoItem item1 = new TrocaPlantaoItem(troca, LocalDate.of(2026, 2, 15));
        item1.setStatus(StatusTrocaItem.EFETIVADO);

        TrocaPlantaoItem item2 = new TrocaPlantaoItem(troca, LocalDate.of(2026, 2, 17));
        item2.setStatus(StatusTrocaItem.EFETIVADO);

        TrocaPlantaoItem item3 = new TrocaPlantaoItem(troca, LocalDate.of(2026, 2, 19));
        item3.setStatus(StatusTrocaItem.FALHOU); // Este nao deve gerar debito

        troca.getItens().add(item1);
        troca.getItens().add(item2);
        troca.getItens().add(item3);

        when(bancoHorasRepository.existsByTrocaOrigem(troca)).thenReturn(false);
        when(bancoHorasRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        // When
        List<BancoHoras> registros = bancoHorasService.registrarDebitoTroca(troca);

        // Then
        assertEquals(2, registros.size()); // Apenas os EFETIVADO

        verify(bancoHorasRepository).saveAll(anyList());
    }

    @Test
    void naoDeveRegistrarDebitoDuplicado() {
        // Given
        when(bancoHorasRepository.existsByTrocaOrigem(troca)).thenReturn(true);
        List<BancoHoras> existentes = Arrays.asList(new BancoHoras());
        when(bancoHorasRepository.findByTrocaOrigem(troca)).thenReturn(existentes);

        // When
        List<BancoHoras> registros = bancoHorasService.registrarDebitoTroca(troca);

        // Then
        assertEquals(1, registros.size());
        verify(bancoHorasRepository, never()).saveAll(anyList());
    }

    @Test
    void deveCompensarDebitoAutomaticamente() {
        // Given - Substituto deve ao solicitante (troca inversa)
        BancoHoras debitoPendente = new BancoHoras();
        debitoPendente.setId(10L);
        debitoPendente.setDevedor(gcmSubstituto); // Substituto devia ao solicitante
        debitoPendente.setCredor(gcmSolicitante);
        debitoPendente.setQuantidade(1);
        debitoPendente.setStatus(StatusBancoHoras.PENDENTE);

        when(bancoHorasRepository.findDebitosPendentesEntre(gcmSubstituto, gcmSolicitante))
            .thenReturn(Arrays.asList(debitoPendente));
        when(bancoHorasRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        // When
        int diasCompensados = bancoHorasService.tentarCompensarAutomaticamente(troca);

        // Then
        assertEquals(1, diasCompensados);
        assertEquals(StatusBancoHoras.COMPENSADO, debitoPendente.getStatus());
        assertEquals(troca, debitoPendente.getTrocaCompensacao());
        assertNotNull(debitoPendente.getDataCompensacao());
    }

    @Test
    void deveCalcularSaldoCorretamente() {
        // Given
        when(bancoHorasRepository.countCreditosPendentes(gcmSolicitante)).thenReturn(3);
        when(bancoHorasRepository.countDebitosPendentes(gcmSolicitante)).thenReturn(1);

        // When
        int saldo = bancoHorasService.calcularSaldo(gcmSolicitante);

        // Then
        assertEquals(2, saldo); // 3 creditos - 1 debito = 2
    }

    @Test
    void deveRetornarSaldoResumido() {
        // Given
        when(bancoHorasRepository.countCreditosPendentes(gcmSolicitante)).thenReturn(2);
        when(bancoHorasRepository.countDebitosPendentes(gcmSolicitante)).thenReturn(1);
        when(bancoHorasRepository.findDevedores(gcmSolicitante)).thenReturn(Arrays.asList(gcmSubstituto));
        when(bancoHorasRepository.findCredores(gcmSolicitante)).thenReturn(new ArrayList<>());

        // When
        Map<String, Object> resumo = bancoHorasService.getSaldoResumido(gcmSolicitante);

        // Then
        assertEquals(2, resumo.get("creditos"));
        assertEquals(1, resumo.get("debitos"));
        assertEquals(1, resumo.get("saldo"));
        assertNotNull(resumo.get("devedores"));
    }

    @Test
    void deveSugerirSubstitutosQueDevem() {
        // Given
        when(bancoHorasRepository.findDevedores(gcmSolicitante)).thenReturn(Arrays.asList(gcmSubstituto));
        when(bancoHorasRepository.countDebitoEntre(gcmSubstituto, gcmSolicitante)).thenReturn(2);

        // When
        List<BancoHorasService.SugestaoTroca> sugestoes = bancoHorasService.sugerirSubstitutos(gcmSolicitante);

        // Then
        assertEquals(1, sugestoes.size());
        assertEquals(gcmSubstituto, sugestoes.get(0).getGcm());
        assertEquals(2, sugestoes.get(0).getDiasDevidos());
    }

    @Test
    void deveCompensarManualmente() {
        // Given
        BancoHoras bh = new BancoHoras();
        bh.setId(1L);
        bh.setStatus(StatusBancoHoras.PENDENTE);

        when(bancoHorasRepository.findById(1L)).thenReturn(Optional.of(bh));
        when(bancoHorasRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        bancoHorasService.compensarManualmente(1L, "Compensacao manual");

        // Then
        assertEquals(StatusBancoHoras.COMPENSADO, bh.getStatus());
        assertNotNull(bh.getDataCompensacao());
        assertEquals("Compensacao manual", bh.getObservacao());
    }

    @Test
    void deveLancarExcecaoAoCompensarJaCompensado() {
        // Given
        BancoHoras bh = new BancoHoras();
        bh.setId(1L);
        bh.setStatus(StatusBancoHoras.COMPENSADO);

        when(bancoHorasRepository.findById(1L)).thenReturn(Optional.of(bh));

        // When/Then
        assertThrows(RuntimeException.class, () -> {
            bancoHorasService.compensarManualmente(1L, "Tentativa");
        });
    }

    @Test
    void deveCancelarDebito() {
        // Given
        BancoHoras bh = new BancoHoras();
        bh.setId(1L);
        bh.setStatus(StatusBancoHoras.PENDENTE);

        when(bancoHorasRepository.findById(1L)).thenReturn(Optional.of(bh));
        when(bancoHorasRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        bancoHorasService.cancelar(1L, "Troca cancelada");

        // Then
        assertEquals(StatusBancoHoras.CANCELADO, bh.getStatus());
        assertEquals("Troca cancelada", bh.getObservacao());
    }

    @Test
    void deveRetornarHistorico() {
        // Given
        BancoHoras bh1 = new BancoHoras();
        BancoHoras bh2 = new BancoHoras();
        when(bancoHorasRepository.findHistoricoByGcm(gcmSolicitante)).thenReturn(Arrays.asList(bh1, bh2));

        // When
        List<BancoHoras> historico = bancoHorasService.getHistorico(gcmSolicitante);

        // Then
        assertEquals(2, historico.size());
    }
}
