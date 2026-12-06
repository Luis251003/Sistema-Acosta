package com.upc.acosta.app.service;

import com.upc.acosta.app.dto.EventoDTORequest;
import com.upc.acosta.app.dto.EventoDTOResponse;
import com.upc.acosta.app.dto.EventoItemDTOResponse;
import com.upc.acosta.app.dto.EventoIncidenciaDTORequest;
import com.upc.acosta.app.dto.EventoParadaDTORequest;
import com.upc.acosta.app.dto.EventoTraficoDTORequest;
import com.upc.acosta.app.entity.*;
import com.upc.acosta.app.entity.tipos.CodigoEvento;
import com.upc.acosta.app.entity.tipos.CausaTrafico;
import com.upc.acosta.app.entity.tipos.EstadoOperacion;
import com.upc.acosta.app.entity.tipos.EstadoViaje;
import com.upc.acosta.app.entity.tipos.NivelCongestion;
import com.upc.acosta.app.entity.tipos.MotivoParada;
import com.upc.acosta.app.entity.tipos.TipoIncidencia;
import com.upc.acosta.app.error.BadRequestException;
import com.upc.acosta.app.repository.*;
import com.upc.acosta.app.service.interfaces.IEventoService;
import com.upc.acosta.app.utils.archivos.FotoUtils;
import com.upc.acosta.app.utils.archivos.PoliticaImagen;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class EventoService implements IEventoService {

    private final IEventoRepository eventoRepository;
    private final IViajeRepository viajeRepository;
    private final ITipoEventoRepository tipoEventoRepository;
    private final IEventoFotoRepository eventoFotoRepository;
    private final IOperacionRepository operacionRepository;

    private final FotoUtils fotoUtils;

    private final ArchivoService archivoService;

    public EventoService(IEventoRepository eventoRepository, IViajeRepository viajeRepository, ITipoEventoRepository tipoEventoRepository, IEventoFotoRepository eventoFotoRepository, FotoUtils fotoUtils, ArchivoService archivoService, IOperacionRepository operacionRepository){
        this.eventoRepository = eventoRepository;
        this.viajeRepository = viajeRepository;
        this.tipoEventoRepository = tipoEventoRepository;
        this.eventoFotoRepository = eventoFotoRepository;
        this.fotoUtils = fotoUtils;
        this.archivoService = archivoService;
        this.operacionRepository = operacionRepository;
    }

    // METODOS DE MAPEO

    private EventoOperacion requestToEntity(Viaje viaje, EventoDTORequest request, TipoEvento tipoEvento){
        //Crear entidad de evento
        EventoOperacion eventoOperacion = new EventoOperacion(request.fechaHoraEvento(), request.latitud(), request.longitud(), request.uuidRegistro(), viaje, tipoEvento);
        eventoOperacion.setObservacion(request.observacion() == null || request.observacion().isEmpty() ? null : request.observacion());
        return eventoOperacion;
    }

    private TipoEvento buscarTipoEvento(EventoDTORequest request) {
        return tipoEventoRepository.findByCodigo(request.codigoEvento())
                .orElseThrow(() -> new RuntimeException("Tipo de evento no encontrado"));
    }

    private EventoDTOResponse toDTOResponse(EventoOperacion bean){
        int fotoCount = eventoFotoRepository.countByEventoOperacion_Id(bean.getId());
        return new EventoDTOResponse(
                bean.getId(),
                bean.getTipoEvento().getNombre(),
                bean.getFechaHoraEvento(),
                bean.getLongitud(),
                bean.getLatitud(),
                fotoCount
        );
    }

    // METODOS DE REGISTRO

    @Override
    @Transactional
    public EventoDTOResponse registrarEvento(Long idViaje, EventoDTORequest request, List<MultipartFile> fotos) {
        return registrarEvento(idViaje, request, fotos, null, null, null, null, null);
    }

    @Override
    @Transactional
    public EventoDTOResponse registrarEventoParada(Long idViaje, EventoParadaDTORequest request, List<MultipartFile> fotos) {
        return registrarEvento(
                idViaje,
                new EventoDTORequest(
                        request.codigoEvento(),
                        request.fechaHoraEvento(),
                        request.latitud(),
                        request.longitud(),
                        request.uuidRegistro(),
                        request.observacion()
                ),
                fotos,
                request.motivoParada(),
                null,
                null,
                null,
                null
        );
    }

    @Override
    @Transactional
    public EventoDTOResponse registrarEventoTrafico(Long idViaje, EventoTraficoDTORequest request, List<MultipartFile> fotos) {
        return registrarEvento(
                idViaje,
                new EventoDTORequest(
                        request.codigoEvento(),
                        request.fechaHoraEvento(),
                        request.latitud(),
                        request.longitud(),
                        request.uuidRegistro(),
                        request.observacion()
                ),
                fotos,
                null,
                request.nivelCongestion(),
                request.causaTrafico(),
                null,
                null
        );
    }

    @Override
    @Transactional
    public EventoDTOResponse registrarEventoIncidencia(Long idViaje, EventoIncidenciaDTORequest request, List<MultipartFile> fotos) {
        return registrarEvento(
                idViaje,
                new EventoDTORequest(
                        request.codigoEvento(),
                        request.fechaHoraEvento(),
                        request.latitud(),
                        request.longitud(),
                        request.uuidRegistro(),
                        request.observacion()
                ),
                fotos,
                null,
                null,
                null,
                request.tipoIncidencia(),
                request.puedeContinuar()
        );
    }

    private EventoDTOResponse registrarEvento(
            Long idViaje,
            EventoDTORequest request,
            List<MultipartFile> fotos,
            MotivoParada motivoParada,
            NivelCongestion nivelCongestion,
            CausaTrafico causaTrafico,
            TipoIncidencia tipoIncidencia,
            Boolean puedeContinuar
    ) {

        // 1. Validar registro previo del evento
        validarEventoNoRegistrado(request.uuidRegistro());

        // 2. Validar fotos antes de tocar la BD
        List<MultipartFile> archivos = fotos == null ? List.of() : fotos;
        fotoUtils.validar(archivos, PoliticaImagen.FOTO_EVENTO);

        // 3. Buscar el viaje por ID
        Viaje viaje = viajeRepository.findById(idViaje).orElseThrow(() -> new RuntimeException("Viaje no encontrado"));

        // 4. Validar secuencia y guardar evento
        TipoEvento tipoEvento = buscarTipoEvento(request);
        validarOrdenSecuencia(viaje, tipoEvento);
        EventoOperacion evento = requestToEntity(viaje, request, tipoEvento);
        evento.setMotivoParada(motivoParada);
        evento.setNivelCongestion(nivelCongestion);
        evento.setCausaTrafico(causaTrafico);
        evento.setTipoIncidencia(tipoIncidencia);
        evento.setPuedeContinuar(puedeContinuar);
        EventoOperacion eventoResponse = eventoRepository.save(evento);

        if (CodigoEvento.LLEGADA_ALMACEN.equals(request.codigoEvento())) {
            actualizarEstados(viaje, EstadoViaje.TERMINADO, EstadoOperacion.TERMINADO);
        }

        // 5. Subir fotos; si algo falla, borrar lo ya subido y revertir
        subirFotosEvento(eventoResponse, archivos);

        return toDTOResponse(eventoResponse);
    }

    private void subirFotosEvento(EventoOperacion evento, List<MultipartFile> archivos) {
        List<String> subidas = new ArrayList<>();
        try {
            for (MultipartFile archivo : archivos) {
                String folder = "eventos/%d/%d/%s.%s".formatted(
                        evento.getViaje().getId(),
                        evento.getId(),
                        UUID.randomUUID(),
                        fotoUtils.obtenerExtension(Objects.requireNonNull(archivo.getContentType())));
                String ruta = archivoService.subirFoto(archivo,folder);
                subidas.add(ruta);

                EventoOperacionFoto foto = new EventoOperacionFoto();
                foto.setEventoOperacion(evento);
                foto.setNombreArchivo(archivo.getOriginalFilename());
                foto.setRutaArchivo(ruta);
                foto.setTipoContenido(archivo.getContentType());
                eventoFotoRepository.save(foto);
            }
        } catch (RuntimeException e) {
            subidas.forEach(archivoService::eliminarArchivo);   // compensación
            throw e;                              // el @Transactional hace rollback
        }
    }

    @Override
    @Transactional
    public EventoDTOResponse iniciarViaje(Long idViaje, EventoDTORequest datos) {
        // 1. Validar registro previo del evento
        validarEventoNoRegistrado(datos.uuidRegistro());

        // 2. Buscamos el viaje por id
        Viaje viaje = viajeRepository.findById(idViaje).orElseThrow(() -> new RuntimeException("Viaje no encontrado"));

        // 3. Validar secuencia y guardar evento
        TipoEvento tipoEvento = buscarTipoEvento(datos);
        validarOrdenSecuencia(viaje, tipoEvento);
        EventoOperacion eventoResponse = eventoRepository.save(requestToEntity(viaje, datos, tipoEvento));

        // 4. Modificar los estados
        actualizarEstados(viaje, EstadoViaje.EN_CURSO, EstadoOperacion.INICIADO);

        // 5. Devolvemos datos de respuesta
        return toDTOResponse(eventoResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventoItemDTOResponse> listarEventosXViaje(Long id) {
        List<TipoEvento> hitos = tipoEventoRepository.findByEsHitoTrueOrderByOrdenSecuenciaAsc();
        List<EventoOperacion> eventosRegistrados = eventoRepository.findAllByViaje_IdOrderByFechaHoraEventoAsc(id);

        Map<CodigoEvento, EventoOperacion> eventosPorTipo = new HashMap<>();
        for (EventoOperacion evento : eventosRegistrados) {
            if (evento.getTipoEvento().getEsHito()) {
                eventosPorTipo.put(evento.getTipoEvento().getCodigo(), evento);
            }
        }

        Integer ultimoOrdenRegistrado = hitos.stream()
                .filter(tipo -> eventosPorTipo.containsKey(tipo.getCodigo()))
                .map(TipoEvento::getOrdenSecuencia)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(null);

        List<EventoItemDTOResponse> respuesta = new ArrayList<>();
        boolean actualAsignado = false;
        for (TipoEvento tipo : hitos) {
            EventoOperacion evento = eventosPorTipo.get(tipo.getCodigo());
            String estado;
            if (evento != null) {
                estado = "Completado";
            } else if (!actualAsignado
                    && tipo.getOrdenSecuencia() != null
                    && (ultimoOrdenRegistrado == null || tipo.getOrdenSecuencia() > ultimoOrdenRegistrado)) {
                estado = "Actual";
                actualAsignado = true;
            } else {
                estado = "Pendiente";
            }

            respuesta.add(new EventoItemDTOResponse(
                    tipo.getNombre(),
                    estado,
                    evento == null ? null : evento.getFechaHoraEvento()
            ));
        }
        return respuesta;
    }

    private void validarEventoNoRegistrado(String uuidRegistro) {
        Optional<EventoOperacion> existente = eventoRepository.findByUuidRegistro(uuidRegistro);
        if (existente.isPresent()) {
            throw new BadRequestException("El evento ya ha sido registrado");
        }
    }

    private void validarOrdenSecuencia(Viaje viaje, TipoEvento tipoEvento) {
        Integer ordenSecuencia = tipoEvento.getOrdenSecuencia();
        if (ordenSecuencia == null) {
            return;
        }

        Integer ultimoOrdenRegistrado = eventoRepository.findMaxOrdenSecuenciaByViajeId(viaje.getId());
        if (ultimoOrdenRegistrado != null && ordenSecuencia <= ultimoOrdenRegistrado) {
            throw new BadRequestException("El evento no respeta el orden de secuencia del viaje");
        }
    }

    private void actualizarEstados(Viaje viaje, EstadoViaje estadoViaje, EstadoOperacion estadoOperacion) {
        viaje.setEstado(estadoViaje);
        viajeRepository.save(viaje);

        Operacion operacion = buscarOperacionXViaje(viaje);
        operacion.setEstado(estadoOperacion);
        operacionRepository.save(operacion);
    }

    private Operacion buscarOperacionXViaje(Viaje viaje) {
        Long idOperacion = viaje.getFlotaDetalle().getFlota().getOperacion().getId();
        return operacionRepository.findById(idOperacion).orElseThrow(() -> new RuntimeException("Operación no encontrada"));
    }
}
