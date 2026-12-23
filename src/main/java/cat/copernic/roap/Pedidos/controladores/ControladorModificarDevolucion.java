package cat.copernic.roap.Pedidos.controladores;

import cat.copernic.roap.Pedidos.servicios.StockPedidosService;
import cat.copernic.roap.UsuarioConectado;
import cat.copernic.roap.models.Devolucion;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Adrix
 */
@Controller
public class ControladorModificarDevolucion {

    @Autowired
    private StockPedidosService stockPedidosService;

    /**
     * Guarda los cambios de una devolución y ajusta el stock en la diferencia.
     *
     * @param prendaId prenda devuelta
     */
    @PostMapping("/modificardevolucion")
    public String modificarDevolucion(@Valid @ModelAttribute("devolucion") Devolucion devolucion,
            BindingResult error,
            @RequestParam("selector") int prendaId,
            Principal principal,
            RedirectAttributes redirect) {
        String formulario = "redirect:/pedidos/editardevolucion/" + devolucion.getID();
        if (error.hasErrors() || devolucion.getCantidad() <= 0) {
            redirect.addFlashAttribute("error", "Revisa los datos: la cantidad tiene que ser mayor que 0.");
            return formulario;
        }
        devolucion.setPrendaId(prendaId);
        try {
            stockPedidosService.modificarDevolucion(devolucion, UsuarioConectado.nombreDe(principal));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return formulario;
        }
        return "redirect:/pedidos/gestiondevolucion";
    }
}
