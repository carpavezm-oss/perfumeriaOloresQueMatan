package com.example.frontend.models;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "seccion")
public class SeccionModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100, unique = true)
    private String clave;
    @Column(nullable = false, length = 200)
    private String titulo;
    @Column(nullable = false, length = 12000)
    private String contenido;
    @Column(nullable = false)
    private Integer orden = 0;
    @Column(nullable = false)
    private Boolean activo = true;
}
