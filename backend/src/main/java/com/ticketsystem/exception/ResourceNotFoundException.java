package com.ticketsystem.exception;

/** EN: Thrown when a requested entity does not exist (or is outside tenant scope). / TR: İstenen kayıt bulunamadığında (veya kiracı kapsamı dışındaysa) fırlatılır. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
