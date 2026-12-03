/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.roap.Pedidos.controladores;

import cat.copernic.roap.DAO.PrendaDAO;
import cat.copernic.roap.DAO.ProductAddedDAO;
import cat.copernic.roap.DAO.ProductoDAO;
import cat.copernic.roap.Encargos.serveis.PrendaService;
import cat.copernic.roap.Pedidos.servicios.ClienteService;
import cat.copernic.roap.Pedidos.servicios.EnvioService;
import cat.copernic.roap.Pedidos.servicios.PedidosService;
import cat.copernic.roap.Pedidos.servicios.ProductAddService;
import cat.copernic.roap.Pedidos.servicios.ProductosService;
import cat.copernic.roap.models.Envio;
import cat.copernic.roap.models.Pedidos;
import cat.copernic.roap.models.Prenda;
import cat.copernic.roap.models.ProductAdded;
import cat.copernic.roap.models.Producto;
import jakarta.validation.Valid;
import cat.copernic.roap.Pedidos.servicios.StockPedidosService;
import java.security.Principal;
import java.sql.Time;
import java.util.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.validation.BindingResult;
import org.springframework.validation.SmartValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Adrix
 */
@Controller
public class ControladorAddPedidos {

    @Autowired 
    private ProductoDAO productodao;
    @Autowired 
    private ProductAddedDAO productaddeddao;
    @Autowired 
    private PrendaDAO prendadao;
    @Autowired 
    private PedidosService pedidosService;
    @Autowired 
    private PrendaService prendaService;
    @Autowired 
    private ProductosService productoService;
    @Autowired 
    private ClienteService ClienteService;
    @Autowired 
    private ProductAddService ProductAddService;
    @Autowired 
    private EnvioService EnvioService;
    @Autowired
    private StockPedidosService stockPedidosService;
    @Autowired
    private SmartValidator validator;

    /**
     * Método que se ejecuta al acceder a la ruta "/pedidos/addpedido" mediante
     * una solicitud GET. Genera una respuesta al agregar atributos al modelo y
     * devuelve la página "Pedidos/AddPedidos".
     *
     * @param model el modelo utilizado para pasar atributos a la vista
     * @return la cadena de texto que representa la página "Pedidos/AddPedidos"
     */
    @GetMapping("/pedidos/addpedido")
    public String inici(@RequestParam(value = "cliente", required = false) String clienteSeleccionado, Model model) {
        model.addAttribute("clienteSeleccionado", clienteSeleccionado);
        //log.info("Executant el controlador Spring MVC"); //Afegeix al log el missatge passat com a paràmetre.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String rolUsuario = authentication.getAuthorities().iterator().next().getAuthority();
        String username = authentication.getName();
        model.addAttribute("username", username);
        model.addAttribute("rolUsuario", rolUsuario);
        model.addAttribute("cliente", ClienteService.listarCliente());
        model.addAttribute("productos", prendaService.listarPrenda());
        return "Pedidos/AddPedidos"; //Retorn de la pàgina Login.html.
    }

    /**
     * Método que se ejecuta al acceder a la ruta "/guardarPedido" mediante una
     * solicitud POST. Guarda un pedido utilizando los parámetros recibidos y
     * modifica prendas y genera productAdd y envio.
     *
     * @param pedidos el objeto Pedidos a guardar
     * @param prendaId el ID de la prenda seleccionada por el usuario
     * @param cantidad la cantidad de unidades del producto seleccionado
     * @param fecha la fecha del pedido
     * @param horaStr la cadena de texto que representa la hora del pedido (en
     * formato "HH:mm")
     * @param direccion la dirección de envío del pedido
     * @param error objeto Errors para manejar errores de validación
     * @return la cadena de texto de redirección a la ruta "/pedidos"
     * @throws IllegalArgumentException si el valor de "horaStr" no es válido
     */
    @PostMapping("/guardarPedido")
    @Transactional
    public String guardarPedido(@ModelAttribute("pedidos") Pedidos pedidos,
            BindingResult error,
            @RequestParam("selector") int prendaId,
            @RequestParam("cantidad") int cantidad,
            @RequestParam("fecha") @DateTimeFormat(pattern = "yyyy-MM-dd") Date fecha,
            @RequestParam(value = "hora") String horaStr,
            @RequestParam("direccion") String direccion,
            Principal principal,
            RedirectAttributes redirect) {

        Time hora;
        try {
            hora = new Time(new SimpleDateFormat("HH:mm").parse(horaStr).getTime());
        } catch (ParseException e) {
            redirect.addFlashAttribute("error", "La hora no es válida.");
            return "redirect:/pedidos/addpedido";
        }

        Prenda prenda = prendadao.findByid(prendaId);
        if (prenda == null || cantidad <= 0) {
            redirect.addFlashAttribute("error", "Selecciona una prenda y una cantidad válidas.");
            return "redirect:/pedidos/addpedido";
        }
        if (prenda.getUnidades() < cantidad) {
            redirect.addFlashAttribute("error", "No hay suficiente stock de \"" + prenda.getNombre()
                    + "\": quedan " + prenda.getUnidades() + " unidades.");
            return "redirect:/pedidos/addpedido";
        }

        // El vendedor es el usuario conectado (antes estaba fijado a un DNI de pruebas)
        String vendedor = stockPedidosService.dniDe(principal.getName());
        pedidos.setVendedor(vendedor);
        pedidos.setEstado("En proceso");
        pedidos.setPrecioTotal(prenda.getPrecio() * cantidad);
        // Se valida después de rellenar vendedor y precio, que no vienen del formulario
        validator.validate(pedidos, error);
        if (error.hasErrors() || vendedor == null) {
            redirect.addFlashAttribute("error", "Revisa los datos del pedido.");
            return "redirect:/pedidos/addpedido";
        }
        pedidosService.addPedidos(pedidos);

        // Descuenta el stock, lo registra en el Inventario y guarda la línea del pedido
        stockPedidosService.registrarLinea(pedidos.getID(), prendaId, cantidad, principal.getName());

        Envio envio = new Envio();
        envio.setDireccionenvio(direccion);
        envio.setFecha(fecha);
        envio.setHora(hora);
        envio.setIdpedido(pedidos.getID());
        envio.setEstado("En Envio");
        EnvioService.addEnvio(envio);

        return "redirect:/pedidos";
    }
}
