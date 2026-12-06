package com.upc.acosta.app.service;

import com.upc.acosta.app.entity.DispositivoUsuario;
import com.upc.acosta.app.entity.Usuario;
import com.upc.acosta.app.repository.IDispositivoUsuarioRepository;
import com.upc.acosta.app.repository.IUsuarioRepository;
import com.upc.acosta.app.service.interfaces.IDispositivoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DispositivoService implements IDispositivoService {

    private final IDispositivoUsuarioRepository dispositivoUsuarioRepository;
    private final IUsuarioRepository usuarioRepository;

    public DispositivoService(IDispositivoUsuarioRepository dispositivoUsuarioRepository, IUsuarioRepository usuarioRepository){
        this.dispositivoUsuarioRepository = dispositivoUsuarioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void registrar(Long idUsuario, String token) {

        Usuario usuario = usuarioRepository.getReferenceById(idUsuario);

        DispositivoUsuario d = dispositivoUsuarioRepository.findByTokenFcm(token).orElseGet(DispositivoUsuario::new);   // si el token ya existe, se reasigna
        d.setTokenFcm(token);
        d.setUsuario(usuario);
        d.setActivo(true);
        dispositivoUsuarioRepository.save(d);
    }

    @Override
    @Transactional
    public void desactivar(Long idUsuario, String token) {
        dispositivoUsuarioRepository.findByTokenFcm(token)
        .filter(d -> d.getUsuario().getId().equals(idUsuario))
        .ifPresent(d -> d.setActivo(false));   // dirty checking
    }
}
