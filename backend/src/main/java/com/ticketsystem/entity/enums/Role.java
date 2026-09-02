package com.ticketsystem.entity.enums;

/**
 * EN: Application-wide user roles. Prefixed with ROLE_ to match Spring Security conventions.
 * TR: Uygulama genelindeki kullanıcı rolleri. Spring Security kuralına uygun olarak ROLE_ ön ekiyle tanımlanmıştır.
 */
public enum Role {
    ROLE_SUPER_ADMIN,   // EN: Manages all companies on the platform / TR: Platformdaki tüm firmaları yönetir
    ROLE_COMPANY_ADMIN, // EN: Manages a single company's data / TR: Sadece kendi firmasının verilerini yönetir
    ROLE_EMPLOYEE,      // EN: Handles tickets assigned/claimed / TR: Atanan/üstlenilen ticketlarla ilgilenir
    ROLE_CUSTOMER       // EN: Opens tickets and tracks them / TR: Ticket açar ve takip eder
}
