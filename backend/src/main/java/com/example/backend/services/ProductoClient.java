package com.example.backend.services;
import com.example.backend.dto.CompraRequest;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.client.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
@Component
public class ProductoClient {
    private final RestClient client;
    private final JwtEncoder encoder;
    public ProductoClient(@Value("${productos.url}") String url,@Value("${jwt.secret}") String secret) {
        SimpleClientHttpRequestFactory f=new SimpleClientHttpRequestFactory(); f.setConnectTimeout(3000); f.setReadTimeout(8000);
        client=RestClient.builder().baseUrl(url).requestFactory(f).build();
        encoder=new NimbusJwtEncoder(new ImmutableSecret<>(Base64.getDecoder().decode(secret)));
    }
    public record Reserva(String operacion,String correo,List<CompraRequest.Item> productos) {}
    public record Linea(Long productoId,String nombre,Integer cantidad,Integer precio) {}
    public record Resultado(Long usuarioId,List<Linea> productos) {}
    public Resultado reservar(Reserva reserva) {
        Instant now=Instant.now();
        String token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),JwtClaimsSet.builder().issuer("olores-que-matan").subject("backend-ventas").issuedAt(now).expiresAt(now.plusSeconds(60)).claim("roles",List.of("ROLE_VENTAS_INTERNO")).build())).getTokenValue();
        try {
            Resultado r=client.post().uri("/api/v1/interno/stock/reservas").headers(h->h.setBearerAuth(token)).body(reserva).retrieve().body(Resultado.class);
            if(r==null || r.usuarioId()==null || r.productos()==null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Respuesta de stock incompleta");
            return r;
        } catch(RestClientResponseException e) {
            if(e.getStatusCode().value()==409 || e.getStatusCode().value()==400) throw new ResponseStatusException(HttpStatus.CONFLICT,"Compra rechazada: verifica stock, productos y usuario activo");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"No se pudo confirmar stock; reintenta la misma referencia");
        } catch(RestClientException e) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Servicio de productos no disponible; reintenta la misma referencia"); }
    }
}
