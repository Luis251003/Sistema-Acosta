package com.upc.acosta.app.service;

import com.upc.acosta.app.dto.ContenedorDTOResponse;
import com.upc.acosta.app.dto.UbicacionDTOResponse;
import com.upc.acosta.app.dto.UbigeoCompletoDTOResponse;
import com.upc.acosta.app.dto.ViajeDTOResponse;
import com.upc.acosta.app.dto.ViajeDetalleDTOResponse;
import com.upc.acosta.app.entity.DespachoAduanero;
import com.upc.acosta.app.entity.Operacion;
import com.upc.acosta.app.entity.Ubicacion;
import com.upc.acosta.app.entity.UbigeoDistrito;
import com.upc.acosta.app.entity.Viaje;
import com.upc.acosta.app.entity.tipos.EstadoViaje;
import com.upc.acosta.app.error.NotFoundException;
import com.upc.acosta.app.repository.IViajeRepository;
import com.upc.acosta.app.service.interfaces.IViajeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

@Service
public class ViajeService implements IViajeService {

    private final IViajeRepository viajeRepository;

    public ViajeService(IViajeRepository viajeRepository) {
        this.viajeRepository = viajeRepository;
    }

    private ViajeDTOResponse entityToResponse(Viaje viaje) {
        Operacion operacion = obtenerOperacion(viaje);
        DespachoAduanero despacho = operacion.getDespachoAduanero();

        return new ViajeDTOResponse(
                operacion.getCodigoOperacion().getCodigo(),
                viaje.getEstado().name(),
                operacion.getCliente().getRazonSocial(),
                operacion.getFechaRecojoProgramado(),
                despacho == null ? null : despacho.getHoraRecojoProgramado(),
                operacion.getPartida().getUbigeo().getDistrito(),
                operacion.getDestino().getUbigeo().getDistrito()
        );
    }

    private ViajeDetalleDTOResponse entityToDetalleResponse(Viaje viaje) {
        Operacion operacion = obtenerOperacion(viaje);
        Ubicacion partida = operacion.getPartida();
        Ubicacion destino = operacion.getDestino();
        DespachoAduanero despacho = operacion.getDespachoAduanero();

        return new ViajeDetalleDTOResponse(
                operacion.getCodigoOperacion().getCodigo(),
                viaje.getEstado().name(),
                viaje.getFlotaDetalle().getRol().name(),
                entityToUbicacionResponse(partida),
                entityToUbicacionResponse(destino),
                operacion.getFechaRecojoProgramado(),
                despacho == null ? null : despacho.getHoraRecojoProgramado(),
                viaje.getNivelRetraso() == null ? null : viaje.getNivelRetraso().name(),
                calcularTiempoViaje(viaje),
                obtenerLlegadaEstimada(viaje),
                operacion.getCliente().getRazonSocial(),
                viaje.getFlotaDetalle().getCamion().getPlaca(),
                entityToContenedorResponse(despacho)
        );
    }

    private Operacion obtenerOperacion(Viaje viaje) {
        return viaje.getFlotaDetalle().getFlota().getOperacion();
    }

    private UbicacionDTOResponse entityToUbicacionResponse(Ubicacion ubicacion) {
        UbigeoDistrito distrito = ubicacion.getUbigeo();
        UbigeoCompletoDTOResponse ubigeo = new UbigeoCompletoDTOResponse(
                distrito.getUbigeo(),
                distrito.getDistrito(),
                distrito.getUbigeoProvincia().getProvincia(),
                distrito.getUbigeoProvincia().getUbigeoDepartamento().getDepartamento()
        );

        return new UbicacionDTOResponse(
                ubicacion.getId(),
                ubigeo,
                ubicacion.getLatitud(),
                ubicacion.getLongitud(),
                ubicacion.getDireccion()
        );
    }

    private Integer calcularTiempoViaje(Viaje viaje) {
        if (viaje.getHoraSalidaPartida() == null || viaje.getHoraLlegadaDestino() == null) {
            return null;
        }

        return Math.toIntExact(Duration.between(
                viaje.getHoraSalidaPartida(),
                viaje.getHoraLlegadaDestino()
        ).toMinutes());
    }

    private LocalTime obtenerLlegadaEstimada(Viaje viaje) {
        if (viaje.getEtaActual() != null) {
            return viaje.getEtaActual().toLocalTime();
        }
        return viaje.getHoraPlanificadaLlegada() == null
                ? null
                : viaje.getHoraPlanificadaLlegada().toLocalTime();
    }

    private ContenedorDTOResponse entityToContenedorResponse(DespachoAduanero despacho) {
        if (despacho == null) {
            return null;
        }

        return new ContenedorDTOResponse(
                despacho.getNumeroContenedor(),
                despacho.getPeso() == null ? null : despacho.getPeso().toPlainString()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ViajeDTOResponse> listarViajesXConductor(Long idConductor) {
        List<Viaje> viajes = viajeRepository.listarXConductor(
                idConductor,
                List.of(EstadoViaje.PROGRAMADO, EstadoViaje.EN_CURSO)
        );
        return viajes.stream().map(this::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ViajeDetalleDTOResponse buscarXIdViaje(Long id) {
        Viaje viaje = viajeRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("El viaje con ID: " + id + " no ha sido encontrado"));
        return entityToDetalleResponse(viaje);
    }
}
