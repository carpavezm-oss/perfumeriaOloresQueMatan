package com.example.backend.services;

import com.example.backend.dto.*;
import com.example.backend.models.*;
import com.example.backend.repositories.BoletaRepository;
import com.example.backend.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;

@Service
public class BoletaService {

    private final BoletaRepository repository;
    private final ProductoClient productos;
    private final ComunaClient comunas;
    private final TransactionTemplate tx;

    public BoletaService(
            BoletaRepository repository,
            ProductoClient productos,
            ComunaClient comunas,
            TransactionTemplate tx) {

        this.repository = repository;
        this.productos = productos;
        this.comunas = comunas;
        this.tx = tx;
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> findAll(String correo, boolean admin) {
        return (admin
                ? repository.findAllByOrderByIdDesc()
                : repository.findByCorreoOrderByIdDesc(correo))
                .stream()
                .map(BoletaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse findById(
            Long id, String correo, boolean admin) {

        BoletaModel b = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Boleta no encontrada"));

        if (!admin && !b.getCorreo().equals(correo)) {
            throw new ResourceNotFoundException("Boleta no encontrada");
        }

        return BoletaResponse.from(b);
    }

    public BoletaResponse comprar(String correo, CompraRequest request) {

        String referencia;

        try {
            referencia = UUID.fromString(request.referencia()).toString();
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Referencia UUID no valida");
        }

        Map<Long, Integer> cantidades = new TreeMap<>();

        for (var item : request.productos()) {
            if (cantidades.putIfAbsent(
                    item.productoId(), item.cantidad()) != null) {
                throw new IllegalArgumentException(
                        "No repitas productos en la compra");
            }
        }

        Long id;

        try {
            id = tx.execute(s ->
                    crear(correo, referencia, cantidades, request));
        } catch (DataIntegrityViolationException e) {
            id = tx.execute(s ->
                    repository.findByCorreoAndReferencia(correo, referencia)
                            .orElseThrow(() -> e)
                            .getId());
        }

        final Long boletaId = id;

        return tx.execute(s -> {

            BoletaModel b = repository.bloquear(boletaId).orElseThrow();

            Map<Long, Integer> original = new TreeMap<>();

            b.getDetalles().forEach(d ->
                    original.put(d.getProductoId(), d.getCantidad()));

            if (!original.equals(cantidades)
                    || !Objects.equals(
                            b.getCalleEnvio(), request.calle().trim())
                    || !Objects.equals(
                            b.getNumeroEnvio(), request.numero().trim())
                    || !Objects.equals(
                            b.getComunaEnvioId(), request.comunaId())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La referencia ya corresponde a otra compra");
            }

            if ("CONFIRMADA".equals(b.getEstado())) {
                return BoletaResponse.from(b);
            }

            var r = productos.reservar(
                    new ProductoClient.Reserva(
                            b.getOperacion(),
                            correo,
                            request.productos()
                    )
            );

            Map<Long, ProductoClient.Linea> lineas = new HashMap<>();

            for (var l : r.productos()) {
                if (lineas.putIfAbsent(l.productoId(), l) != null) {
                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Respuesta de stock duplicada");
                }
            }

            if (!lineas.keySet().equals(original.keySet())) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Respuesta de stock incompleta");
            }

            long total = 0;

            for (var d : b.getDetalles()) {

                var l = lineas.get(d.getProductoId());

                if (!Objects.equals(l.cantidad(), d.getCantidad())
                        || l.precio() == null
                        || l.precio() <= 0
                        || l.nombre() == null) {

                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Respuesta de stock invalida");
                }

                d.setNombreProducto(l.nombre());
                d.setPrecioUnitario(l.precio());
                d.setSubtotal((long) l.precio() * d.getCantidad());

                total = Math.addExact(total, d.getSubtotal());
            }

            b.setUsuarioId(r.usuarioId());
            b.setTotal(total);
            b.setEstado("CONFIRMADA");

            return BoletaResponse.from(repository.saveAndFlush(b));
        });
    }

    private Long crear(
            String correo,
            String referencia,
            Map<Long, Integer> cantidades,
            CompraRequest request) {

        var previa = repository.findByCorreoAndReferencia(
                correo, referencia);

        if (previa.isPresent()) {
            return previa.get().getId();
        }

        var comuna = comunas.buscar(request.comunaId());

        BoletaModel b = new BoletaModel();

        b.setCorreo(correo);
        b.setReferencia(referencia);
        b.setOperacion(UUID.randomUUID().toString());
        b.setFecha(Instant.now());
        b.setEstado("PENDIENTE");

        b.setCalleEnvio(request.calle().trim());
        b.setNumeroEnvio(request.numero().trim());
        b.setComunaEnvioId(comuna.id());
        b.setComunaEnvio(comuna.nombre());
        b.setRegionEnvio(comuna.region().nombre());

        cantidades.forEach((id, cantidad) -> {

            DetalleBoletaModel d = new DetalleBoletaModel();

            d.setBoleta(b);
            d.setProductoId(id);
            d.setCantidad(cantidad);

            b.getDetalles().add(d);
        });

        return repository.saveAndFlush(b).getId();
    }
}