package com.example.frontend.services;
import com.example.frontend.models.BlogModel;
import com.example.frontend.repositories.BlogRepository;
import com.example.frontend.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service
@Transactional
public class BlogService {
    private final BlogRepository repository;
    public BlogService(BlogRepository repository) { this.repository = repository; }
    public List<BlogModel> findAll() { return repository.findAll(); }
    public List<BlogModel> findActivos() { return repository.findByActivoTrueOrderByFechaDescIdDesc(); }
    public BlogModel findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog no encontrado")); }
    public BlogModel findActivo(Long id) {
        BlogModel dato = findById(id);
        if (!Boolean.TRUE.equals(dato.getActivo())) throw new ResourceNotFoundException("Blog no encontrado");
        return dato;
    }
    public BlogModel save(BlogModel dato) {
        validar(dato);
        dato.setId(null);
        return repository.save(dato);
    }
    public BlogModel update(Long id, BlogModel dato) {
        BlogModel existente = findById(id);
        validar(dato);
        existente.setTitulo(dato.getTitulo());
        existente.setResumen(dato.getResumen());
        existente.setContenido(dato.getContenido());
        existente.setAutor(dato.getAutor());
        existente.setImagen(dato.getImagen());
        existente.setFecha(dato.getFecha());
        existente.setActivo(dato.getActivo());
        return repository.save(existente);
    }
    public BlogModel patch(Long id, Map<String,Object> cambios) {
        BlogModel existente = findById(id);
        cambios.forEach((campo, valor) -> {
            switch (campo) {
                case "titulo" -> existente.setTitulo(texto(valor, "titulo"));
                case "resumen" -> existente.setResumen(texto(valor, "resumen"));
                case "contenido" -> existente.setContenido(texto(valor, "contenido"));
                case "autor" -> existente.setAutor(texto(valor, "autor"));
                case "imagen" -> existente.setImagen(texto(valor, "imagen"));
                case "fecha" -> existente.setFecha(fecha(valor));
                case "activo" -> { if (!(valor instanceof Boolean estado)) throw new IllegalArgumentException("activo debe ser booleano"); existente.setActivo(estado); }
                default -> throw new IllegalArgumentException("Campo no permitido: " + campo);
            }
        });
        validar(existente);
        return repository.save(existente);
    }
    public void delete(Long id) { repository.delete(findById(id)); }
    private void validar(BlogModel dato) {
        if (dato.getTitulo() == null || dato.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es obligatorio");
        if (dato.getTitulo() != null && dato.getTitulo().length() > 200) throw new IllegalArgumentException("titulo supera 200 caracteres");
        if (dato.getResumen() == null || dato.getResumen().isBlank()) throw new IllegalArgumentException("resumen es obligatorio");
        if (dato.getResumen() != null && dato.getResumen().length() > 500) throw new IllegalArgumentException("resumen supera 500 caracteres");
        if (dato.getContenido() == null || dato.getContenido().isBlank()) throw new IllegalArgumentException("contenido es obligatorio");
        if (dato.getContenido() != null && dato.getContenido().length() > 12000) throw new IllegalArgumentException("contenido supera 12000 caracteres");
        if (dato.getAutor() == null || dato.getAutor().isBlank()) throw new IllegalArgumentException("autor es obligatorio");
        if (dato.getAutor() != null && dato.getAutor().length() > 150) throw new IllegalArgumentException("autor supera 150 caracteres");
        if (dato.getImagen() != null && dato.getImagen().length() > 1000) throw new IllegalArgumentException("imagen supera 1000 caracteres");
        validarUrl(dato.getImagen(), "imagen");
        if (dato.getFecha() == null) throw new IllegalArgumentException("fecha obligatoria");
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
