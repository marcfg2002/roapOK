package cat.copernic.roap.ERP;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Ruta antigua de "modificar usuario", que cargaba siempre un usuario de pruebas.
 * La edición se hace desde /gestionusers/editaruser/{DNI}.
 */
@Controller
public class ControladorModificarUser {

    @GetMapping("/gestionusers/modifyuser")
    public String inici() {
        return "redirect:/gestionusers";
    }
}
