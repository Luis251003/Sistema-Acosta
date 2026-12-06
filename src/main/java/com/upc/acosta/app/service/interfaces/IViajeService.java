package com.upc.acosta.app.service.interfaces;

import com.upc.acosta.app.dto.ViajeDTOResponse;
import com.upc.acosta.app.dto.ViajeDetalleDTOResponse;
import com.upc.acosta.app.security.UsuarioPrincipal;

import java.util.List;

public interface IViajeService {
    List<ViajeDTOResponse> listarViajesXConductor(UsuarioPrincipal user, Long id);
    ViajeDetalleDTOResponse buscarXIdViaje(Long id);
}
