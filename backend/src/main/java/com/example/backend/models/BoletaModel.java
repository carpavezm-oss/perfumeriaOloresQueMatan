package com.example.backend.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(
    name = "boleta",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"correo", "referencia"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class BoletaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String correo;

    @Column(nullable = false, length = 36)
    private String referencia;

    @Column(nullable = false, length = 36, unique = true)
    private String operacion;

    @Column(nullable = false)
    private Instant fecha;

    @Column(nullable = false, length = 20)
    private String estado;

    private Long usuarioId;

    private Long total;

    @Column(length = 150)
    private String calleEnvio;

    @Column(length = 20)
    private String numeroEnvio;

    private Long comunaEnvioId;

    @Column(length = 100)
    private String comunaEnvio;

    @Column(length = 100)
    private String regionEnvio;

    @OneToMany(
        mappedBy = "boleta",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<DetalleBoletaModel> detalles = new ArrayList<>();
}