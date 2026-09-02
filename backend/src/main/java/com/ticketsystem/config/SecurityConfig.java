package com.ticketsystem.config;

import com.ticketsystem.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * EN: Central Spring Security configuration - stateless JWT auth, role-based endpoint rules
 *     and CORS setup for the React web client and Flutter mobile client.
 * TR: Merkezi Spring Security yapılandırması - stateless JWT kimlik doğrulama, rol bazlı
 *     endpoint kuralları ve React web istemcisi ile Flutter mobil istemcisi için CORS ayarları.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // EN: enables @PreAuthorize on service/controller methods / TR: servis/controller metotlarında @PreAuthorize kullanımını açar
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    private final JwtProperties jwtProperties; // reserved for future use / ileride kullanım için

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // EN: not needed for stateless JWT API / TR: stateless JWT API için gerekli değil
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(
                    (request, response, authException) -> response.sendError(HttpStatus.UNAUTHORIZED.value())))
            .authorizeHttpRequests(auth -> auth
                    // EN: Public endpoints / TR: Herkese açık uç noktalar
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                    .requestMatchers("/actuator/health").permitAll()

                    // EN: Company (tenant) management is SUPER_ADMIN only
                    // TR: Firma (kiracı) yönetimi sadece SUPER_ADMIN'e açık
                    .requestMatchers("/api/companies/**").hasRole("SUPER_ADMIN")

                    // EN: Everything else requires authentication; fine-grained role checks
                    //     are applied with @PreAuthorize at the controller/service level.
                    // TR: Geri kalan her şey kimlik doğrulama gerektirir; ayrıntılı rol kontrolleri
                    //     controller/service seviyesinde @PreAuthorize ile uygulanır.
                    .anyRequest().authenticated())
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // EN: In production, read this list from app.cors.allowed-origins instead of hardcoding
        // TR: Production'da bu listeyi hardcode etmek yerine app.cors.allowed-origins'ten okuyun
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
