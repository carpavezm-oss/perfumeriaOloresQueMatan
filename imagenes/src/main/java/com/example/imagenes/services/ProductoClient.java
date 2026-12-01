
package com.example.imagenes.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.imagenes.exceptions.ResourceNotFoundException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Component
public class ProductoClient {

    private final RestClient client;

    public ProductoClient(@Value("${productos.url}") String url) {
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        client = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public void verificar(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID de producto no valido");
        }

        var auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(auth instanceof JwtAuthenticationToken jwt)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Autenticacion requerida");
        }

        try {
            client.get()
                    .uri("/api/v1/productos/{id}", id)
                    .headers(headers -> headers.setBearerAuth(
                            jwt.getToken().getTokenValue()))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 404) {
                throw new ResourceNotFoundException(
                        "Producto no encontrado");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo verificar el producto");

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Microservicio de productos no disponible");
        }
    }
}
