package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface INotificacionRepository extends JpaRepository<Notificacion,Long> {

    //Listar todas las notificaciones
    List<Notificacion> findByUsuarioIdOrderByCreatedAtDesc(Long idUsuario);

    //Listar todas notificaciones NO leídas
    List<Notificacion> findByUsuarioIdAndLeidaFalseOrderByCreatedAtDesc(Long idUsuario);

    //Contar las notificaciones NO leídas
    long countByUsuarioIdAndLeidaFalse(Long idUsuario);

    //Encontrar notificacion por ID y usuario ID
    Optional<Notificacion> findByIdAndUsuarioId(Long id, Long idUsuario);
}
