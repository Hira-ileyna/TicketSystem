package com.ticketsystem.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** EN: User representation returned to clients (never includes password). / TR: İstemcilere döndürülen kullanıcı temsili (şifre asla dahil edilmez). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private Long id;
    private String fullName;
    private String email;
    private String role;
    private Long companyId;
    private String companyName;
    private boolean isActive;
    private LocalDateTime createdAt;
    private long openTicketCount; // EN: for employee workload display / TR: çalışan iş yükü görünümü için
}
