package com.example.imagenes.services;

import com.example.imagenes.models.ImagenBlogModel;
import com.example.imagenes.repositories.ImagenBlogRepository;
import com.example.imagenes.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import java.io.IOException;

@Service
@Transactional
public class ImagenBlogService {

    private final ImagenBlogRepository repository;
    private final RestClient blogs;

    public ImagenBlogService(
            ImagenBlogRepository repository,
            @Value("${blogs.url:http://localhost:8083}") String url) {

        this.repository = repository;
        this.blogs = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    public ImagenBlogModel buscar(Long blogId) {
        return repository.findById(blogId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Imagen no encontrada"));
    }

    public void guardar(Long blogId, MultipartFile archivo, String token) {

        if (blogId == null || blogId <= 0) {
            throw new IllegalArgumentException("ID de blog no valido");
        }

        if (archivo == null || archivo.isEmpty()
                || archivo.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "La imagen debe pesar entre 1 byte y 5 MB");
        }

        verificarBlog(blogId, token);

        try {
            byte[] datos = archivo.getBytes();
            String tipo = detectarTipo(datos);
            String nombre = archivo.getOriginalFilename();

            if (nombre == null || nombre.isBlank()
                    || nombre.length() > 255
                    || nombre.contains("/")
                    || nombre.contains("\\")
                    || nombre.chars().anyMatch(c -> c < 32 || c == 127)) {
                throw new IllegalArgumentException(
                        "Nombre de archivo no valido");
            }

            ImagenBlogModel imagen = new ImagenBlogModel();

            imagen.setBlogId(blogId);
            imagen.setNombre(nombre);
            imagen.setTipo(tipo);
            imagen.setTamano((long) datos.length);
            imagen.setDatos(datos);

            repository.save(imagen);

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "No se pudo leer el archivo");
        }
    }

    public void eliminar(Long blogId) {
        repository.deleteById(blogId);
    }

    private void verificarBlog(Long blogId, String token) {
        try {
            blogs.get()
                    .uri("/api/v1/contenido/blogs/admin/{id}", blogId)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new ResourceNotFoundException("Blog no encontrado");
            }

            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo verificar el blog");
        } catch (RestClientException e) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "Microservicio de contenido no disponible");
        }
    }

    private String detectarTipo(byte[] b) {

        if (b.length >= 8 &&
                (b[0] & 255) == 137 &&
                b[1] == 80 &&
                b[2] == 78 &&
                b[3] == 71 &&
                b[4] == 13 &&
                b[5] == 10 &&
                b[6] == 26 &&
                b[7] == 10) {
            return "image/png";
        }

        if (b.length >= 3 &&
                (b[0] & 255) == 255 &&
                (b[1] & 255) == 216 &&
                (b[2] & 255) == 255) {
            return "image/jpeg";
        }

        if (b.length >= 12 &&
                b[0] == 'R' &&
                b[1] == 'I' &&
                b[2] == 'F' &&
                b[3] == 'F' &&
                b[8] == 'W' &&
                b[9] == 'E' &&
                b[10] == 'B' &&
                b[11] == 'P') {
            return "image/webp";
        }

        throw new IllegalArgumentException(
                "Solo se permiten imagenes PNG, JPEG o WebP");
    }
}