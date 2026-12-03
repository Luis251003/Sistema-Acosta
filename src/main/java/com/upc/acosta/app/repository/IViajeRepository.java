package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.Viaje;
import com.upc.acosta.app.entity.tipos.EstadoViaje;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IViajeRepository extends JpaRepository<Viaje,Long> {

    @EntityGraph(attributePaths = {
            "flotaDetalle.flota.operacion.codigoOperacion",
            "flotaDetalle.flota.operacion.cliente",
            "flotaDetalle.flota.operacion.partida.ubigeo.ubigeoProvincia.ubigeoDepartamento",
            "flotaDetalle.flota.operacion.destino.ubigeo.ubigeoProvincia.ubigeoDepartamento",
            "flotaDetalle.flota.operacion.despachoAduanero"
    })
    @Query("""
        SELECT DISTINCT v
        FROM Viaje v
        INNER JOIN v.flotaDetalle fd
        WHERE v.estado IN :estados
          AND fd.conductor.id = :idConductor
    """)
    List<Viaje> listarXConductor(
            @Param("idConductor") Long idConductor,
            @Param("estados") List<EstadoViaje> estados
    );

    @EntityGraph(attributePaths = {
            "flotaDetalle.flota.operacion.codigoOperacion",
            "flotaDetalle.flota.operacion.cliente",
            "flotaDetalle.flota.operacion.partida.ubigeo.ubigeoProvincia.ubigeoDepartamento",
            "flotaDetalle.flota.operacion.destino.ubigeo.ubigeoProvincia.ubigeoDepartamento",
            "flotaDetalle.flota.operacion.despachoAduanero",
            "flotaDetalle.camion"
    })
    Optional<Viaje> findWithDetailsById(Long id);
}
