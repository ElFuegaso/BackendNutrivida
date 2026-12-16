package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.LoginRequest;
import cl.nutrivida.nutrivida_backend.dto.LoginResponse;
import cl.nutrivida.nutrivida_backend.exception.CredencialesInvalidasException;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import cl.nutrivida.nutrivida_backend.security.TokenService;
import cl.nutrivida.nutrivida_backend.util.DatosDePrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ClienteRepository clientes;

    @Mock
    private PasswordEncoder codificador;

    @Mock
    private TokenService tokens;

    @InjectMocks
    private AuthService servicio;

    @Test
    void login_claveCorrectaConHash_devuelveToken() {
        Cliente cliente = DatosDePrueba.cliente(1L, "$2a$hash");
        when(clientes.findByCorreoIgnoreCase(cliente.getCorreo())).thenReturn(Optional.of(cliente));
        when(codificador.matches("1234", "$2a$hash")).thenReturn(true);
        when(tokens.generar(cliente)).thenReturn("token-falso");
        when(tokens.getDuracionMs()).thenReturn(1000L);

        LoginResponse respuesta = servicio.login(new LoginRequest(cliente.getCorreo(), "1234"));

        assertEquals("token-falso", respuesta.token());
        assertEquals("Bearer", respuesta.tipo());
        assertEquals(cliente.getCorreo(), respuesta.usuario().correo());
    }

    @Test
    void login_claveIncorrecta_lanzaCredencialesInvalidas() {
        Cliente cliente = DatosDePrueba.cliente(1L, "$2a$hash");
        when(clientes.findByCorreoIgnoreCase(cliente.getCorreo())).thenReturn(Optional.of(cliente));
        when(codificador.matches("mala", "$2a$hash")).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new LoginRequest(cliente.getCorreo(), "mala")));
        verifyNoInteractions(tokens);
    }

    @Test
    void login_correoInexistente_lanzaCredencialesInvalidas() {
        when(clientes.findByCorreoIgnoreCase("nadie@correo.cl")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new LoginRequest("nadie@correo.cl", "1234")));
    }

    @Test
    void login_claveAntiguaEnTextoPlano_laCifraEnElPrimerIngreso() {
        Cliente cliente = DatosDePrueba.cliente(1L, "1234");
        when(clientes.findByCorreoIgnoreCase(cliente.getCorreo())).thenReturn(Optional.of(cliente));
        when(codificador.encode("1234")).thenReturn("$2a$nuevoHash");
        when(tokens.generar(cliente)).thenReturn("token-falso");
        when(tokens.getDuracionMs()).thenReturn(1000L);

        servicio.login(new LoginRequest(cliente.getCorreo(), "1234"));

        assertEquals("$2a$nuevoHash", cliente.getPassword());
        verify(clientes).save(cliente);
    }

    @Test
    void login_claveAntiguaIncorrecta_noCambiaNada() {
        Cliente cliente = DatosDePrueba.cliente(1L, "1234");
        when(clientes.findByCorreoIgnoreCase(cliente.getCorreo())).thenReturn(Optional.of(cliente));

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new LoginRequest(cliente.getCorreo(), "9999")));
        verify(clientes, never()).save(any());
    }
}
