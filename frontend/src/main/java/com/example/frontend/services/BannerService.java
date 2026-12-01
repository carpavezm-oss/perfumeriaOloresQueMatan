package com.example.frontend.services;
import com.example.frontend.models.BannerModel;
import com.example.frontend.repositories.BannerRepository;
import com.example.frontend.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service
@Transactional
public class BannerService {
    private final BannerRepository repository;
    public BannerService(BannerRepository repository) { this.repository = repository; }
    public List<BannerModel> findAll() { return repository.findAll(); }
    public List<BannerModel> findActivos() { return repository.findByActivoTrueOrderByOrdenAscIdAsc(); }
    public BannerModel findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Banner no encontrado")); }
    public BannerModel findActivo(Long id) {
        BannerModel dato = findById(id);
        if (!Boolean.TRUE.equals(dato.getActivo())) throw new ResourceNotFoundException("Banner no encontrado");
        return dato;
    }
    public BannerModel save(BannerModel dato) {
        validar(dato);
        dato.setId(null);
        return repository.save(dato);
    }
    public BannerModel update(Long id, BannerModel dato) {
        BannerModel existente = findById(id);
        validar(dato);
        existente.setTitulo(dato.getTitulo());
        existente.setDescripcion(dato.getDescripcion());
        existente.setImagen(dato.getImagen());
        existente.setEnlace(dato.getEnlace());
        existente.setOrden(dato.getOrden());
        existente.setActivo(dato.getActivo());
        return repository.save(existente);
    }
    public BannerModel patch(Long id, Map<String,Object> cambios) {
        BannerModel existente = findById(id);
        cambios.forEach((campo, valor) -> {
            switch (campo) {
                case "titulo" -> existente.setTitulo(texto(valor, "titulo"));
                case "descripcion" -> existente.setDescripcion(texto(valor, "descripcion"));
                case "imagen" -> existente.setImagen(texto(valor, "imagen"));
                case "enlace" -> existente.setEnlace(texto(valor, "enlace"));
                case "orden" -> existente.setOrden(entero(valor));
                case "activo" -> { if (!(valor instanceof Boolean estado)) throw new IllegalArgumentException("activo debe ser booleano"); existente.setActivo(estado); }
                default -> throw new IllegalArgumentException("Campo no permitido: " + campo);
            }
        });
        validar(existente);
        return repository.save(existente);
    }
    public void delete(Long id) { repository.delete(findById(id)); }
    private void validar(BannerModel dato) {
        if (dato.getTitulo() == null || dato.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es obligatorio");
        if (dato.getTitulo() != null && dato.getTitulo().length() > 200) throw new IllegalArgumentException("titulo supera 200 caracteres");
        if (dato.getDescripcion() != null && dato.getDescripcion().length() > 500) throw new IllegalArgumentException("descripcion supera 500 caracteres");
        if (dato.getImagen() != null && dato.getImagen().length() > 1000) throw new IllegalArgumentException("imagen supera 1000 caracteres");
        validarUrl(dato.getImagen(), "imagen");
        if (dato.getEnlace() != null && dato.getEnlace().length() > 500) throw new IllegalArgumentException("enlace supera 500 caracteres");
        validarUrl(dato.getEnlace(), "enlace");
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
