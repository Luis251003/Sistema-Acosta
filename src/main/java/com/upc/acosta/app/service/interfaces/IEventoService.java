package com.upc.acosta.app.service.interfaces;

import com.upc.acosta.app.dto.EventoDTORequest;
import com.upc.acosta.app.dto.EventoDTOResponse;
import com.upc.acosta.app.dto.EventoItemDTOResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IEventoService {

    EventoDTOResponse registrarEvento(Long idViaje, EventoDTORequest request, List<MultipartFile> fotos);
    EventoDTOResponse iniciarViaje(Long idViaje, EventoDTORequest datos);
    List<EventoItemDTOResponse> listarEventosXViaje(Long id);
}
