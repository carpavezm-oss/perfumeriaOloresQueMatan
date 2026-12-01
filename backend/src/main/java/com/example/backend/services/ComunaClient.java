package com.example.backend.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ComunaClient {

    private final RestClient client;

    public ComunaClient(@Value("${productos.url}") String url) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        client = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public record Region(Long id, String nombre) {}

    public record Comuna(Long id, String nombre, Region region) {}

    public Comuna buscar(Long id) {
        try {
            Comuna comuna = client.get()
                    .uri("/api/v1/comunas/{id}", id)
                    .retrieve()
                    .body(Comuna.class);

            if (comuna == null || comuna.nombre() == null
                    || comuna.region() == null
                    || comuna.region().nombre() == null) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Informacion de comuna incompleta");
            }

            return comuna;

        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Comuna no encontrada");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo consultar la comuna");

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Servicio de comunas no disponible");
        }
    }
}