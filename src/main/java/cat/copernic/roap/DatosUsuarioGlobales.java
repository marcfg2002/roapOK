package cat.copernic.roap;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Añade a todas las vistas el nombre y el rol del usuario conectado.
 * La cabecera común (plantillaHeader) los necesita para mostrar los botones de cada rol,
 * y así no depende de que cada controlador se acuerde de añadirlos.
 */
@ControllerAdvice
public class DatosUsuarioGlobales {

    private static Authentication usuarioConectado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || auth instanceof AnonymousAuthenticationToken ? null : auth;
    }

    @ModelAttribute("username")
    public String username() {
        Authentication auth = usuarioConectado();
        return auth == null ? null : UsuarioConectado.nombreDe(auth);
    }

    @ModelAttribute("rolUsuario")
    public String rolUsuario() {
        Authentication auth = usuarioConectado();
        if (auth == null || auth.getAuthorities().isEmpty()) {
            return null;
        }
        return auth.getAuthorities().iterator().next().getAuthority();
    }

    /** Ruta de la página, para marcar en el menú dónde se está. */
    @ModelAttribute("rutaActual")
    public String rutaActual(HttpServletRequest peticion) {
        return peticion.getServletPath();
    }
}
