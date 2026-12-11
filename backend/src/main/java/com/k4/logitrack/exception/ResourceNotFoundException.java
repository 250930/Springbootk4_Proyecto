package com.k4.logitrack.exception;

//Cuando lo que se busca no existe. Responde 404
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    //Ej: ("Bodega", 5) -> "Bodega con id 5 no encontrado(a)"
    public ResourceNotFoundException(String recurso, Long id) {
        super(recurso + " con id " + id + " no encontrado(a)");
    }
}
