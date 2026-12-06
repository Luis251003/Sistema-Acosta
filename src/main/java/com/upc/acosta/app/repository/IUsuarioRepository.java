package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IUsuarioRepository extends JpaRepository<Usuario,Long> {
    Optional<Usuario> findByEmail(String email);

    @Query("""
        SELECT u
        FROM Usuario u, Conductor c
        WHERE c.id = :idConductor
          AND c.empleado.id = u.empleado.id
          AND u.activo = true
    """)
    Optional<Usuario> findUsuarioActivoByIdConductor(@Param("idConductor") Long idConductor);

}
