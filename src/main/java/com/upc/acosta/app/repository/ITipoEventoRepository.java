package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.TipoEvento;
import com.upc.acosta.app.entity.tipos.CodigoEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ITipoEventoRepository extends JpaRepository<TipoEvento,Long> {

    Optional<TipoEvento> findByCodigo(CodigoEvento codigo);
    List<TipoEvento> findByEsHitoTrueOrderByOrdenSecuenciaAsc();
}
