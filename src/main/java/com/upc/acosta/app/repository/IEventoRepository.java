package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.EventoOperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IEventoRepository extends JpaRepository<EventoOperacion, Long> {
    Optional<EventoOperacion> findByUuidRegistro(String uuidRegistro);

    @Query("SELECT MAX(e.tipoEvento.ordenSecuencia) FROM EventoOperacion e WHERE e.viaje.id = :idViaje")
    Integer findMaxOrdenSecuenciaByViajeId(@Param("idViaje") Long idViaje);

    List<EventoOperacion> findAllByViaje_IdOrderByFechaHoraEventoAsc(Long idViaje);

}
