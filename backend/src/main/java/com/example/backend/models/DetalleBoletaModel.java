package com.example.backend.models;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="detalle_boleta")
@Getter @Setter @NoArgsConstructor
public class DetalleBoletaModel {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="boleta_id") private BoletaModel boleta;
    @Column(nullable=false) private Long productoId;
    @Column(nullable=false) private Integer cantidad;
    private String nombreProducto;
    private Integer precioUnitario;
    private Long subtotal;
}
