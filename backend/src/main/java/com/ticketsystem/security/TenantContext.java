package com.ticketsystem.security;

import com.ticketsystem.exception.UnauthorizedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * EN: Small helper used across services/controllers to read the currently authenticated
 *     UserPrincipal (id, role, companyId) from the SecurityContext. Centralizing this avoids
 *     repeating SecurityContextHolder boilerplate and casting in every service method.
 * TR: Servis/controller katmanlarında, o anda kimliği doğrulanmış UserPrincipal'ı (id, role,
 *     companyId) SecurityContext'ten okumak için kullanılan küçük yardımcı sınıf. Bu sayede
 *     her servis metodunda SecurityContextHolder tekrarı ve cast işlemleri önlenir.
 */
@Component
public class TenantContext {

    public UserPrincipal getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                : null;

        if (!(principal instanceof UserPrincipal userPrincipal)) {
            throw new UnauthorizedException("No authenticated user found in security context");
        }
        return userPrincipal;
    }

    // EN: Returns the current user's companyId, or throws if SUPER_ADMIN tries to use
    //     a tenant-scoped operation without explicitly targeting a company.
    // TR: Mevcut kullanıcının companyId'sini döner; SUPER_ADMIN bir firma belirtmeden
    //     kiracıya özel bir işlem yapmaya çalışırsa hata fırlatır.
    public Long getCurrentCompanyId() {
        Long companyId = getCurrentUser().getCompanyId();
        if (companyId == null) {
            throw new UnauthorizedException("Current user is not associated with any company");
        }
        return companyId;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public boolean isSuperAdmin() {
        return "ROLE_SUPER_ADMIN".equals(getCurrentUser().getRole());
    }
}
