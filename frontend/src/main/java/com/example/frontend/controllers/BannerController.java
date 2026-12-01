package com.example.frontend.controllers;
import com.example.frontend.models.BannerModel;
import com.example.frontend.services.BannerService;
import org.springframework.hateoas.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Map;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
@RestController
@RequestMapping("/api/v1/contenido/banners")
public class BannerController {
    private final BannerService service;
    public BannerController(BannerService service) { this.service = service; }
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<BannerModel>>> findActivos() {
        return ResponseEntity.ok(CollectionModel.of(service.findActivos().stream().map(this::toModel).toList(),linkTo(methodOn(BannerController.class).findActivos()).withSelfRel()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<BannerModel>> findActivo(@PathVariable Long id) { return ResponseEntity.ok(toModel(service.findActivo(id))); }
    @GetMapping("/admin")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<CollectionModel<EntityModel<BannerModel>>> findAll() {
        return ResponseEntity.ok(CollectionModel.of(service.findAll().stream().map(this::toAdminModel).toList(),linkTo(methodOn(BannerController.class).findAll()).withSelfRel()));
    }
    @GetMapping("/admin/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BannerModel>> findById(@PathVariable Long id) { return ResponseEntity.ok(toAdminModel(service.findById(id))); }
    @PostMapping
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BannerModel>> save(@RequestBody BannerModel dato) {
        BannerModel guardado = service.save(dato);
        return ResponseEntity.created(linkTo(methodOn(BannerController.class).findById(guardado.getId())).toUri()).body(toAdminModel(guardado));
    }
    @PutMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BannerModel>> update(@PathVariable Long id,@RequestBody BannerModel dato) { return ResponseEntity.ok(toAdminModel(service.update(id,dato))); }
    @PatchMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<EntityModel<BannerModel>> patch(@PathVariable Long id,@RequestBody Map<String,Object> cambios) { return ResponseEntity.ok(toAdminModel(service.patch(id,cambios))); }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name="BearerAuth")
    public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
    private EntityModel<BannerModel> toModel(BannerModel dato) { return EntityModel.of(dato,linkTo(methodOn(BannerController.class).findActivo(dato.getId())).withSelfRel(),linkTo(methodOn(BannerController.class).findActivos()).withRel("banners")); }
    private EntityModel<BannerModel> toAdminModel(BannerModel dato) { return EntityModel.of(dato,linkTo(methodOn(BannerController.class).findById(dato.getId())).withSelfRel(),linkTo(methodOn(BannerController.class).findAll()).withRel("banners")); }
}
