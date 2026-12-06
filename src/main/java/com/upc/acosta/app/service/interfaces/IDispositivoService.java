package com.upc.acosta.app.service.interfaces;

public interface IDispositivoService {
    void registrar(Long idUsuario, String token);
    void desactivar(Long idUsuario, String token);
}
