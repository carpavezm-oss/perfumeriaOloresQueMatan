package com.example.usuarios_productos.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String correo;
    private String password;
}