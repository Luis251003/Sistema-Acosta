package com.upc.acosta.app.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tb_eventos_operacion_fotos")
public class EventoOperacionFoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento_foto")
    private Long id;

    @Column(name = "nombre_archivo",nullable = false)
    private String nombreArchivo;

    @Column(name = "ruta_archivo",nullable = false)
    private String rutaArchivo;

    @Column(name = "tipo_contenido",nullable = false)
    private String tipoContenido;

    @Column(name = "uuid_registro",unique = true)
    private String uuidRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento_operacion", nullable = false)
    private EventoOperacion eventoOperacion;

    private EventoOperacionFoto(String nombreArchivo, String rutaArchivo, String tipoContenido, String uuidRegistro, EventoOperacion eventoOperacion){
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivo = rutaArchivo;
        this.tipoContenido = tipoContenido;
        this.uuidRegistro = uuidRegistro;
        this.eventoOperacion = eventoOperacion;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EventoOperacionFoto that = (EventoOperacionFoto) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
