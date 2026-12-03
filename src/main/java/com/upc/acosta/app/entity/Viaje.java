package com.upc.acosta.app.entity;

import com.upc.acosta.app.entity.tipos.EstadoViaje;
import com.upc.acosta.app.entity.tipos.NivelRetraso;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tb_viajes")
public class Viaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_viaje")
    private Long id;

    // Se debe modiciar a not null
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EstadoViaje estado = EstadoViaje.PROGRAMADO;

    @Column(name = "hora_llegada_partida")
    private LocalDateTime horaLlegadaPartida;

    @Column(name = "hora_salida_partida")
    private LocalDateTime horaSalidaPartida;

    @Column(name = "hora_llegada_destino")
    private LocalDateTime horaLlegadaDestino;

    @Column(name = "hora_planificada_llegada")
    private LocalDateTime horaPlanificadaLlegada;

    @Column(name = "eta_actual")
    private LocalDateTime etaActual;

    @Column(name = "retraso_minutos")
    private Integer retrasoMinutos;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_retraso", length = 30)
    private NivelRetraso nivelRetraso = NivelRetraso.A_TIEMPO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_flota_detalle",nullable = false)
    private FlotaDetalle flotaDetalle;

    @PrePersist
    private void configurar() {
        LocalDateTime ahora = LocalDateTime.now();
        this.createdAt = ahora;
        this.updatedAt = ahora;
    }

    @PreUpdate
    private void configurarAntesDeActualizar() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Viaje viaje = (Viaje) o;
        return Objects.equals(id, viaje.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
