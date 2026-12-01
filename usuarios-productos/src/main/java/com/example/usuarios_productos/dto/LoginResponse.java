package com.example.usuarios_productos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String tipo;
    private String correo;
    private List<String> roles;
}