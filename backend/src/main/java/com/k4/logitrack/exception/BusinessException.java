package com.k4.logitrack.exception;

//Cuando no se cumple una regla del negocio (stock insuficiente, capacidad llena...). Responde 400
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
