package com.k4.logitrack.security;

import com.k4.logitrack.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

//Genera y valida los JWT. La clave sale de la variable de entorno JWT_SECRET
@Service
public class JwtService {

    //Nombre del claim donde se guarda el rol dentro del token
    public static final String CLAIM_ROL = "rol";

    //Clave con la que se firma el token (HS256 exige minimo 32 bytes)
    @Value("${jwt.secret}")
    private String secret;

    //Expiracion en milisegundos (30 minutos)
    @Value("${jwt.expiration-ms}")
    private long expiration;

    private Key key;

    //Al arrancar convierte la clave en una Key. Si es muy corta la app no arranca
    @PostConstruct
    void init() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret (JWT_SECRET) debe tener minimo 32 caracteres");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    //El token lleva el username, el rol, la fecha de creacion, la de expiracion y la firma
    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .setSubject(usuario.getUsername())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .setIssuedAt(ahora)
                .setExpiration(new Date(ahora.getTime() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    //Revisa firma y expiracion. Si algo falla devuelve null
    public Claims validarToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public long getExpiracionEnMinutos() {
        return expiration / 60000;
    }
}
