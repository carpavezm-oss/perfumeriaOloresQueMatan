package com.example.frontend.models;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "banner")
public class BannerModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String titulo;
    @Column(nullable = true, length = 500)
    private String descripcion;
    @Column(nullable = true, length = 1000)
    private String imagen;
    @Column(nullable = true, length = 500)
    private String enlace;
    @Column(nullable = false)
    private Integer orden = 0;
    @Column(nullable = false)
    private Boolean activo = true;
}
