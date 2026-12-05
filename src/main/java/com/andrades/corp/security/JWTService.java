package com.andrades.corp.security;

import com.andrades.corp.enums.Papel;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class JWTService {
    private final Algorithm algoritmo;
    private final JWTVerifier verificador;
    private final long minutosExpiracao;

    public JWTService(@Value("${app.jwt.secret}") String segredo, @Value("${app.jwt.expiracao-minutos}") long minutosExpiracao){
        if (segredo == null || segredo.length() < 32) throw new IllegalStateException("O JWT SECRET deve ter pelo menos 32 caracteres.");
        algoritmo = Algorithm.HMAC256(segredo);
        verificador = JWT.require(algoritmo).build();
        this.minutosExpiracao = minutosExpiracao;
    }

    public String gerar(Long id, Papel papel) {
        Instant agora = Instant.now();

        Instant momentoExpiracao = agora.plus(minutosExpiracao, ChronoUnit.MINUTES);

        return JWT.create().withSubject(String.valueOf(id))
                .withClaim("papel",papel.name())
                .withIssuedAt(agora)
                .withExpiresAt(momentoExpiracao)
                .sign(algoritmo);
    }

    public Autenticado validar(String token) {
        try {
            DecodedJWT decodificado = verificador.verify(token);
            Long id = Long.parseLong(decodificado.getSubject());

            String papelTexto = decodificado.getClaim("papel").asString();
            if (papelTexto == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido ou expirado.");
            }

            Papel papel = Papel.valueOf(papelTexto);
            return new Autenticado(id, papel);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido ou expirado.");
        }
    }
}
