package com.ticketsystem.dto.company;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** EN: Company representation returned to clients. / TR: İstemcilere döndürülen firma temsili. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponseDTO {
    private Long id;
    private String name;
    private String code;
    private String contactEmail;
    private String phone;
    private boolean isActive;
    private LocalDateTime createdAt;
    private long totalUsers;
    private long totalTickets;
}
