package cl.nutrivida.nutrivida_backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Reglas de acceso:
 *  - Público: login, registro de pacientes (POST /api/clientes), catálogo (GET /api/productos) y Swagger.
 *  - Paciente autenticado: crear ventas, ver sus ventas (/api/ventas/mias) y su perfil (/api/auth/me).
 *  - ADMIN: todo lo demás (editar catálogo, gestionar clientes y ventas).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain cadenaDeFiltros(HttpSecurity http, TokenService tokens) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // API sin sesión ni cookies
            .cors(Customizer.withDefaults()) // usa el CorsConfigurationSource de CorsConfig
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e
                    .authenticationEntryPoint((req, res, ex) ->
                            escribir(res, HttpStatus.UNAUTHORIZED, "Debes iniciar sesión para acceder a este recurso"))
                    .accessDeniedHandler((req, res, ex) ->
                            escribir(res, HttpStatus.FORBIDDEN, "No tienes permisos para esta acción")))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/clientes").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/ventas/mias").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/ventas").authenticated()
                .requestMatchers("/api/productos/**", "/api/clientes/**", "/api/ventas/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(new FiltroJwt(tokens), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeClaves() {
        return new BCryptPasswordEncoder();
    }

    // Los mensajes son texto fijo sin comillas, así que se arma el JSON a mano (sin depender de un ObjectMapper)
    private static void escribir(jakarta.servlet.http.HttpServletResponse res, HttpStatus estado, String mensaje)
            throws IOException {
        res.setStatus(estado.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"estado\":" + estado.value()
                + ",\"mensaje\":\"" + mensaje + "\""
                + ",\"fecha\":\"" + LocalDateTime.now() + "\"}");
    }
}
