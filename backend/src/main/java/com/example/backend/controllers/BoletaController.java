package com.example.backend.controllers;
import com.example.backend.dto.*;
import com.example.backend.services.BoletaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.hateoas.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
@RestController
@RequestMapping("/api/v1/boletas")
@SecurityRequirement(name="BearerAuth")
public class BoletaController {
    private final BoletaService service;
    public BoletaController(BoletaService service) { this.service=service; }
    @GetMapping
    public CollectionModel<EntityModel<BoletaResponse>> findAll(Authentication auth) {
        return CollectionModel.of(service.findAll(auth.getName(),admin(auth)).stream().map(this::toModel).toList(),linkTo(methodOn(BoletaController.class).findAll(null)).withSelfRel());
    }
    @GetMapping("/{id}")
    public EntityModel<BoletaResponse> findById(@PathVariable Long id,Authentication auth) { return toModel(service.findById(id,auth.getName(),admin(auth))); }
    @PostMapping
    public ResponseEntity<EntityModel<BoletaResponse>> comprar(@Valid @RequestBody CompraRequest request,Authentication auth) {
        var b=service.comprar(auth.getName(),request);
        return ResponseEntity.created(URI.create(linkTo(methodOn(BoletaController.class).findById(b.id(),null)).withSelfRel().getHref())).body(toModel(b));
    }
    private boolean admin(Authentication auth) {
    return auth.getAuthorities().stream().anyMatch(a ->
        a.getAuthority().equals("ROLE_ADMINISTRADOR") ||
        a.getAuthority().equals("ROLE_VENDEDOR"));
    }
    private EntityModel<BoletaResponse> toModel(BoletaResponse b) { return EntityModel.of(b,linkTo(methodOn(BoletaController.class).findById(b.id(),null)).withSelfRel(),linkTo(methodOn(BoletaController.class).findAll(null)).withRel("boletas")); }
}
