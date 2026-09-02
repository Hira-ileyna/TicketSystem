package com.ticketsystem.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** EN: Response returned after successful authentication, including tenant context for the client. / TR: Başarılı kimlik doğrulama sonrası dönen; istemci için kiracı bilgisini de içeren yanıt. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private Long companyId;   // EN: null for SUPER_ADMIN / TR: SUPER_ADMIN için null
    private String companyName;
}
