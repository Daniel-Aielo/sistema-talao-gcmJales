package com.demo.MVPGCM.modules.efetivo.repository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GcmRepository extends JpaRepository<Gcm, Long> {

    // === BUSCA BASICA ===

    List<Gcm> findByAtivoTrue();

    List<Gcm> findByAtivoTrueOrderByNomeAsc();

    List<Gcm> findAllByOrderByNomeAsc();

    // === BUSCA PAGINADA ===

    Page<Gcm> findByAtivoTrueOrderByNomeAsc(Pageable pageable);

    Page<Gcm> findAllByOrderByNomeAsc(Pageable pageable);

    @Query(value = "SELECT g.* FROM gcms g WHERE " +
           "(CAST(:ativo AS BOOLEAN) IS NULL OR g.ativo = :ativo) AND " +
           "(:situacao IS NULL OR g.situacao = CAST(:situacao AS VARCHAR)) AND " +
           "(:posto IS NULL OR g.posto = CAST(:posto AS VARCHAR)) AND " +
           "(:lotacao IS NULL OR g.lotacao = :lotacao) AND " +
           "(:texto IS NULL OR :texto = '' OR " +
           "  LOWER(g.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "  LOWER(g.matricula) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
           "ORDER BY g.nome",
           countQuery = "SELECT COUNT(*) FROM gcms g WHERE " +
           "(CAST(:ativo AS BOOLEAN) IS NULL OR g.ativo = :ativo) AND " +
           "(:situacao IS NULL OR g.situacao = CAST(:situacao AS VARCHAR)) AND " +
           "(:posto IS NULL OR g.posto = CAST(:posto AS VARCHAR)) AND " +
           "(:lotacao IS NULL OR g.lotacao = :lotacao) AND " +
           "(:texto IS NULL OR :texto = '' OR " +
           "  LOWER(g.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "  LOWER(g.matricula) LIKE LOWER(CONCAT('%', :texto, '%')))",
           nativeQuery = true)
    Page<Gcm> buscarComFiltrosPaginado(
        @Param("ativo") Boolean ativo,
        @Param("situacao") String situacao,
        @Param("posto") String posto,
        @Param("lotacao") String lotacao,
        @Param("texto") String texto,
        Pageable pageable
    );

    boolean existsByMatricula(String matricula);

    Optional<Gcm> findByMatricula(String matricula);

    Optional<Gcm> findByCpf(String cpf);

    // === BUSCA POR SITUACAO ===

    List<Gcm> findBySituacaoAndAtivoTrue(SituacaoGcm situacao);

    List<Gcm> findBySituacaoInAndAtivoTrue(List<SituacaoGcm> situacoes);

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND g.situacao = 'ATIVO' ORDER BY g.nome")
    List<Gcm> findDisponiveis();

    // === BUSCA POR POSTO ===

    List<Gcm> findByPostoAndAtivoTrue(PostoGcm posto);

    List<Gcm> findByPostoInAndAtivoTrue(List<PostoGcm> postos);

    // === BUSCA POR LOTACAO ===

    List<Gcm> findByLotacaoAndAtivoTrue(String lotacao);

    @Query("SELECT DISTINCT g.lotacao FROM Gcm g WHERE g.lotacao IS NOT NULL AND g.ativo = true ORDER BY g.lotacao")
    List<String> findLotacoesDistintas();

    // === BUSCA POR TEXTO ===

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND " +
           "(LOWER(g.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(g.matricula) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(g.cpf) LIKE LOWER(CONCAT('%', :texto, '%')))")
    List<Gcm> buscarPorTexto(@Param("texto") String texto);

    // === FILTROS COMBINADOS ===

    @Query(value = "SELECT g.* FROM gcms g WHERE " +
           "(CAST(:ativo AS BOOLEAN) IS NULL OR g.ativo = :ativo) AND " +
           "(:situacao IS NULL OR g.situacao = CAST(:situacao AS VARCHAR)) AND " +
           "(:posto IS NULL OR g.posto = CAST(:posto AS VARCHAR)) AND " +
           "(:lotacao IS NULL OR g.lotacao = :lotacao) AND " +
           "(:texto IS NULL OR :texto = '' OR " +
           "  LOWER(g.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "  LOWER(g.matricula) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
           "ORDER BY g.nome",
           nativeQuery = true)
    List<Gcm> buscarComFiltros(
        @Param("ativo") Boolean ativo,
        @Param("situacao") String situacao,
        @Param("posto") String posto,
        @Param("lotacao") String lotacao,
        @Param("texto") String texto
    );

    // === ALERTAS DE VENCIMENTO ===

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND g.possuiPorteArma = true AND " +
           "g.validadePorte IS NOT NULL AND g.validadePorte <= :dataLimite")
    List<Gcm> findComPorteVencendo(@Param("dataLimite") LocalDate dataLimite);

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND " +
           "g.cnhValidade IS NOT NULL AND g.cnhValidade <= :dataLimite")
    List<Gcm> findComCnhVencendo(@Param("dataLimite") LocalDate dataLimite);

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND " +
           "g.proximaAvaliacaoPsicologica IS NOT NULL AND g.proximaAvaliacaoPsicologica <= :dataLimite")
    List<Gcm> findComAvaliacaoPsicologicaVencendo(@Param("dataLimite") LocalDate dataLimite);

    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND " +
           "g.proximoTreinamentoTiro IS NOT NULL AND g.proximoTreinamentoTiro <= :dataLimite")
    List<Gcm> findComTreinamentoTiroVencendo(@Param("dataLimite") LocalDate dataLimite);

    // === ESTATISTICAS ===

    long countByAtivoTrue();

    long countBySituacaoAndAtivoTrue(SituacaoGcm situacao);

    long countByPostoAndAtivoTrue(PostoGcm posto);

    long countByPossuiPorteArmaAndAtivoTrue(Boolean possuiPorteArma);

    @Query("SELECT g.situacao, COUNT(g) FROM Gcm g WHERE g.ativo = true GROUP BY g.situacao")
    List<Object[]> countBySituacao();

    @Query("SELECT g.posto, COUNT(g) FROM Gcm g WHERE g.ativo = true GROUP BY g.posto ORDER BY g.posto")
    List<Object[]> countByPosto();

    @Query("SELECT g.lotacao, COUNT(g) FROM Gcm g WHERE g.ativo = true AND g.lotacao IS NOT NULL GROUP BY g.lotacao")
    List<Object[]> countByLotacao();

    // GCMs com alertas pendentes (CNH, Porte, Avaliacao Psicologica ou Treinamento de Tiro vencendo)
    @Query("SELECT DISTINCT g FROM Gcm g WHERE g.ativo = true AND (" +
           "  (g.cnhValidade IS NOT NULL AND g.cnhValidade <= :limite) OR " +
           "  (g.possuiPorteArma = true AND g.validadePorte IS NOT NULL AND g.validadePorte <= :limite) OR " +
           "  (g.proximaAvaliacaoPsicologica IS NOT NULL AND g.proximaAvaliacaoPsicologica <= :limite) OR " +
           "  (g.proximoTreinamentoTiro IS NOT NULL AND g.proximoTreinamentoTiro <= :limite) OR " +
           "  (g.possuiPorteArma = true AND g.aptoServicoArmado = false)" +
           ") ORDER BY g.nome")
    List<Gcm> findComAlertasPendentes(@Param("limite") LocalDate limite);

    // === BUSCA POR USUARIO ===

    /**
     * Busca GCM pelo ID do usuario vinculado.
     * Usado para identificar o GCM do usuario logado.
     */
    Optional<Gcm> findByUsuarioId(Long usuarioId);
}
