package com.example.frontend.controllers;
import com.example.frontend.models.SeccionModel;
import com.example.frontend.services.SeccionService;
import org.springframework.hateoas.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Map;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
@RestController
@RequestMapping("/api/v1/contenido/secciones")
public class SeccionController {
    private final SeccionService service;
    public SeccionController(SeccionService service) { this.service = service; }
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<SeccionModel>>> findActivos() {
        return ResponseEntity.ok(CollectionModel.of(service.findActivos().stream().map(this::toModel).toList(),linkTo(methodOn(SeccionController.class).findActivos()).withSelfRel()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<SeccionModel>> findActivo(@PathVariable Long id) { return ResponseEntity.ok(toModel(service.findActivo(id))); }
    @GetMapping("/admin")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<CollectionModel<EntityModel<SeccionModel>>> findAll() {
        return ResponseEntity.ok(CollectionModel.of(service.findAll().stream().map(this::toAdminModel).toList(),linkTo(methodOn(SeccionController.class).findAll()).withSelfRel()));
    }
    @GetMapping("/admin/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<SeccionModel>> findById(@PathVariable Long id) { return ResponseEntity.ok(toAdminModel(service.findById(id))); }
    @PostMapping
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<SeccionModel>> save(@RequestBody SeccionModel dato) {
        SeccionModel guardado = service.save(dato);
        return ResponseEntity.created(linkTo(methodOn(SeccionController.class).findById(guardado.getId())).toUri()).body(toAdminModel(guardado));
    }
    @PutMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<SeccionModel>> update(@PathVariable Long id,@RequestBody SeccionModel dato) { return ResponseEntity.ok(toAdminModel(service.update(id,dato))); }
    @PatchMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<SeccionModel>> patch(@PathVariable Long id,@RequestBody Map<String,Object> cambios) { return ResponseEntity.ok(toAdminModel(service.patch(id,cambios))); }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
    private EntityModel<SeccionModel> toModel(SeccionModel dato) { return EntityModel.of(dato,linkTo(methodOn(SeccionController.class).findActivo(dato.getId())).withSelfRel(),linkTo(methodOn(SeccionController.class).findActivos()).withRel("secciones")); }
    private EntityModel<SeccionModel> toAdminModel(SeccionModel dato) { return EntityModel.of(dato,linkTo(methodOn(SeccionController.class).findById(dato.getId())).withSelfRel(),linkTo(methodOn(SeccionController.class).findAll()).withRel("secciones")); }
}
