package com.upc.acosta.app.service;

import com.upc.acosta.app.dto.UbicacionDTOResponse;
import com.upc.acosta.app.dto.UbigeoCompletoDTOResponse;
import com.upc.acosta.app.dto.ViajeDTOResponse;
import com.upc.acosta.app.dto.ViajeDetalleDTOResponse;
import com.upc.acosta.app.entity.*;
import com.upc.acosta.app.entity.tipos.EstadoViaje;
import com.upc.acosta.app.error.NotFoundException;
import com.upc.acosta.app.repository.IViajeRepository;
import com.upc.acosta.app.service.interfaces.IViajeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ViajeService implements IViajeService {

    private final IViajeRepository viajeRepository;
    private final UbigeoService ubigeoService;

    public ViajeService(IViajeRepository viajeRepository, UbigeoService ubigeoService){
        this.viajeRepository = viajeRepository;
        this.ubigeoService = ubigeoService;
    }

    private ViajeDTOResponse entityToResponse(Viaje viaje){
        //Buscar entidades
        Operacion operacion = viaje.getFlotaDetalle().getFlota().getOperacion();
        Cliente cliente = operacion.getCliente();

        //Datos importantes
        String codigoOperacion = operacion.getCodigoOperacion().getCodigo();
        String estado = viaje.getEstado().name();
        LocalDate fechaViaje = operacion.getFechaRecojoProgramado();
        LocalTime horaRecojo = null;
        String nombreCliente = cliente.getRazonSocial();
        String distritoPartida = operacion.getPartida().getUbigeo().getDistrito();
        String distritoDestino = operacion.getDestino().getUbigeo().getDistrito();

        return new ViajeDTOResponse(codigoOperacion,estado,nombreCliente,fechaViaje,horaRecojo,distritoPartida,distritoDestino);
    }

    private ViajeDetalleDTOResponse entityToDetalleResponse(Viaje viaje){
        //Buscar entidades
        Operacion operacion = viaje.getFlotaDetalle().getFlota().getOperacion();
        Cliente cliente = operacion.getCliente();
        Ubicacion partida = operacion.getPartida();
        Ubicacion destino = operacion.getDestino();

        //Datos importantes
        String codigoOperacion = operacion.getCodigoOperacion().getCodigo();
        String estado = viaje.getEstado().name();
        LocalDate fechaViaje = operacion.getFechaRecojoProgramado();
        LocalTime horaRecojo = null;
        String razonSocial = cliente.getRazonSocial();
        String rol = viaje.getFlotaDetalle().getRol().name();
        String nivelRetraso = viaje.getNivelRetraso().name();
        String placaCamion = viaje.getFlotaDetalle().getCamion().getPlaca();

        //Obtenemos los ubigeos
        UbigeoCompletoDTOResponse ubigeoPartida = ubigeoService.detallarUbigeo(partida.getUbigeo().getUbigeo());
        UbigeoCompletoDTOResponse ubigeoDestino = ubigeoService.detallarUbigeo(destino.getUbigeo().getUbigeo());

        //Construimos las ubicaciones
        UbicacionDTOResponse partidaResponse = new UbicacionDTOResponse(partida.getId(),ubigeoPartida,partida.getLatitud(),partida.getLongitud(),partida.getDireccion());
        UbicacionDTOResponse destinoResponse = new UbicacionDTOResponse(destino.getId(),ubigeoDestino,destino.getLatitud(),destino.getLongitud(),destino.getDireccion());

        return new ViajeDetalleDTOResponse(codigoOperacion,estado,rol,partidaResponse,destinoResponse,fechaViaje,horaRecojo,nivelRetraso,null,null,razonSocial,placaCamion,null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ViajeDTOResponse> listarViajesXConductor(Long idConductor) {
        List<Viaje> viajes = viajeRepository.listarXConductor(idConductor, List.of(EstadoViaje.PROGRAMADO,EstadoViaje.EN_CURSO));
        return viajes.stream().map(this::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ViajeDetalleDTOResponse buscarXIdViaje(Long id) {
        Viaje viaje = viajeRepository.findById(id).orElseThrow(()-> new NotFoundException("El viaje con ID: " + id + " no ha sido encontrado"));
        return entityToDetalleResponse(viaje);
    }
}
