package cat.copernic.roap.ERP;

import cat.copernic.roap.DAO.SolicitudContrasenaDAO;
import cat.copernic.roap.DAO.UsuarioDAO;
import cat.copernic.roap.models.SolicitudContrasena;
import cat.copernic.roap.models.Usuario;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Recuperación de contraseña: el usuario introduce su DNI y se crea una petición
 * que el administrador atiende desde "Gestionar usuarios".
 */
@Controller
public class ControladorRememberPassword {

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private SolicitudContrasenaDAO solicitudDAO;

    @GetMapping("/remember")
    public String inici() {
        return "RememberPassword";
    }

    @PostMapping("/remember")
    public String solicitar(@RequestParam("usuario") String dni, RedirectAttributes redirect) {
        String dniLimpio = dni == null ? "" : dni.trim().toUpperCase();
        Usuario usuario = usuarioDAO.findByDNI(dniLimpio);
        if (usuario != null && !solicitudDAO.existsByDni(dniLimpio)) {
            SolicitudContrasena solicitud = new SolicitudContrasena();
            solicitud.setDni(dniLimpio);
            solicitud.setNombre(usuario.getNombre());
            solicitud.setFecha(LocalDateTime.now());
            solicitudDAO.save(solicitud);
        }
        // Mismo mensaje exista o no el usuario, para no revelar qué DNI están registrados
        redirect.addFlashAttribute("mensaje",
                "Si el DNI está registrado, el administrador recibirá tu petición y te asignará una contraseña nueva.");
        return "redirect:/remember";
    }
}
