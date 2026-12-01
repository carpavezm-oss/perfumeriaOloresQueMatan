package com.example.imagenes.controllers;
import com.example.imagenes.dto.*;
import com.example.imagenes.models.ImagenModel;
import com.example.imagenes.services.ImagenService;
import org.springframework.hateoas.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
@RestController
@RequestMapping("/api/v1/imagenes")
public class ImagenController {
    private final ImagenService service;
    public ImagenController(ImagenService service) { this.service=service; }
    @GetMapping
    public CollectionModel<EntityModel<ImagenDto>> findAll() { return coleccion(service.findAll(),linkTo(methodOn(ImagenController.class).findAll()).withSelfRel()); }
    @GetMapping("/producto/{productoId}")
    public CollectionModel<EntityModel<ImagenDto>> findByProducto(@PathVariable Long productoId) { return coleccion(service.findByProducto(productoId),linkTo(methodOn(ImagenController.class).findByProducto(productoId)).withSelfRel()); }
    @GetMapping("/{id}")
    public EntityModel<ImagenDto> findById(@PathVariable Long id) { return modelo(service.findById(id)); }
    @GetMapping("/{id}/contenido")
    public ResponseEntity<byte[]> contenido(@PathVariable Long id) {
        ImagenModel i=service.contenido(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(i.getTipo())).contentLength(i.getTamano()).header("X-Content-Type-Options","nosniff").body(i.getDatos());
    }
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name="BearerAuth")
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EntityModel<ImagenDto>> save(@RequestParam Long productoId,@RequestPart("archivo") MultipartFile archivo) {
        ImagenDto i=service.save(productoId,archivo);
        return ResponseEntity.created(linkTo(methodOn(ImagenController.class).findById(i.id())).toUri()).body(modelo(i));
    }
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name="BearerAuth")
    @PutMapping(value="/{id}", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public EntityModel<ImagenDto> update(@PathVariable Long id,@RequestParam Long productoId,@RequestPart("archivo") MultipartFile archivo) { return modelo(service.update(id,productoId,archivo)); }
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name="BearerAuth")
    @PatchMapping("/{id}")
    public EntityModel<ImagenDto> patch(@PathVariable Long id,@RequestBody ImagenPatch cambios) { return modelo(service.patch(id,cambios.productoId(),cambios.nombre())); }
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name="BearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
    private EntityModel<ImagenDto> modelo(ImagenDto i) { return EntityModel.of(i,linkTo(methodOn(ImagenController.class).findById(i.id())).withSelfRel(),linkTo(methodOn(ImagenController.class).contenido(i.id())).withRel("contenido"),linkTo(methodOn(ImagenController.class).findByProducto(i.productoId())).withRel("producto-imagenes")); }
    private CollectionModel<EntityModel<ImagenDto>> coleccion(List<ImagenDto> lista, Link link) { return CollectionModel.of(lista.stream().map(this::modelo).toList(),link); }
}
