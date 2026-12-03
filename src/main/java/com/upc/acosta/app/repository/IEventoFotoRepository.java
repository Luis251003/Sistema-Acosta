package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.EventoOperacionFoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IEventoFotoRepository extends JpaRepository<EventoOperacionFoto,Long> {

    int countByEventoOperacion_Id(Long idEventoOperacion);
}
