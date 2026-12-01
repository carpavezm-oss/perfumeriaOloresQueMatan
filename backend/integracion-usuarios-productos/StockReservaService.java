package com.example.usuarios_productos.services;
import com.example.usuarios_productos.models.*;
import jakarta.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class StockReservaService {
    private final EntityManager em;
    public StockReservaService(EntityManager em) { this.em=em; }
    public record Item(Long productoId,Integer cantidad) {}
    public record Reserva(String operacion,String correo,List<Item> productos) {}
    public record Linea(Long productoId,String nombre,Integer cantidad,Integer precio) {}
    public record Resultado(Long usuarioId,List<Linea> productos) {}
    @Transactional
    public Resultado reservar(Reserva r) {
        if(r.operacion()==null || r.correo()==null || r.productos()==null || r.productos().isEmpty() || r.productos().size()>50) throw new IllegalArgumentException("Reserva invalida");
        String operacion=UUID.fromString(r.operacion()).toString();
        Map<Long,Integer> cantidades=new TreeMap<>();
        for(Item i:r.productos()) {
            if(i==null || i.productoId()==null || i.productoId()<=0 || i.cantidad()==null || i.cantidad()<1 || i.cantidad()>1000 || cantidades.putIfAbsent(i.productoId(),i.cantidad())!=null) throw new IllegalArgumentException("Producto o cantidad invalida");
        }
        // Lock the same user first, then products in ID order. Reservation replay is atomic.
        var usuarios=em.createQuery("select u from UsuarioModel u where u.correo=:correo",UsuarioModel.class).setParameter("correo",r.correo()).setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultList();
        if(usuarios.isEmpty()) throw conflicto("Usuario no encontrado");
        UsuarioModel usuario=usuarios.get(0);
        StockReservaModel anterior=em.find(StockReservaModel.class,operacion,LockModeType.PESSIMISTIC_WRITE);
        if(anterior!=null) {
            Map<Long,Integer> original=new TreeMap<>(); anterior.getProductos().forEach(l->original.put(l.getProductoId(),l.getCantidad()));
            if(!anterior.getCorreo().equals(r.correo()) || !original.equals(cantidades)) throw conflicto("Operacion ya utilizada");
            return respuesta(anterior);
        }
        if(!Boolean.TRUE.equals(usuario.getActivo())) throw conflicto("Usuario inactivo");
        StockReservaModel reserva=new StockReservaModel(); reserva.setOperacion(operacion); reserva.setCorreo(r.correo()); reserva.setUsuarioId(usuario.getId());
        for(var item:cantidades.entrySet()) {
            ProductoModel producto=em.find(ProductoModel.class,item.getKey(),LockModeType.PESSIMISTIC_WRITE);
            if(producto==null || !Boolean.TRUE.equals(producto.getActivo()) || producto.getStock()==null || producto.getStock()<item.getValue() || producto.getPrecio()==null || producto.getPrecio()<=0) throw conflicto("Producto no disponible o stock insuficiente: "+item.getKey());
            producto.setStock(producto.getStock()-item.getValue());
            reserva.getProductos().add(new StockReservaModel.Linea(producto.getId(),producto.getNombre(),item.getValue(),producto.getPrecio()));
        }
        em.persist(reserva); em.flush(); return respuesta(reserva);
    }
    private Resultado respuesta(StockReservaModel r) { return new Resultado(r.getUsuarioId(),r.getProductos().stream().map(l->new Linea(l.getProductoId(),l.getNombre(),l.getCantidad(),l.getPrecio())).toList()); }
    private ResponseStatusException conflicto(String mensaje) { return new ResponseStatusException(HttpStatus.CONFLICT,mensaje); }
}
