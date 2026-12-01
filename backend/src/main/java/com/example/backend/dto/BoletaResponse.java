package com.example.backend.dto;

import com.example.backend.models.BoletaModel;
import java.time.Instant;
import java.util.List;

public record BoletaResponse(
        Long id,
        String referencia,
        Long usuarioId,
        String correo,
        Instant fecha,
        String estado,
        Long total,
        List<Detalle> detalles,
        String calleEnvio,
        String numeroEnvio,
        Long comunaEnvioId,
        String comunaEnvio,
        String regionEnvio
) {
    public record Detalle(
            Long id,
            Long productoId,
            String nombreProducto,
            Integer cantidad,
            Integer precioUnitario,
            Long subtotal
    ) {}

    public static BoletaResponse from(BoletaModel b) {
        return new BoletaResponse(
                b.getId(),
                b.getReferencia(),
                b.getUsuarioId(),
                b.getCorreo(),
                b.getFecha(),
                b.getEstado(),
                b.getTotal(),
                b.getDetalles().stream().map(d ->
                    new Detalle(
                        d.getId(),
                        d.getProductoId(),
                        d.getNombreProducto(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                    )
                ).toList(),
                b.getCalleEnvio(),
                b.getNumeroEnvio(),
                b.getComunaEnvioId(),
                b.getComunaEnvio(),
                b.getRegionEnvio()
        );
    }
}