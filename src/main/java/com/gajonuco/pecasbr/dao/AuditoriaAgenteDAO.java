package com.gajonuco.pecasbr.dao;

import com.gajonuco.pecasbr.model.AuditoriaAgente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AuditoriaAgenteDAO extends JpaRepository<AuditoriaAgente, Long> {

    @Query("""
            select a from AuditoriaAgente a
            where a.criadoEm >= :de and a.criadoEm < :ate
              and (:sessionId is null or a.sessionId = :sessionId)
              and (:cliente is null or a.cliente = :cliente)
            order by a.criadoEm desc, a.id desc
            """)
    Page<AuditoriaAgente> filtrar(
            @Param("de") LocalDateTime de,
            @Param("ate") LocalDateTime ate,
            @Param("sessionId") String sessionId,
            @Param("cliente") String cliente,
            Pageable pagina);

    @Modifying
    @Query("delete from AuditoriaAgente a where a.criadoEm < :limite")
    int apagarAnterioresA(@Param("limite") LocalDateTime limite);
}
