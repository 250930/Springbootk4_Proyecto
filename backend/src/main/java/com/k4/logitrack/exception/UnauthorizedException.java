package com.k4.logitrack.exception;

//Usuario o contrasena incorrectos en el login. Responde 401
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
