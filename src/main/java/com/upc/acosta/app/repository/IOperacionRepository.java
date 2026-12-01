package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.Operacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IOperacionRepository extends JpaRepository<Operacion, Long>, JpaSpecificationExecutor<Operacion> {
    Optional<Operacion> findByIdAndCodigoOperacion_Usuario_Id(Long id, Long usuarioId);
    @Query("""
        SELECT o.codigoOperacion.codigo
        FROM Operacion o
        WHERE o.id = :id
    """)
    Optional<String> buscarCodigoXId(@Param("id") Long id);
}
