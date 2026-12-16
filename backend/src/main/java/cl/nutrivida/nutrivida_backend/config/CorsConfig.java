package cl.nutrivida.nutrivida_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/** Permite que el front de NutriVida (Vite, puerto 5173) llame a esta API desde el navegador. */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration reglas = new CorsConfiguration();
        reglas.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        reglas.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        reglas.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource origen = new UrlBasedCorsConfigurationSource();
        origen.registerCorsConfiguration("/api/**", reglas);
        return origen;
    }
}
