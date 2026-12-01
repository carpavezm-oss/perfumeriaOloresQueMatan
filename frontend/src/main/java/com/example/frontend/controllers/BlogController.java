package com.example.frontend.controllers;
import com.example.frontend.models.BlogModel;
import com.example.frontend.services.BlogService;
import org.springframework.hateoas.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Map;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
@RestController
@RequestMapping("/api/v1/contenido/blogs")
public class BlogController {
    private final BlogService service;
    public BlogController(BlogService service) { this.service = service; }
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<BlogModel>>> findActivos() {
        return ResponseEntity.ok(CollectionModel.of(service.findActivos().stream().map(this::toModel).toList(),linkTo(methodOn(BlogController.class).findActivos()).withSelfRel()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<BlogModel>> findActivo(@PathVariable Long id) { return ResponseEntity.ok(toModel(service.findActivo(id))); }
    @GetMapping("/admin")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<CollectionModel<EntityModel<BlogModel>>> findAll() {
        return ResponseEntity.ok(CollectionModel.of(service.findAll().stream().map(this::toAdminModel).toList(),linkTo(methodOn(BlogController.class).findAll()).withSelfRel()));
    }
    @GetMapping("/admin/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BlogModel>> findById(@PathVariable Long id) { return ResponseEntity.ok(toAdminModel(service.findById(id))); }
    @PostMapping
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BlogModel>> save(@RequestBody BlogModel dato) {
        BlogModel guardado = service.save(dato);
        return ResponseEntity.created(linkTo(methodOn(BlogController.class).findById(guardado.getId())).toUri()).body(toAdminModel(guardado));
    }
    @PutMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BlogModel>> update(@PathVariable Long id,@RequestBody BlogModel dato) { return ResponseEntity.ok(toAdminModel(service.update(id,dato))); }
    @PatchMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BlogModel>> patch(@PathVariable Long id,@RequestBody Map<String,Object> cambios) { return ResponseEntity.ok(toAdminModel(service.patch(id,cambios))); }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
    private EntityModel<BlogModel> toModel(BlogModel dato) { return EntityModel.of(dato,linkTo(methodOn(BlogController.class).findActivo(dato.getId())).withSelfRel(),linkTo(methodOn(BlogController.class).findActivos()).withRel("blogs")); }
    private EntityModel<BlogModel> toAdminModel(BlogModel dato) { return EntityModel.of(dato,linkTo(methodOn(BlogController.class).findById(dato.getId())).withSelfRel(),linkTo(methodOn(BlogController.class).findAll()).withRel("blogs")); }
}
