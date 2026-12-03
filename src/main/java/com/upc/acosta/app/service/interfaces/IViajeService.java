package com.upc.acosta.app.service.interfaces;

import com.upc.acosta.app.dto.EventoItemDTOResponse;
import com.upc.acosta.app.dto.ViajeDTOResponse;
import com.upc.acosta.app.dto.ViajeDetalleDTOResponse;

import java.util.List;

public interface IViajeService {
    List<ViajeDTOResponse> listarViajesXConductor(Long id);
    ViajeDetalleDTOResponse buscarXIdViaje(Long id);
}
