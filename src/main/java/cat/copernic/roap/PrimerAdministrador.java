package cat.copernic.roap;

import cat.copernic.roap.DAO.UsuarioDAO;
import cat.copernic.roap.models.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Crea el primer administrador en una instalación nueva. Los usuarios solo los puede crear un administrador,
 * así que el primero sale de las variables de entorno ADMIN_DNI y ADMIN_PASSWORD. Si ya hay algún usuario
 * no hace nada: no sirve para cambiar contraseñas ni para añadir administradores.
 */
@Component
@Slf4j
public class PrimerAdministrador implements ApplicationRunner {

    private final UsuarioDAO usuarioDAO;
    private final String dni;
    private final String contrasena;

    public PrimerAdministrador(UsuarioDAO usuarioDAO, @Value("${ADMIN_DNI:}") String dni, @Value("${ADMIN_PASSWORD:}") String contrasena) {
        this.usuarioDAO = usuarioDAO;
        this.dni = dni.trim().toUpperCase();
        this.contrasena = contrasena;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioDAO.count() > 0) {
            return;
        }
        if (dni.isEmpty() || contrasena.isBlank()) {
            log.warn("Todavía no hay usuarios. Arranca con las variables ADMIN_DNI y ADMIN_PASSWORD para crear el administrador.");
            return;
        }
        if (!dni.matches("\\d{8}[A-HJ-NP-TV-Z]")) {
            log.error("ADMIN_DNI no es un DNI válido (8 números y una letra): no se ha creado el administrador.");
            return;
        }
        Usuario admin = new Usuario();
        admin.setDNI(dni);
        admin.setNombre("Administrador");
        admin.setContra(EncriptadorContrasenya.encriptarContrasenya(contrasena));
        admin.setEdat(18);
        admin.setEmail("admin@example.com");
        admin.setTelefono(600000000);
        admin.setDpostal("08000");
        admin.setRol(1);
        usuarioDAO.save(admin);
        log.info("Administrador creado con el DNI {}. Completa sus datos en Usuarios.", dni);
    }
}
