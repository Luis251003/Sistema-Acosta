package com.upc.acosta.app.service;

import com.upc.acosta.app.dto.*;
import com.upc.acosta.app.entity.*;
import com.upc.acosta.app.entity.tipos.EstadoOperacion;
import com.upc.acosta.app.entity.tipos.EstadoReserva;
import com.upc.acosta.app.entity.tipos.MetodoResolucion;
import com.upc.acosta.app.entity.tipos.TipoConductor;
import com.upc.acosta.app.entity.tipos.TipoNotificacion;
import com.upc.acosta.app.error.BadRequestException;
import com.upc.acosta.app.error.NotFoundException;
import com.upc.acosta.app.repository.*;
import com.upc.acosta.app.service.interfaces.*;
import com.upc.acosta.app.specification.OperacionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperacionService implements IOperacionService {
    private final IClienteRepository clienteRepository;
    private final IOperacionRepository operacionRepository;
    private final ICodigoOperacionRepository codigoOperacionRepository;
    private final IPuntoOrigenRepository puntoOrigenRepository;
    private final IFlotaRepository flotaRepository;
    private final IViajeRepository viajeRepository;

    private final ICodigoOperacionService codigoOperacionService;
    private final IClienteService clienteService;
    private final IUbicacionService ubicacionService;

    private final ApplicationEventPublisher eventPublisher;

    // METODOS DE MAPEO
    private OperacionDTOResponse entityToResponse(Operacion bean){
        return new OperacionDTOResponse(
                bean.getId(),
                clienteService.entityToResponse(bean.getCliente()),
                ubicacionService.entityUbicacionToResponse(bean.getPartida()),
                ubicacionService.entityUbicacionToResponse(bean.getDestino()),
                bean.getPuntoOrigen() != null ? bean.getPuntoOrigen().getNombre() : "Desconocido",
                bean.getCodigoOperacion().getCodigo(),
                bean.getEstado().toString(),
                bean.getObservacion(),
                bean.getTokenSeguimiento(),
                bean.getFechaRecojoProgramado()
        );
    }

    private OperacionListarDTOResponse entityToListarResponse(Operacion bean){
        Flota flota = bean.getFlota();
        FlotaDetalle detallePrincipal = flota == null ? null : flota.getDetalles().getFirst();
        Empleado conductor = detallePrincipal == null || detallePrincipal.getConductor() == null
                ? null
                : detallePrincipal.getConductor().getEmpleado();

        return new OperacionListarDTOResponse(
                bean.getId(),
                bean.getCodigoOperacion().getCodigo(),
                clienteService.entityToResponse(bean.getCliente()).razonSocial(),
                bean.getFechaRecojoProgramado(),
                conductor == null ? null : conductor.getNombre() + " " + conductor.getApellido(),
                detallePrincipal == null || detallePrincipal.getCamion() == null
                        ? null
                        : detallePrincipal.getCamion().getPlaca(),
                bean.getEstado()
        );
    }

    private OperacionCompletaDTOResponse entityToDetalleResponse(Operacion bean) {
        Flota flota = bean.getFlota();
        FlotaDTOResponse flotaResponse = flota == null
                ? null
                : new FlotaDTOResponse(
                        flota.getId(),
                        flota.getDetalles().stream()
                                .map(detalle -> {
                                    Empleado empleado = detalle.getConductor().getEmpleado();
                                    String nombreConductor = empleado.getNombre() + " " + empleado.getApellido();
                                    return new FlotaDetalleDTOResponse(
                                            detalle.getId(),
                                            nombreConductor,
                                            detalle.getConductor().getBrevete(),
                                            empleado.getDni(),
                                            detalle.getCamion().getPlaca(),
                                            detalle.getCamion().getNumeroTuce(),
                                            detalle.getRol()
                                    );
                                })
                                .toList()
                );

        return new OperacionCompletaDTOResponse(entityToResponse(bean), flotaResponse);
    }

    // METODOS CRUD

    @Override
    @Transactional
    public OperacionDTOResponse registrar(OperacionDTORequest bean, Long usuarioId) {
        CodigoOperacion codigoOperacion = codigoOperacionRepository.findById(bean.idCodigo())
                .orElseThrow(() -> new NotFoundException("Código de operación con ID: " + bean.idCodigo() + " no encontrado"));
        if (!codigoOperacion.getUsuario().getId().equals(usuarioId)
                || codigoOperacion.getEstado() != EstadoReserva.PENDIENTE) {
            throw new BadRequestException("El código de operación no está reservado para este usuario");
        }
        codigoOperacionService.confirmarUso(usuarioId, bean.idCodigo());

        Cliente cliente = clienteRepository
                .findById(bean.idCliente())
                .orElseThrow(()->new NotFoundException("Cliente con ID: " + bean.idCliente() + " no encontrado"));

        Ubicacion ubicacionPartidaSaved = ubicacionService.buscarORegistrarUbicacion(bean.ubicacionPartida());
        Ubicacion ubicacionDestinoSaved = ubicacionService.buscarORegistrarUbicacion(bean.ubicacionDestino());

        ResultadoOrigen resultadoOrigen = resolverResultadoOrigen(bean.resultadoOrigen());
        Operacion operacion = new Operacion(
                cliente,
                ubicacionPartidaSaved,
                ubicacionDestinoSaved,
                codigoOperacion,
                bean.fechaRecojo(),
                java.util.UUID.randomUUID().toString(),
                resultadoOrigen.metodo()
        );
        Operacion registrada = operacionRepository.saveAndFlush(operacion);
        return entityToResponse(registrada);
    }

    @Override
    @Transactional
    public OperacionDTOResponse actualizar(OperacionDTORequest bean, Long operacionId, Long usuarioId) {
        Operacion operacion = operacionRepository
                .findByIdAndCodigoOperacion_Usuario_Id(operacionId, usuarioId)
                .orElseThrow(() -> new NotFoundException("Operación con ID: " + operacionId + " no encontrada"));

        if (!operacion.getCodigoOperacion().getId().equals(bean.idCodigo())) {
            throw new BadRequestException("No se puede cambiar el código de una operación registrada");
        }

        Cliente cliente = clienteRepository
                .findById(bean.idCliente())
                .orElseThrow(() -> new NotFoundException("Cliente con ID: " + bean.idCliente() + " no encontrado"));
        Ubicacion ubicacionPartida = ubicacionService.buscarORegistrarUbicacion(bean.ubicacionPartida());
        Ubicacion ubicacionDestino = ubicacionService.buscarORegistrarUbicacion(bean.ubicacionDestino());
        ResultadoOrigen resultadoOrigen = resolverResultadoOrigen(bean.resultadoOrigen());

        aplicarDatosEditables(operacion, bean, cliente, ubicacionPartida, ubicacionDestino, resultadoOrigen);
        Operacion operacionSaved = operacionRepository.saveAndFlush(operacion);

        // Manejar notificaciones
        boolean estabaProgramada = operacion.getEstado() == EstadoOperacion.PROGRAMADO;

        boolean cambioRelevante =
                !Objects.equals(operacion.getFechaRecojoProgramado(), operacionSaved.getFechaRecojoProgramado())
                        || !Objects.equals(operacion.getPartida(), operacionSaved.getPartida())
                        || !Objects.equals(operacion.getDestino(), operacionSaved.getDestino());

        // Solo se avisa si el conductor ya sabía del servicio
        if (estabaProgramada && cambioRelevante) {
            publicar(operacion.getId(), TipoNotificacion.SERVICIO_MODIFICADO, idsConductores(operacion));
        }
        return entityToResponse(operacionSaved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperacionListarDTOResponse> listar(String busqueda, LocalDate fechaInicio, LocalDate fechaFin, List<String> placas, List<EstadoOperacion> estados) {
        Specification<Operacion> spec = OperacionSpecification.filtrar(busqueda,fechaInicio,fechaFin,placas,estados);
        return operacionRepository.findAll(spec).stream()
                .map(this::entityToListarResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OperacionCompletaDTOResponse buscarXId(Long id) {
        Operacion operacion = operacionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Operación con ID: " + id + " no encontrada"));
        return entityToDetalleResponse(operacion);
    }

    // METODOS DE NOTIFICACION
    @Override
    @Transactional
    public void programarOperacion(Long idOperacion) {
        Operacion operacion = operacionRepository.findById(idOperacion)
                .orElseThrow(() -> new NotFoundException("Operación con ID: " + idOperacion + " no encontrada"));

        if (operacion.getEstado() != EstadoOperacion.CON_FLOTA) {
            throw new BadRequestException("La operación debe tener una flota asignada y no estar programada para poder programarse");
        }

        Flota flota = operacion.getFlota();
        if (flota == null || flota.getDetalles().isEmpty()) {
            throw new BadRequestException("La operación no tiene detalles de flota para programar");
        }

        List<Viaje> viajes = flota.getDetalles().stream()
                .filter(detalle -> detalle.getConductor().getTipoConductor() == TipoConductor.INTERNO)
                .map(detalle -> {
                    Viaje viaje = new Viaje();
                    viaje.setFlotaDetalle(detalle);
                    return viaje;
                })
                .toList();

        try {
            if (!viajes.isEmpty()) {
                viajeRepository.saveAllAndFlush(viajes);
            }
            operacion.setEstado(EstadoOperacion.PROGRAMADO);
            operacionRepository.saveAndFlush(operacion);
        } catch (DataAccessException e) {
            throw new BadRequestException(
                    "No se pudo registrar los viajes ni programar la operación. No se realizaron cambios.",
                    e
            );
        }

        publicar(operacion.getId(), TipoNotificacion.SERVICIO_PROGRAMADO, idsConductores(operacion));
    }

    @Override
    @Transactional
    public void cancelarOperacion(Long id, String observacion) {
        //Buscamos la operacion por id
        Operacion operacion = operacionRepository.findById(id).orElseThrow(()->new NotFoundException("La operación con ID: " + id + " no ha sido encontrada"));
        EstadoOperacion estado = operacion.getEstado();

        //Validamos que la operación no haya sido cancelada previamente
        if(EstadoOperacion.CANCELADO.equals(estado)){
            throw new BadRequestException("La operación ya ha sido cancelada");
        }

        //Validamos que la operacion sea diferente ha iniciado o terminado
        if(EstadoOperacion.INICIADO.equals(estado) || EstadoOperacion.TERMINADO.equals(estado)){
            throw new BadRequestException("La operación ya ha iniciado o terminado y no puede ser cancelada");
        }

        //Setteamos la observacion
        operacion.setObservacion(observacion);
        operacion.setEstado(EstadoOperacion.CANCELADO);

        //Guardamos los cambios
        operacionRepository.save(operacion);

        // Solo se avisa si el conductor ya sabía del servicio
        if (estado == EstadoOperacion.PROGRAMADO) {
            publicar(operacion.getId(), TipoNotificacion.SERVICIO_CANCELADO, idsConductores(operacion));
        }
    }

    // METODOS HELPERS PUBLICOS

    @Override
    @Transactional(readOnly = true)
    public String buscarCodigoXId(Long id){
        return operacionRepository.buscarCodigoXId(id).orElseThrow(()->new NotFoundException("El codigo de la operación con ID:" + id + " no ha sido encontrado"));
    }

    private ResultadoOrigen resolverResultadoOrigen(ResultadoOrigen resultado) {
        if (resultado.metodo() == null) {
            throw new BadRequestException("El método de resolución del punto de origen es obligatorio");
        }

        if (resultado.metodo() == MetodoResolucion.NO_ENCONTRADO) {
            if (resultado.punto() != null) {
                throw new BadRequestException("Un punto de origen no encontrado no puede incluir un punto");
            }
            return ResultadoOrigen.noEncontrado();
        }

        if (resultado.punto() == null || resultado.punto().getId() == null) {
            throw new BadRequestException("El punto de origen seleccionado es obligatorio");
        }
        PuntoOrigen puntoOrigen = puntoOrigenRepository.findById(resultado.punto().getId())
                .orElseThrow(() -> new NotFoundException(
                        "Punto de origen con ID: " + resultado.punto().getId() + " no encontrado"
                ));
        return new ResultadoOrigen(puntoOrigen, resultado.metodo());
    }

    private void aplicarDatosEditables(
            Operacion operacion,
            OperacionDTORequest bean,
            Cliente cliente,
            Ubicacion partida,
            Ubicacion destino,
            ResultadoOrigen resultadoOrigen
    ) {
        operacion.setCliente(cliente);
        operacion.setPartida(partida);
        operacion.setDestino(destino);
        operacion.setFechaRecojoProgramado(bean.fechaRecojo());
        operacion.setObservacion(bean.observacion() == null || bean.observacion().isBlank()
                ? null
                : bean.observacion().trim());
        operacion.setPuntoOrigen(resultadoOrigen.punto());
        operacion.setMetodoResolucion(resultadoOrigen.metodo());
    }

    // Helper: no publica si no hay conductores
    private void publicar(Long idOperacion, TipoNotificacion tipo, Set<Long> ids) {
        if (!ids.isEmpty()) {
            eventPublisher.publishEvent(new NotificacionOperacionEvent(idOperacion, tipo, ids));
        }
    }

    // Conductores de la flota actual de la operación
    private Set<Long> idsConductores(Operacion op) {
        return flotaRepository.findByOperacion_Id(op.getId())
                .map(f -> f.getDetalles().stream()
                        .map(d -> d.getConductor().getId())
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }
}
