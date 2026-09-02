package com.ticketsystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * EN: Runs once per request. Extracts the "Bearer <token>" JWT from the Authorization header,
 *     validates it, loads the corresponding UserPrincipal (which carries companyId + role),
 *     and populates the SecurityContext so downstream code can enforce tenant + role rules.
 * TR: Her istekte bir kez çalışır. Authorization header'ındaki "Bearer <token>" JWT'sini alır,
 *     doğrular, ilgili UserPrincipal'ı (companyId + role bilgisini taşıyan) yükler ve
 *     SecurityContext'i doldurarak sonraki katmanların kiracı + rol kurallarını uygulamasını sağlar.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    private static final String HEADER_NAME = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HEADER_NAME);

        if (header == null || !header.startsWith(TOKEN_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(TOKEN_PREFIX.length());

        try {
            if (jwtUtil.isTokenValid(token)) {
                String email = jwtUtil.extractEmail(token);

                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception ex) {
            // EN: Invalid/expired token - leave context unauthenticated, let entry point handle 401
            // TR: Geçersiz/süresi dolmuş token - context'i kimliksiz bırak, 401'i entry point ele alsın
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
