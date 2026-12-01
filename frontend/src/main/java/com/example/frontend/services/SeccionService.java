package com.example.frontend.services;
import com.example.frontend.models.SeccionModel;
import com.example.frontend.repositories.SeccionRepository;
import com.example.frontend.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service
@Transactional
public class SeccionService {
    private final SeccionRepository repository;
    public SeccionService(SeccionRepository repository) { this.repository = repository; }
    public List<SeccionModel> findAll() { return repository.findAll(); }
    public List<SeccionModel> findActivos() { return repository.findByActivoTrueOrderByOrdenAscIdAsc(); }
    public SeccionModel findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Seccion no encontrado")); }
    public SeccionModel findActivo(Long id) {
        SeccionModel dato = findById(id);
        if (!Boolean.TRUE.equals(dato.getActivo())) throw new ResourceNotFoundException("Seccion no encontrado");
        return dato;
    }
    public SeccionModel save(SeccionModel dato) {
        validar(dato);
        dato.setId(null);
        return repository.save(dato);
    }
    public SeccionModel update(Long id, SeccionModel dato) {
        SeccionModel existente = findById(id);
        validar(dato);
        existente.setClave(dato.getClave());
        existente.setTitulo(dato.getTitulo());
        existente.setContenido(dato.getContenido());
        existente.setOrden(dato.getOrden());
        existente.setActivo(dato.getActivo());
        return repository.save(existente);
    }
    public SeccionModel patch(Long id, Map<String,Object> cambios) {
        SeccionModel existente = findById(id);
        cambios.forEach((campo, valor) -> {
            switch (campo) {
                case "clave" -> existente.setClave(texto(valor, "clave"));
                case "titulo" -> existente.setTitulo(texto(valor, "titulo"));
                case "contenido" -> existente.setContenido(texto(valor, "contenido"));
                case "orden" -> existente.setOrden(entero(valor));
                case "activo" -> { if (!(valor instanceof Boolean estado)) throw new IllegalArgumentException("activo debe ser booleano"); existente.setActivo(estado); }
                default -> throw new IllegalArgumentException("Campo no permitido: " + campo);
            }
        });
        validar(existente);
        return repository.save(existente);
    }
    public void delete(Long id) { repository.delete(findById(id)); }
    private void validar(SeccionModel dato) {
        if (dato.getClave() == null || dato.getClave().isBlank()) throw new IllegalArgumentException("clave es obligatorio");
        if (dato.getClave() != null && dato.getClave().length() > 100) throw new IllegalArgumentException("clave supera 100 caracteres");
        if (dato.getTitulo() == null || dato.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es obligatorio");
        if (dato.getTitulo() != null && dato.getTitulo().length() > 200) throw new IllegalArgumentException("titulo supera 200 caracteres");
        if (dato.getContenido() == null || dato.getContenido().isBlank()) throw new IllegalArgumentException("contenido es obligatorio");
        if (dato.getContenido() != null && dato.getContenido().length() > 12000) throw new IllegalArgumentException("contenido supera 12000 caracteres");
        if (dato.getOrden() == null || dato.getOrden() < 0) throw new IllegalArgumentException("orden no valido");
        if (dato.getActivo() == null) throw new IllegalArgumentException("activo es obligatorio");
    }
    private String texto(Object valor,String campo) {
        if (valor == null || valor instanceof String) return (String) valor;
        throw new IllegalArgumentException(campo + " debe ser texto");
    }
    private Integer entero(Object valor) {
        if (valor instanceof Integer n) return n;
        throw new IllegalArgumentException("orden debe ser entero");
    }
    private LocalDate fecha(Object valor) {
        try { return LocalDate.parse(texto(valor,"fecha")); } catch (RuntimeException e) { throw new IllegalArgumentException("fecha debe tener formato AAAA-MM-DD"); }
    }
    private void validarUrl(String valor,String campo) {
        if (valor == null || valor.isBlank()) return;
        if (valor.startsWith("/") && !valor.startsWith("//") && !valor.contains("\\")) return;
        try {
            java.net.URI uri = java.net.URI.create(valor);
            if (("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) && uri.getHost() != null && uri.getUserInfo() == null) return;
        } catch (IllegalArgumentException e) { }
        throw new IllegalArgumentException(campo + " debe ser una URL HTTP/HTTPS o ruta local");
    }
}
