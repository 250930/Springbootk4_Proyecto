package com.k4.logitrack.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

//Revisa el token de cada peticion y, si es valido, deja al usuario autenticado con su rol
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    //Marca que el token vino malo o vencido (lo usa SecurityErrorHandler para el mensaje)
    public static final String ATRIBUTO_TOKEN_INVALIDO = "jwt_invalido";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        //Verificar que el encabezado exista y que empiece por "Bearer "
        if (header != null && header.startsWith("Bearer ")) {
            //Quitamos el prefijo "Bearer "
            String token = header.substring(7).trim();

            //Validamos el token (firma y expiracion). Si algo falla devuelve null.
            Claims claims = jwtService.validarToken(token);

            if (claims != null && claims.getSubject() != null) {
                String username = claims.getSubject();
                String rol = claims.get(JwtService.CLAIM_ROL, String.class);

                //Spring necesita el prefijo ROLE_ para que funcione hasRole('ADMIN')
                List<SimpleGrantedAuthority> permisos = rol == null
                        ? List.of()
                        : List.of(new SimpleGrantedAuthority("ROLE_" + rol));

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(username, null, permisos);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                request.setAttribute(ATRIBUTO_TOKEN_INVALIDO, true);
            }
        }

        //Siempre se sigue con la cadena; Spring Security decide si la ruta pide token
        chain.doFilter(request, response);
    }
}
