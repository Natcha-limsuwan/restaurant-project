package ku.restaurant.security;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.http.HttpMethod;
import ku.restaurant.service.CustomUserDetailsService;
import java.util.*;
import org.slf4j.*;

@Configuration
public class SecurityConfig {

    public static final String AUTH_COOKIE_NAME = "__Host-token";

    private static final Logger log =
            LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration c) throws Exception {
        return c.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity h,
            JwtUtil jwt,
            CustomUserDetailsService users,
            @Qualifier("handlerExceptionResolver")
            HandlerExceptionResolver resolver) throws Exception {

        h.cors(c -> c.configurationSource(cors()))
                .csrf(c -> c.disable())
                .sessionManagement(c -> c.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))
                .exceptionHandling(c -> c
                        .authenticationEntryPoint((r, s, e) ->
                                resolver.resolveException(r, s, null, e))
                        .accessDeniedHandler((r, s, e) ->
                                resolver.resolveException(r, s, null, e)))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/signup",
                                "/api/auth/google"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/restaurants/**"
                        ).hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                        .requestMatchers(
                                "/api/restaurants/**",
                                "/admin/**"
                        ).hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated());

        // JWT Authentication Filter
        h.addFilterBefore(
                new JwtCookieAuthFilter(jwt, users, resolver),
                UsernamePasswordAuthenticationFilter.class
        );

        // CSRF Protection Filter
        h.addFilterBefore(
                new CsrfOriginFilter(resolver),
                JwtCookieAuthFilter.class
        );

        // Login Rate Limiting Filter
        h.addFilterBefore(
                new LoginRateLimitFilter(),
                CsrfOriginFilter.class
        );

        // Backend API Rate Limiting Filter (NEW)
        h.addFilterAfter(
                new ApiRateLimitFilter(),
                JwtCookieAuthFilter.class
        );

        return h.build();
    }

    @Bean
    CorsConfigurationSource cors() {

        CorsConfiguration c = new CorsConfiguration();

        c.setAllowedOrigins(List.of("https://localhost:3001"));
        c.setAllowCredentials(true);
        c.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        c.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        UrlBasedCorsConfigurationSource s =
                new UrlBasedCorsConfigurationSource();

        s.registerCorsConfiguration("/**", c);

        return s;
    }
}