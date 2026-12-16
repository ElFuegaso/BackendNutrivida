package cl.nutrivida.nutrivida_backend.config;

import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Al iniciar crea el administrador si todavía no existe (su clave se cifra, por eso no va en una migración SQL). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ClienteRepository clientes;
    private final PasswordEncoder codificador;
    private final String correoAdmin;
    private final String claveAdmin;

    public DatosIniciales(ClienteRepository clientes,
                          PasswordEncoder codificador,
                          @Value("${nutrivida.admin.correo}") String correoAdmin,
                          @Value("${nutrivida.admin.password}") String claveAdmin) {
        this.clientes = clientes;
        this.codificador = codificador;
        this.correoAdmin = correoAdmin;
        this.claveAdmin = claveAdmin;
    }

    @Override
    public void run(String... args) {
        crearAdministrador();
    }

    private void crearAdministrador() {
        String correo = correoAdmin.trim().toLowerCase();
        if (clientes.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        Cliente admin = new Cliente();
        admin.setRun("11111111K");
        admin.setNombre("Administrador NutriVida");
        admin.setCorreo(correo);
        admin.setPassword(codificador.encode(claveAdmin));
        admin.setRegion("Región Metropolitana");
        admin.setComuna("Santiago");
        admin.setObjetivo("Administración");
        admin.setRol(Cliente.ROL_ADMIN);
        clientes.save(admin);
    }
}
