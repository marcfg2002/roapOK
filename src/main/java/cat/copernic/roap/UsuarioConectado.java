package cat.copernic.roap;

import cat.copernic.roap.models.Usuario;
import java.security.Principal;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

/**
 * Usuario que ha iniciado sesión. Se identifica por el DNI, que es único: antes se usaba el nombre y,
 * con dos usuarios llamados igual, los pedidos se asignaban al primero que se encontraba.
 */
public class UsuarioConectado extends User {

    private static final long serialVersionUID = 1L;

    private final String nombre;

    public UsuarioConectado(Usuario usuario) {
        super(usuario.getDNI(), usuario.getContra(), List.of(new SimpleGrantedAuthority(String.valueOf(usuario.getRol()))));
        this.nombre = usuario.getNombre();
    }

    /** Nombre para mostrar en pantalla y en el historial. */
    public String getNombre() {
        return nombre;
    }

    public static String nombreDe(Principal principal) {
        return principal instanceof Authentication auth && auth.getPrincipal() instanceof UsuarioConectado usuario
                ? usuario.getNombre() : principal.getName();
    }
}
