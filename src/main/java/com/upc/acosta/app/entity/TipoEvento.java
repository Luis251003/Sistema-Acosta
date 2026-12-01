package com.upc.acosta.app.entity;

import com.upc.acosta.app.entity.tipos.CodigoEvento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_tipo_eventos")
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

//    @Column(name = "cambia_estado_a")
//    private CodigoEvento cambio;

    @Column(nullable = false)
    private Boolean activo;

}
