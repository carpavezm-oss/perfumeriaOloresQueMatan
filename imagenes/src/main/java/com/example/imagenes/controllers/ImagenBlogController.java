package com.example.imagenes.controllers;

import com.example.imagenes.models.ImagenBlogModel;
import com.example.imagenes.services.ImagenBlogService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/imagenes/blog")
public class ImagenBlogController {

    private final ImagenBlogService service;

    public ImagenBlogController(ImagenBlogService service) {
        this.service = service;
    }

    @GetMapping("/{blogId}/contenido")
    public ResponseEntity<byte[]> contenido(
            @PathVariable Long blogId) {

        ImagenBlogModel imagen = service.buscar(blogId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imagen.getTipo()))
                .contentLength(imagen.getTamano())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noCache())
                .body(imagen.getDatos());
    }

    @SecurityRequirement(name = "BearerAuth")
    @PutMapping(value = "/{blogId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> guardar(
            @PathVariable Long blogId,
            @RequestPart("archivo") MultipartFile archivo,
            JwtAuthenticationToken auth) {

        service.guardar(
                blogId,
                archivo,
                auth.getToken().getTokenValue());

        return ResponseEntity.noContent().build();
    }

    @SecurityRequirement(name = "BearerAuth")
    @DeleteMapping("/{blogId}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long blogId) {

        service.eliminar(blogId);

        return ResponseEntity.noContent().build();
    }
}