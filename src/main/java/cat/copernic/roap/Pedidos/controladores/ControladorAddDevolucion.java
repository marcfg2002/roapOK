package cat.copernic.roap.Pedidos.controladores;

import cat.copernic.roap.Encargos.serveis.PrendaService;
import cat.copernic.roap.Pedidos.servicios.ClienteService;
import cat.copernic.roap.Pedidos.servicios.StockPedidosService;
import cat.copernic.roap.UsuarioConectado;
import cat.copernic.roap.models.Devolucion;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Adrix
 */
@Controller
public class ControladorAddDevolucion {

    @Autowired
    private PrendaService prendaService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private StockPedidosService stockPedidosService;

    /**
     * Muestra el formulario para añadir una devolución.
     */
    @GetMapping("/pedidos/addDevolucion")
    public String inici(Model model, Devolucion devolucion) {
        model.addAttribute("cliente", clienteService.listarCliente());
        model.addAttribute("prendas", prendaService.listarPrenda());
        return "Pedidos/AddDevolucion";
    }

    /**
     * Guarda la devolución y suma sus unidades al stock de la prenda.
     *
     * @param prendaId prenda que devuelve el cliente
     */
    @PostMapping("/guardarDevolucion")
    public String guardarDevolucion(@Valid @ModelAttribute("devolucion") Devolucion devolucion,
            BindingResult error,
            @RequestParam("selector") int prendaId,
            Principal principal,
            RedirectAttributes redirect) {
        if (error.hasErrors() || devolucion.getCantidad() <= 0 || devolucion.getFecha() == null) {
            redirect.addFlashAttribute("error", "Revisa los datos: hacen falta la fecha, el cliente y una cantidad mayor que 0.");
            return "redirect:/pedidos/addDevolucion";
        }
        devolucion.setPrendaId(prendaId);
        devolucion.setEstado("En Devolución");
        try {
            stockPedidosService.registrarDevolucion(devolucion, UsuarioConectado.nombreDe(principal));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/addDevolucion";
        }
        return "redirect:/pedidos/gestiondevolucion";
    }
}
