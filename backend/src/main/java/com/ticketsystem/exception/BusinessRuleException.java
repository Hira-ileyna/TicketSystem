package com.ticketsystem.exception;

/** EN: Thrown when an operation violates a domain business rule (e.g. claiming an already-assigned ticket). / TR: Bir işlem, iş kuralını ihlal ettiğinde fırlatılır (örn. zaten atanmış bir ticket'ı üstlenmeye çalışmak). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
