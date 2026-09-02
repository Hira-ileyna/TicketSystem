package com.ticketsystem.exception;

/** EN: Thrown when trying to create a resource that already exists (e.g. duplicate email/code). / TR: Zaten var olan bir kayıt oluşturulmaya çalışıldığında fırlatılır (örn. tekrarlanan e-posta/kod). */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
