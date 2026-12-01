package com.example.backend;
import com.example.backend.dto.BoletaResponse;
import com.example.backend.models.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BoletaResponseTest {
    @Test void conservaDatosDeCompra() {
        BoletaModel b=new BoletaModel(); b.setId(1L); b.setEstado("CONFIRMADA"); b.setTotal(59980L);
        DetalleBoletaModel d=new DetalleBoletaModel(); d.setProductoId(7L); d.setCantidad(2); d.setPrecioUnitario(29990); d.setSubtotal(59980L); b.getDetalles().add(d);
        var r=BoletaResponse.from(b);
        assertEquals(59980L,r.total().longValue()); assertEquals(7L,r.detalles().get(0).productoId().longValue()); assertEquals(2,r.detalles().get(0).cantidad().intValue());
    }
}
