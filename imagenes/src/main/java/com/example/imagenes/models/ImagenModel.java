package com.example.imagenes.models;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @Entity @Table(name="imagen", indexes=@Index(name="idx_imagen_producto", columnList="producto_id"))
public class ImagenModel {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="producto_id", nullable=false)
    private Long productoId;
    @Column(nullable=false, length=255)
    private String nombre;
    @Column(nullable=false, length=50)
    private String tipo;
    @Column(nullable=false)
    private Long tamano;
    @Lob @Column(nullable=false, columnDefinition="LONGBLOB")
    private byte[] datos;
}
