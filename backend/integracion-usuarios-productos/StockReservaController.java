package com.example.usuarios_productos.controllers;
import com.example.usuarios_productos.services.StockReservaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/v1/interno/stock/reservas")
public class StockReservaController {
    private final StockReservaService service;
    public StockReservaController(StockReservaService service) { this.service=service; }
    @PostMapping
    public StockReservaService.Resultado reservar(@RequestBody StockReservaService.Reserva reserva,Authentication auth) {
        if(auth==null || !"backend-ventas".equals(auth.getName()) || auth.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ROLE_VENTAS_INTERNO"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return service.reservar(reserva);
    }
}
