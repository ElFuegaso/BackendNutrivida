package cl.nutrivida.nutrivida_backend.controller;

import cl.nutrivida.nutrivida_backend.dto.ClienteResponse;
import cl.nutrivida.nutrivida_backend.dto.LoginRequest;
import cl.nutrivida.nutrivida_backend.dto.LoginResponse;
import cl.nutrivida.nutrivida_backend.service.AuthService;
import cl.nutrivida.nutrivida_backend.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión con JWT")
public class AuthController {

    private final AuthService authService;
    private final ClienteService clienteService;

    public AuthController(AuthService authService, ClienteService clienteService) {
        this.authService = authService;
        this.clienteService = clienteService;
    }

    @Operation(summary = "Iniciar sesión con correo y contraseña")
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @Operation(summary = "Datos del usuario que tiene la sesión iniciada")
    @GetMapping("/me")
    public ClienteResponse me(Authentication autenticacion) {
        return ClienteResponse.desde(clienteService.buscarPorId(Long.valueOf(autenticacion.getName())));
    }
}
