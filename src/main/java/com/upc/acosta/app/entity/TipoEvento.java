package com.upc.acosta.app.entity;

import com.upc.acosta.app.entity.tipos.CodigoEvento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "tb_tipos_evento")
@Getter
@Setter
@NoArgsConstructor
public class TipoEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_evento")
    private Long idTipoEvento;

    @Enumerated(EnumType.STRING)
    @Column(unique = true,nullable = false)
    private CodigoEvento codigo;

    @Column(unique = true,nullable = false)
    private String nombre;

    @Column(name = "es_hito", nullable = false)
    private Boolean esHito;

    @Column(name = "es_final", nullable = false)
    private Boolean esFinal;

    @Column(name = "genera_alerta", nullable = false)
    private Boolean generaAlerta;

    @Column(name = "orden_secuencia")
    private Integer ordenSecuencia;

    @Column(nullable = false)
    private Boolean activo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TipoEvento that = (TipoEvento) o;
        return Objects.equals(idTipoEvento, that.idTipoEvento);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idTipoEvento);
    }
}
