package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.ClienteResponse;
import cl.nutrivida.nutrivida_backend.dto.LoginRequest;
import cl.nutrivida.nutrivida_backend.dto.LoginResponse;
import cl.nutrivida.nutrivida_backend.exception.CredencialesInvalidasException;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import cl.nutrivida.nutrivida_backend.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final ClienteRepository clientes;
    private final PasswordEncoder codificador;
    private final TokenService tokens;

    public AuthService(ClienteRepository clientes, PasswordEncoder codificador, TokenService tokens) {
        this.clientes = clientes;
        this.codificador = codificador;
        this.tokens = tokens;
    }

    /**
     * Valida correo y contraseña y entrega un token. Si el usuario venía de la versión anterior
     * (contraseña en texto plano), la clave se cifra en este primer ingreso.
     */
    @Transactional
    public LoginResponse login(LoginRequest datos) {
        Cliente cliente = clientes.findByCorreoIgnoreCase(datos.correo().trim())
                .orElseThrow(CredencialesInvalidasException::new);

        if (esHash(cliente.getPassword())) {
            if (!codificador.matches(datos.password(), cliente.getPassword())) {
                throw new CredencialesInvalidasException();
            }
        } else {
            if (!datos.password().equals(cliente.getPassword())) {
                throw new CredencialesInvalidasException();
            }
            cliente.setPassword(codificador.encode(datos.password()));
            clientes.save(cliente);
        }

        return new LoginResponse(tokens.generar(cliente), "Bearer", tokens.getDuracionMs(),
                ClienteResponse.desde(cliente));
    }

    private boolean esHash(String clave) {
        return clave != null && (clave.startsWith("$2a$") || clave.startsWith("$2b$") || clave.startsWith("$2y$"));
    }
}
