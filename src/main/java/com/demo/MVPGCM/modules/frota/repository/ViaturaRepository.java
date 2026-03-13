package com.demo.MVPGCM.modules.frota.repository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.model.Alerta;

import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;

@Repository
public interface ViaturaRepository extends JpaRepository<Viatura, Long> {

    List<Viatura> findByAtivoTrue();

    List<Viatura> findByAtivoTrueOrderByPrefixoAsc();

    List<Viatura> findByStatus(StatusViatura status);

    List<Viatura> findByStatusAndAtivoTrue(StatusViatura status);

    // Viaturas operacionais (ativas e com status OPERACIONAL)
    List<Viatura> findByAtivoTrueAndStatus(StatusViatura status);

    // Viaturas com licenciamento vencido ou próximo de vencer
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true " +
           "AND v.vencimentoLicenciamento IS NOT NULL AND v.vencimentoLicenciamento <= :limite")
    List<Viatura> findComLicenciamentoVencendo(@Param("limite") LocalDate limite);

    // Viaturas com seguro vencido ou próximo de vencer
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true " +
           "AND v.vencimentoSeguro IS NOT NULL AND v.vencimentoSeguro <= :limite")
    List<Viatura> findComSeguroVencendo(@Param("limite") LocalDate limite);

    // Viaturas que precisam de troca de óleo (km atual >= km próxima troca)
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true " +
           "AND v.kmAtual IS NOT NULL AND v.kmProximaTrocaOleo IS NOT NULL " +
           "AND v.kmAtual >= v.kmProximaTrocaOleo")
    List<Viatura> findPrecisandoTrocaOleo();

    // Viaturas que precisam de revisão
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true " +
           "AND v.kmAtual IS NOT NULL AND v.kmProximaRevisao IS NOT NULL " +
           "AND v.kmAtual >= v.kmProximaRevisao")
    List<Viatura> findPrecisandoRevisao();

    // Viaturas com revisão próxima (por data)
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true " +
           "AND v.dataProximaRevisao IS NOT NULL AND v.dataProximaRevisao <= :limite")
    List<Viatura> findComRevisaoProxima(@Param("limite") LocalDate limite);

    // Viaturas com algum alerta
    @Query("SELECT v FROM Viatura v WHERE v.ativo = true AND (" +
           "(v.vencimentoLicenciamento IS NOT NULL AND v.vencimentoLicenciamento <= :limiteLicenciamento) OR " +
           "(v.vencimentoSeguro IS NOT NULL AND v.vencimentoSeguro <= :limiteSeguro) OR " +
           "(v.kmAtual IS NOT NULL AND v.kmProximaTrocaOleo IS NOT NULL AND v.kmAtual >= v.kmProximaTrocaOleo) OR " +
           "(v.kmAtual IS NOT NULL AND v.kmProximaRevisao IS NOT NULL AND v.kmAtual >= v.kmProximaRevisao) OR " +
           "(v.dataProximaRevisao IS NOT NULL AND v.dataProximaRevisao <= :limiteRevisao))")
    List<Viatura> findComAlertas(
            @Param("limiteLicenciamento") LocalDate limiteLicenciamento,
            @Param("limiteSeguro") LocalDate limiteSeguro,
            @Param("limiteRevisao") LocalDate limiteRevisao);

    // Buscar por placa
    List<Viatura> findByPlacaContainingIgnoreCase(String placa);

    // Buscar por prefixo
    List<Viatura> findByPrefixoContainingIgnoreCase(String prefixo);

    // Contagem por status
    long countByStatus(StatusViatura status);

    long countByAtivoTrue();

    long countByAtivoFalse();

    // Busca filtrada por status e texto (prefixo ou placa)
    @Query(value = "SELECT v.* FROM viaturas v WHERE " +
           "(:status IS NULL OR v.status = CAST(:status AS VARCHAR)) AND " +
           "(CAST(:ativo AS BOOLEAN) IS NULL OR v.ativo = :ativo) AND " +
           "(COALESCE(:busca, '') = '' OR LOWER(v.prefixo) LIKE LOWER(CONCAT('%', :busca, '%')) OR LOWER(v.placa) LIKE LOWER(CONCAT('%', :busca, '%'))) " +
           "ORDER BY v.prefixo ASC",
           nativeQuery = true)
    List<Viatura> findComFiltros(
            @Param("status") String status,
            @Param("ativo") Boolean ativo,
            @Param("busca") String busca);

    // Atualizar KM diretamente sem revalidar a entidade
    @Modifying
    @Query("UPDATE Viatura v SET v.kmAtual = :kmAtual WHERE v.id = :id")
    void atualizarKm(@Param("id") Long id, @Param("kmAtual") Integer kmAtual);
}
