package cat.copernic.roap.Inventario.controladores;

import cat.copernic.roap.Encargos.serveis.PrendaService;
import cat.copernic.roap.Inventario.servicios.InventarioService;
import cat.copernic.roap.UsuarioConectado;
import cat.copernic.roap.models.Categorias;
import java.security.Principal;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Módulo de Inventario: stock de todas las prendas, avisos de stock bajo,
 * entradas y salidas de unidades e historial de movimientos.
 * Accesible para administradores y personal de pedidos.
 */
@Controller
public class ControladorInventario {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private PrendaService prendaService;

    @GetMapping("/inventario")
    public String inventario(@RequestParam(value = "q", required = false) String texto,
                             @RequestParam(value = "categoria", required = false) Integer categoria,
                             @RequestParam(value = "bajo", defaultValue = "false") boolean soloStockBajo,
                             Model model) {
        Map<Integer, String> categorias = prendaService.listarCategorias().stream()
                .collect(Collectors.toMap(Categorias::getId, Categorias::getNombre, (a, b) -> a));

        model.addAttribute("prendas", inventarioService.listar(texto, categoria, soloStockBajo));
        model.addAttribute("resumen", inventarioService.resumen());
        model.addAttribute("stockMinimo", inventarioService.getStockMinimo());
        model.addAttribute("categorias", categorias);
        model.addAttribute("movimientos", inventarioService.ultimosMovimientos());
        model.addAttribute("q", texto);
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("bajo", soloStockBajo);
        return "Inventario/Inventario";
    }

    /** Entrada (tipo = entrada) o salida (tipo = salida) de unidades de una prenda. */
    @PostMapping("/inventario/ajustar")
    public String ajustar(@RequestParam("prendaId") int prendaId,
                          @RequestParam("tipo") String tipo,
                          @RequestParam("cantidad") int cantidad,
                          @RequestParam(value = "motivo", required = false) String motivo,
                          Principal principal,
                          RedirectAttributes redirect) {
        if (cantidad <= 0) {
            redirect.addFlashAttribute("error", "La cantidad tiene que ser mayor que 0.");
            return "redirect:/inventario";
        }
        int cambio = "salida".equals(tipo) ? -cantidad : cantidad;
        try {
            var prenda = inventarioService.ajustarStock(prendaId, cambio, motivo, UsuarioConectado.nombreDe(principal));
            redirect.addFlashAttribute("mensaje", "Stock de \"" + prenda.getNombre() + "\" actualizado: "
                    + prenda.getUnidades() + " unidades.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventario";
    }

    /** Historial de movimientos de una prenda concreta. */
    @GetMapping("/inventario/prenda/{id}")
    public String historial(@PathVariable("id") int id, Model model) {
        model.addAttribute("movimientos", inventarioService.movimientosDe(id));
        model.addAttribute("prendaId", id);
        return "Inventario/Historial";
    }
}
