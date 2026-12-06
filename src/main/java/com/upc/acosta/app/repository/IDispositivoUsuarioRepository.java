package com.upc.acosta.app.repository;

import com.upc.acosta.app.entity.DispositivoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IDispositivoUsuarioRepository extends JpaRepository<DispositivoUsuario, Long> {
    Optional<DispositivoUsuario> findByTokenFcm(String tokenFcm);

    List<DispositivoUsuario> findByUsuarioIdAndActivoTrue(Long idUsuario);
}
