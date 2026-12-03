package com.upc.acosta.app.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tb_eventos_operacion")
public class EventoOperacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento_operacion")
    private Long id;

    @Column(name = "fecha_hora_evento", nullable = false)
    private LocalDateTime fechaHoraEvento;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitud;

    @Column(name = "observacion", length = 1000)
    private String observacion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "uuid_registro", nullable = false, unique = true, updatable = false)
    private String uuidRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_viaje",nullable = false)
    private Viaje viaje;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_evento", nullable = false)
    private TipoEvento tipoEvento;

    public EventoOperacion(LocalDateTime fechaHoraEvento, BigDecimal latitud, BigDecimal longitud, String uuidRegistro, Viaje viaje, TipoEvento tipoEvento){
        this.fechaHoraEvento = fechaHoraEvento;
        this.latitud = latitud;
        this.longitud = longitud;
        this.uuidRegistro = uuidRegistro;
        this.viaje = viaje;
        this.tipoEvento = tipoEvento;
    }

    //METODO PARA CONFIGURAR LOS VALORES ANTES DE PERSISTIR
    @PrePersist
    private void configurar(){
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EventoOperacion that = (EventoOperacion) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
