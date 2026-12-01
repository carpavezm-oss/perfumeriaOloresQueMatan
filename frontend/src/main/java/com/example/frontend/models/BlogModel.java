package com.example.frontend.models;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "blog")
public class BlogModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String titulo;
    @Column(nullable = false, length = 500)
    private String resumen;
    @Column(nullable = false, length = 12000)
    private String contenido;
    @Column(nullable = false, length = 150)
    private String autor;
    @Column(nullable = true, length = 1000)
    private String imagen;
    @Column(nullable = false)
    private LocalDate fecha = LocalDate.now();
    @Column(nullable = false)
    private Boolean activo = true;
}
