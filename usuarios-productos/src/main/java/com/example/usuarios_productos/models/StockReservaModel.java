package com.example.usuarios_productos.models;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;
@Entity @Table(name="stock_reserva")
@Getter @Setter @NoArgsConstructor
public class StockReservaModel {
    @Id @Column(length=36) private String operacion;
    @Column(nullable=false) private String correo;
    @Column(nullable=false) private Long usuarioId;
    @ElementCollection @CollectionTable(name="stock_reserva_detalle",joinColumns=@JoinColumn(name="operacion"))
    private List<Linea> productos=new ArrayList<>();
    @Embeddable @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class Linea {
        private Long productoId;
        private String nombre;
        private Integer cantidad;
        private Integer precio;
    }
}
