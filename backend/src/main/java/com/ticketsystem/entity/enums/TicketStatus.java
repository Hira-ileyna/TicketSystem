package com.ticketsystem.entity.enums;

/**
 * EN: Lifecycle status of a support ticket.
 * TR: Bir destek ticket'ının yaşam döngüsü durumu.
 */
public enum TicketStatus {
    OPEN,        // EN: Newly created, unassigned / TR: Yeni oluşturuldu, atanmadı
    IN_PROGRESS, // EN: Claimed and being worked on / TR: Üstlenildi ve üzerinde çalışılıyor
    RESOLVED,    // EN: Work completed, pending confirmation / TR: İş tamamlandı, onay bekliyor
    CLOSED       // EN: Finalized / TR: Kapatıldı
}
