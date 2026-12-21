
package com.oeuficient.couvoir_oeuficient.configuration;

import com.oeuficient.couvoir_oeuficient.security.JwtAuthenticationFilter;
import java.util.List;
import com.oeuficient.couvoir_oeuficient.security.SecurityErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final SecurityErrorHandler securityErrorHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                        SecurityErrorHandler securityErrorHandler) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.securityErrorHandler = securityErrorHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(request -> {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(
                    List.of("http://localhost:5173")
                );
                config.setAllowedMethods(
                    List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                );
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true);
                return config;
            }))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Routes publiques
                .requestMatchers(HttpMethod.POST,"/api/auth/login").permitAll()

                // RÈGLES SPÉCIFIQUES : toujours AVANT les règles générales (première correspondance gagnante).
                // La section est vérifiée dans les services (AutorisationService).
                .requestMatchers(HttpMethod.POST, "/api/eclosoirs/*/fin-nettoyage")
                    .hasAnyRole("ADMIN", "RESPONSABLE")
                .requestMatchers(HttpMethod.PATCH, "/api/couvoirs/*/maintenance")
                    .hasAnyRole("ADMIN", "RESPONSABLE")

                // Administration : utilisateurs, rôles et sections
                .requestMatchers("/api/users/**", "/api/roles/**", "/api/sections/**")
                    .hasRole("ADMIN")

                // Annonces : lecture pour les connectés, gestion par ADMIN
                .requestMatchers(HttpMethod.GET, "/api/annonces/**").authenticated()
                .requestMatchers("/api/annonces/**").hasRole("ADMIN")

                // Référentiels : lecture pour les connectés, écriture ADMIN
                .requestMatchers(HttpMethod.GET,
                    "/api/chariots/**", "/api/couvoirs/**", "/api/eclosoirs/**",
                    "/api/especes/**", "/api/lots/**").authenticated()
                .requestMatchers(
                    "/api/chariots/**", "/api/couvoirs/**", "/api/eclosoirs/**",
                    "/api/especes/**", "/api/lots/**").hasRole("ADMIN")

                // Incubations et éclosions : lecture connectés ; écriture ADMIN/RESPONSABLE
                // (section contrôlée dans les services)
                .requestMatchers(HttpMethod.GET, "/api/incubations/**", "/api/eclosions/**")
                    .authenticated()
                .requestMatchers("/api/incubations/**", "/api/eclosions/**")
                    .hasAnyRole("ADMIN", "RESPONSABLE")

                .anyRequest().denyAll()
            )
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler)
            )
            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
