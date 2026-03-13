package com.demo.MVPGCM.modules.talao.repository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.model.Natureza;

import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface TalaoRepository extends JpaRepository<Talao, Long> {
    List<Talao> findByStatus(StatusTalao status);
    List<Talao> findByStatusOrderByDataHoraAberturaDesc(StatusTalao status);
    List<Talao> findAllByOrderByDataHoraAberturaDesc();

    // === QUERIES OTIMIZADAS COM FETCH JOIN (evita N+1) ===

    @Query("SELECT DISTINCT t FROM Talao t " +
           "LEFT JOIN FETCH t.natureza n " +
           "LEFT JOIN FETCH n.grupo " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.gcmSolicitante " +
           "LEFT JOIN FETCH t.operador " +
           "WHERE t.status = :status " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findByStatusWithRelations(@Param("status") StatusTalao status);

    @Query("SELECT DISTINCT t FROM Talao t " +
           "LEFT JOIN FETCH t.natureza n " +
           "LEFT JOIN FETCH n.grupo " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.gcmSolicitante " +
           "LEFT JOIN FETCH t.operador " +
           "WHERE t.status = :status AND t.operador.id = :operadorId " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findByStatusAndOperadorWithRelations(
            @Param("status") StatusTalao status,
            @Param("operadorId") Long operadorId);

    @Query("SELECT COALESCE(MAX(t.id), 0) FROM Talao t")
    Long findMaxId();

    List<Talao> findByDataHoraAberturaBetween(LocalDateTime inicio, LocalDateTime fim);

    // Contagem por status e periodo
    long countByStatusAndDataHoraAberturaAfter(StatusTalao status, LocalDateTime dataInicio);
    long countByDataHoraAberturaAfter(LocalDateTime dataInicio);
    long countByStatus(StatusTalao status);

    // Natureza mais frequente
    @Query("SELECT t.natureza.descricao, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.natureza.descricao ORDER BY total DESC")
    List<Object[]> countByNaturezaAfter(LocalDateTime dataInicio);

    // Viatura mais utilizada
    @Query("SELECT t.viatura.prefixo, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.viatura.prefixo ORDER BY total DESC")
    List<Object[]> countByViaturaAfter(LocalDateTime dataInicio);

    // GCM com mais atendimentos
    @Query("SELECT t.gcmSolicitante.nome, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.gcmSolicitante.nome ORDER BY total DESC")
    List<Object[]> countByGcmAfter(LocalDateTime dataInicio);

    // Taloes por dia da semana (PostgreSQL: EXTRACT(DOW) retorna 0=Dom, 1=Seg, ..., 6=Sab)
    @Query(value = "SELECT EXTRACT(DOW FROM t.data_hora_abertura) as dia, COUNT(*) FROM taloes t " +
           "WHERE t.data_hora_abertura >= ?1 GROUP BY dia ORDER BY dia", nativeQuery = true)
    List<Object[]> countByDiaSemanaAfter(LocalDateTime dataInicio);

    // Ultimos taloes fechados
    List<Talao> findTop10ByStatusOrderByDataHoraFechamentoDesc(StatusTalao status);

    // Filtros por operador
    List<Talao> findByOperadorIdOrderByDataHoraAberturaDesc(Long operadorId);
    List<Talao> findByOperadorIdAndStatusOrderByDataHoraAberturaDesc(Long operadorId, StatusTalao status);

    // Filtros combinados
    List<Talao> findByOperadorIdAndDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
            Long operadorId, LocalDateTime inicio, LocalDateTime fim);

    // Filtro combinado com paginacao (Mobile)
    Page<Talao> findByOperadorIdAndDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
            Long operadorId, LocalDateTime inicio, LocalDateTime fim, Pageable pageable);

    // Contagem por operador e periodo (Mobile)
    long countByOperadorIdAndDataHoraAberturaBetween(Long operadorId, LocalDateTime inicio, LocalDateTime fim);

    List<Talao> findByDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
            LocalDateTime inicio, LocalDateTime fim);

    // KM rodados por viatura no periodo
    @Query("SELECT t.viatura.id, SUM(t.kmFinal - t.kmInicial) FROM Talao t " +
           "WHERE t.status = 'FECHADO' AND t.dataHoraFechamento >= ?1 " +
           "GROUP BY t.viatura.id")
    List<Object[]> sumKmByViaturaAfter(LocalDateTime dataInicio);

    // Contar taloes abertos em um periodo (para numeracao diaria)
    long countByDataHoraAberturaBetween(LocalDateTime inicio, LocalDateTime fim);

    // Obter proximo numero sequencial com LOCK para evitar race condition
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT COUNT(t) FROM Talao t WHERE t.dataHoraAbertura BETWEEN :inicio AND :fim")
    long countByDataHoraAberturaBetweenComLock(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // Contar por status em um periodo
    long countByStatusAndDataHoraAberturaBetween(StatusTalao status, LocalDateTime inicio, LocalDateTime fim);

    // Contagem por natureza em periodo
    @Query("SELECT t.natureza.descricao, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura BETWEEN ?1 AND ?2 GROUP BY t.natureza.descricao ORDER BY total DESC")
    List<Object[]> countByNaturezaBetween(LocalDateTime inicio, LocalDateTime fim);

    // Contagem por viatura em periodo
    @Query("SELECT t.viatura.prefixo, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura BETWEEN ?1 AND ?2 GROUP BY t.viatura.prefixo ORDER BY total DESC")
    List<Object[]> countByViaturaBetween(LocalDateTime inicio, LocalDateTime fim);

    // Contagem por GCM em periodo
    @Query("SELECT t.gcmSolicitante.nome, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura BETWEEN ?1 AND ?2 GROUP BY t.gcmSolicitante.nome ORDER BY total DESC")
    List<Object[]> countByGcmBetween(LocalDateTime inicio, LocalDateTime fim);

    // === PAGINAÇÃO ===

    // Histórico paginado (fechados)
    Page<Talao> findByStatusOrderByDataHoraAberturaDesc(StatusTalao status, Pageable pageable);

    // Histórico paginado por operador
    Page<Talao> findByOperadorIdAndStatusOrderByDataHoraAberturaDesc(Long operadorId, StatusTalao status, Pageable pageable);

    // Filtro completo com paginação
    @Query("SELECT t FROM Talao t WHERE t.status = :status " +
           "AND (:operadorId IS NULL OR t.operador.id = :operadorId) " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId) " +
           "AND (:viaturaId IS NULL OR t.viatura.id = :viaturaId) " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "ORDER BY t.dataHoraAbertura DESC")
    Page<Talao> findComFiltros(
            @Param("status") StatusTalao status,
            @Param("operadorId") Long operadorId,
            @Param("naturezaId") Long naturezaId,
            @Param("viaturaId") Long viaturaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            Pageable pageable);

    // Filtro completo com FETCH JOIN (para buscar IDs paginados e depois carregar com relacoes)
    @Query("SELECT DISTINCT t FROM Talao t " +
           "LEFT JOIN FETCH t.natureza n " +
           "LEFT JOIN FETCH n.grupo " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.gcmSolicitante " +
           "LEFT JOIN FETCH t.operador " +
           "WHERE t.id IN :ids " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findByIdsWithRelations(@Param("ids") List<Long> ids);

    // Query para buscar apenas IDs (primeira etapa da paginacao otimizada)
    // Status agora é opcional - se null mostra todos, se informado filtra
    @Query("SELECT t.id FROM Talao t WHERE " +
           "(:status IS NULL OR t.status = :status) " +
           "AND (:operadorId IS NULL OR t.operador.id = :operadorId) " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId) " +
           "AND (:viaturaId IS NULL OR t.viatura.id = :viaturaId) " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "ORDER BY t.dataHoraAbertura DESC")
    Page<Long> findIdsComFiltros(
            @Param("status") StatusTalao status,
            @Param("operadorId") Long operadorId,
            @Param("naturezaId") Long naturezaId,
            @Param("viaturaId") Long viaturaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            Pageable pageable);

    // Busca por número do talão
    List<Talao> findByNumeroContainingIgnoreCase(String numero);

    // === BUSCA AVANÇADA ===

    // Busca por texto na narrativa
    @Query("SELECT DISTINCT t FROM Talao t WHERE LOWER(t.narrativa) LIKE LOWER(CONCAT('%', :texto, '%'))")
    List<Talao> buscarPorNarrativa(@Param("texto") String texto);

    // Busca por nome do envolvido
    @Query("SELECT DISTINCT t FROM Talao t JOIN TalaoEnvolvido e ON e.talao.id = t.id " +
           "WHERE LOWER(e.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Talao> buscarPorEnvolvido(@Param("nome") String nome);

    // Busca por GCM da guarnição
    @Query("SELECT DISTINCT t FROM Talao t JOIN TalaoGuarnicao g ON g.talao.id = t.id " +
           "WHERE g.gcm.id = :gcmId")
    List<Talao> buscarPorGcmGuarnicao(@Param("gcmId") Long gcmId);

    // Busca geral (número, local, narrativa, observações)
    @Query("SELECT DISTINCT t FROM Talao t WHERE " +
           "LOWER(t.numero) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(t.local) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(t.narrativa) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(t.observacoes) LIKE LOWER(CONCAT('%', :texto, '%'))")
    List<Talao> buscarGeral(@Param("texto") String texto);

    // === KPIs ===

    // Média de tempo de atendimento (em minutos) - talões fechados no mês
    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (data_hora_fechamento - data_hora_abertura))/60) " +
           "FROM taloes WHERE status = 'FECHADO' AND data_hora_abertura >= :inicio", nativeQuery = true)
    Double calcularMediaTempoAtendimento(@Param("inicio") LocalDateTime inicio);

    // Total KM rodados no período
    @Query("SELECT COALESCE(SUM(t.kmFinal - t.kmInicial), 0) FROM Talao t " +
           "WHERE t.status = 'FECHADO' AND t.kmFinal IS NOT NULL AND t.kmInicial IS NOT NULL " +
           "AND t.dataHoraAbertura >= :inicio " +
           "AND (t.kmFinal - t.kmInicial) BETWEEN 0 AND 1000")
    Long calcularTotalKmRodados(@Param("inicio") LocalDateTime inicio);

    // Natureza mais frequente no mês
    @Query("SELECT t.natureza.descricao FROM Talao t " +
           "WHERE t.dataHoraAbertura >= :inicio " +
           "GROUP BY t.natureza.descricao ORDER BY COUNT(t) DESC")
    List<String> naturezaMaisFrequente(@Param("inicio") LocalDateTime inicio);

    // Contagem para relatórios com todos os filtros
    @Query("SELECT COUNT(t) FROM Talao t WHERE t.status = :status " +
           "AND (:operadorId IS NULL OR t.operador.id = :operadorId) " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId) " +
           "AND (:viaturaId IS NULL OR t.viatura.id = :viaturaId) " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim")
    long countComFiltros(
            @Param("status") StatusTalao status,
            @Param("operadorId") Long operadorId,
            @Param("naturezaId") Long naturezaId,
            @Param("viaturaId") Long viaturaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    // Contagem por hora do dia (0-23)
    @Query(value = "SELECT EXTRACT(HOUR FROM data_hora_abertura) as hora, COUNT(*) " +
           "FROM taloes WHERE data_hora_abertura >= :inicio " +
           "GROUP BY hora ORDER BY hora", nativeQuery = true)
    List<Object[]> countByHoraAfter(@Param("inicio") LocalDateTime inicio);

    // Últimos talões (abertos e fechados)
    List<Talao> findTop5ByOrderByDataHoraAberturaDesc();
    List<Talao> findTop10ByOrderByDataHoraAberturaDesc();

    // Talões abertos há mais de X horas
    @Query("SELECT t FROM Talao t WHERE t.status = 'ABERTO' AND t.dataHoraAbertura < :limite ORDER BY t.dataHoraAbertura ASC")
    List<Talao> findAbertosAntigos(@Param("limite") LocalDateTime limite);

    // Taxa de resolução (fechados no mesmo dia)
    @Query(value = "SELECT COUNT(*) FROM taloes WHERE status = 'FECHADO' " +
           "AND DATE(data_hora_abertura) = DATE(data_hora_fechamento) " +
           "AND data_hora_abertura >= :inicio", nativeQuery = true)
    Long countFechadosNoDia(@Param("inicio") LocalDateTime inicio);

    // Contagem por turno (manhã 6-12, tarde 12-18, noite 18-6)
    @Query(value = "SELECT " +
           "CASE WHEN EXTRACT(HOUR FROM data_hora_abertura) >= 6 AND EXTRACT(HOUR FROM data_hora_abertura) < 12 THEN 'MANHA' " +
           "WHEN EXTRACT(HOUR FROM data_hora_abertura) >= 12 AND EXTRACT(HOUR FROM data_hora_abertura) < 18 THEN 'TARDE' " +
           "ELSE 'NOITE' END as turno, COUNT(*) " +
           "FROM taloes WHERE data_hora_abertura >= :inicio " +
           "GROUP BY turno ORDER BY turno", nativeQuery = true)
    List<Object[]> countByTurnoAfter(@Param("inicio") LocalDateTime inicio);

    // Evolução diária (últimos N dias)
    @Query(value = "SELECT DATE(data_hora_abertura) as dia, COUNT(*) as total, " +
           "SUM(CASE WHEN status = 'FECHADO' THEN 1 ELSE 0 END) as fechados " +
           "FROM taloes WHERE data_hora_abertura >= :inicio " +
           "GROUP BY dia ORDER BY dia", nativeQuery = true)
    List<Object[]> evolucaoDiaria(@Param("inicio") LocalDateTime inicio);

    // Contagem por local (primeiras palavras do endereço ou bairro)
    @Query("SELECT SUBSTRING(t.local, 1, 30), COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= :inicio GROUP BY SUBSTRING(t.local, 1, 30) ORDER BY total DESC")
    List<Object[]> countByLocalAfter(@Param("inicio") LocalDateTime inicio);

    // Hora de pico
    @Query(value = "SELECT EXTRACT(HOUR FROM data_hora_abertura) as hora, COUNT(*) as total " +
           "FROM taloes WHERE data_hora_abertura >= :inicio " +
           "GROUP BY hora ORDER BY total DESC LIMIT 1", nativeQuery = true)
    List<Object[]> horaPico(@Param("inicio") LocalDateTime inicio);

    // Dia da semana com mais ocorrências
    @Query(value = "SELECT EXTRACT(DOW FROM data_hora_abertura) as dia, COUNT(*) as total " +
           "FROM taloes WHERE data_hora_abertura >= :inicio " +
           "GROUP BY dia ORDER BY total DESC LIMIT 1", nativeQuery = true)
    List<Object[]> diaPico(@Param("inicio") LocalDateTime inicio);

    // KM total rodado no período
    @Query("SELECT COALESCE(SUM(t.kmFinal - t.kmInicial), 0) FROM Talao t " +
           "WHERE t.status = 'FECHADO' AND t.kmFinal IS NOT NULL AND t.kmInicial IS NOT NULL " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "AND (t.kmFinal - t.kmInicial) BETWEEN 0 AND 500")
    Long calcularKmRodadosPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // Média de atendimentos por dia no período
    @Query(value = "SELECT AVG(total) FROM (SELECT DATE(data_hora_abertura) as dia, COUNT(*) as total " +
           "FROM taloes WHERE data_hora_abertura >= :inicio GROUP BY dia) subquery", nativeQuery = true)
    Double mediaDiaria(@Param("inicio") LocalDateTime inicio);

    // Top naturezas com contagem
    @Query("SELECT t.natureza.descricao, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "GROUP BY t.natureza.descricao ORDER BY total DESC")
    List<Object[]> topNaturezasPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // Top viaturas com KM
    @Query("SELECT t.viatura.prefixo, COUNT(t) as total, COALESCE(SUM(t.kmFinal - t.kmInicial), 0) as km " +
           "FROM Talao t WHERE t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "AND t.viatura IS NOT NULL GROUP BY t.viatura.prefixo ORDER BY total DESC")
    List<Object[]> topViaturasComKm(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // Top GCMs com média de tempo
    @Query("SELECT t.gcmSolicitante.nome, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "AND t.gcmSolicitante IS NOT NULL GROUP BY t.gcmSolicitante.nome ORDER BY total DESC")
    List<Object[]> topGcmsPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === QUERIES PARA DASHBOARD - ATIVIDADE EM TEMPO REAL ===

    // Talões em aberto (em atendimento)
    @Query("SELECT t FROM Talao t " +
           "LEFT JOIN FETCH t.gcmSolicitante g " +
           "LEFT JOIN FETCH t.viatura v " +
           "LEFT JOIN FETCH t.natureza n " +
           "WHERE t.status = 'ABERTO' " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findTaloesEmAberto();

    // GCMs com atividade hoje (abriram ou fecharam talão)
    @Query("SELECT DISTINCT t.gcmSolicitante FROM Talao t " +
           "WHERE t.dataHoraAbertura >= :inicioHoje " +
           "AND t.gcmSolicitante IS NOT NULL " +
           "ORDER BY t.gcmSolicitante.nome")
    List<com.demo.MVPGCM.modules.efetivo.model.Gcm> findGcmsComAtividadeHoje(@Param("inicioHoje") LocalDateTime inicioHoje);

    // Últimos talões (abertos e fechados) para atividade recente
    @Query("SELECT t FROM Talao t " +
           "LEFT JOIN FETCH t.gcmSolicitante g " +
           "LEFT JOIN FETCH t.viatura v " +
           "LEFT JOIN FETCH t.natureza n " +
           "WHERE t.dataHoraAbertura >= :inicio " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findUltimosTaloes(@Param("inicio") LocalDateTime inicio);

    // Contagem de atividade por GCM hoje
    @Query("SELECT t.gcmSolicitante.id, t.gcmSolicitante.nome, COUNT(t) as total " +
           "FROM Talao t " +
           "WHERE t.dataHoraAbertura >= :inicioHoje AND t.gcmSolicitante IS NOT NULL " +
           "GROUP BY t.gcmSolicitante.id, t.gcmSolicitante.nome " +
           "ORDER BY total DESC")
    List<Object[]> countAtividadePorGcmHoje(@Param("inicioHoje") LocalDateTime inicioHoje);

    // Buscar talões por GCM solicitante com filtros
    @Query("SELECT t FROM Talao t " +
           "LEFT JOIN FETCH t.natureza " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.operador " +
           "WHERE t.gcmSolicitante.id = :gcmId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId) " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findByGcmSolicitanteComFiltros(
            @Param("gcmId") Long gcmId,
            @Param("status") StatusTalao status,
            @Param("naturezaId") Long naturezaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    // Estatísticas de um GCM
    @Query("SELECT COUNT(t), " +
           "SUM(CASE WHEN t.status = 'FECHADO' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = 'ABERTO' THEN 1 ELSE 0 END), " +
           "COALESCE(SUM(CASE WHEN t.kmFinal IS NOT NULL THEN t.kmFinal - t.kmInicial ELSE 0 END), 0) " +
           "FROM Talao t WHERE t.gcmSolicitante.id = :gcmId " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim")
    Object[] getEstatisticasPorGcm(
            @Param("gcmId") Long gcmId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    // Naturezas mais atendidas por um GCM
    @Query("SELECT t.natureza.descricao, COUNT(t) as total FROM Talao t " +
           "WHERE t.gcmSolicitante.id = :gcmId " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "GROUP BY t.natureza.descricao ORDER BY total DESC")
    List<Object[]> countNaturezasPorGcm(
            @Param("gcmId") Long gcmId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    // === MAPA DE CALOR ===

    // Buscar coordenadas para mapa de calor (apenas talões geolocalizados)
    @Query("SELECT t.latitude, t.longitude, t.id, t.numero, t.natureza.descricao, t.local, t.dataHoraAbertura " +
           "FROM Talao t WHERE t.latitude IS NOT NULL AND t.longitude IS NOT NULL " +
           "AND t.dataHoraAbertura >= :inicio " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId)")
    List<Object[]> findCoordenadasParaMapa(
            @Param("inicio") LocalDateTime inicio,
            @Param("naturezaId") Long naturezaId);

    // Contar talões com coordenadas no período
    @Query("SELECT COUNT(t) FROM Talao t WHERE t.latitude IS NOT NULL " +
           "AND t.longitude IS NOT NULL AND t.dataHoraAbertura >= :inicio")
    long countComCoordenadas(@Param("inicio") LocalDateTime inicio);

    // Buscar talões em um raio aproximado (para clique no mapa)
    @Query("SELECT t FROM Talao t " +
           "LEFT JOIN FETCH t.natureza " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.gcmSolicitante " +
           "WHERE t.latitude IS NOT NULL AND t.longitude IS NOT NULL " +
           "AND t.latitude BETWEEN :latMin AND :latMax " +
           "AND t.longitude BETWEEN :lngMin AND :lngMax " +
           "AND t.dataHoraAbertura >= :inicio " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findTaloesNaArea(
            @Param("latMin") Double latMin,
            @Param("latMax") Double latMax,
            @Param("lngMin") Double lngMin,
            @Param("lngMax") Double lngMax,
            @Param("inicio") LocalDateTime inicio);

    // === VISIBILIDADE POR TURNO ===

    /**
     * Busca IDs de taloes filtrados por lista de usuarios (operadores do turno).
     * Primeira etapa da paginacao otimizada para visibilidade por turno.
     */
    @Query("SELECT t.id FROM Talao t WHERE t.operador.id IN :usuarioIds " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:naturezaId IS NULL OR t.natureza.id = :naturezaId) " +
           "AND (:viaturaId IS NULL OR t.viatura.id = :viaturaId) " +
           "AND t.dataHoraAbertura BETWEEN :inicio AND :fim " +
           "ORDER BY t.dataHoraAbertura DESC")
    Page<Long> findIdsByUsuariosComFiltros(
            @Param("usuarioIds") List<Long> usuarioIds,
            @Param("status") StatusTalao status,
            @Param("naturezaId") Long naturezaId,
            @Param("viaturaId") Long viaturaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            Pageable pageable);

    /**
     * Busca taloes ABERTOS de uma lista de usuarios (operadores do turno).
     * Usado para exibir taloes abertos do turno.
     */
    @Query("SELECT t FROM Talao t " +
           "LEFT JOIN FETCH t.operador " +
           "LEFT JOIN FETCH t.natureza n " +
           "LEFT JOIN FETCH n.grupo " +
           "LEFT JOIN FETCH t.viatura " +
           "LEFT JOIN FETCH t.gcmSolicitante " +
           "WHERE t.status = 'ABERTO' AND t.operador.id IN :usuarioIds " +
           "ORDER BY t.dataHoraAbertura DESC")
    List<Talao> findAbertosByUsuarioIds(@Param("usuarioIds") List<Long> usuarioIds);
}
