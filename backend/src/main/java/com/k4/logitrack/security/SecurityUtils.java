package com.k4.logitrack.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

//Para saber quien esta logueado (lo usan los movimientos y la auditoria)
public final class SecurityUtils {

    //Cuando no hay nadie logueado, por ejemplo en el registro
    public static final String USUARIO_SISTEMA = "SISTEMA";

    private SecurityUtils() {
    }

    //Devuelve el username del token o "SISTEMA" si no hay sesion
    public static String usernameActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return USUARIO_SISTEMA;
        }
        return auth.getName();
    }
}
