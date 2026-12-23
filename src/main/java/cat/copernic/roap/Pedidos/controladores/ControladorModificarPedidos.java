/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.roap.Pedidos.controladores;

import cat.copernic.roap.DAO.EnvioDAO;
import cat.copernic.roap.DAO.PedidosDAO;
import cat.copernic.roap.DAO.PrendaDAO;
import cat.copernic.roap.DAO.ProductAddedDAO;
import cat.copernic.roap.DAO.ProductoDAO;
import cat.copernic.roap.Encargos.serveis.PrendaService;
import cat.copernic.roap.Pedidos.servicios.PedidosService;
import cat.copernic.roap.Pedidos.servicios.ProductAddService;
import cat.copernic.roap.Pedidos.servicios.ProductosService;
import cat.copernic.roap.UsuarioConectado;
import cat.copernic.roap.models.Pedidos;
import cat.copernic.roap.models.Prenda;
import cat.copernic.roap.models.ProductAdded;
import cat.copernic.roap.models.Producto;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import cat.copernic.roap.Pedidos.servicios.StockPedidosService;
import java.security.Principal;

/**
 *
 * @author Adrix
 */
@Controller
public class ControladorModificarPedidos {
    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosService al controlador    
    private ProductoDAO productodao;
    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosService al controlador    
    private PrendaDAO prendadao;

    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosDAO al controlador
    private PrendaService prendaService;
    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosService al controlador    
    private ProductosService ProductosService;
    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosService al controlador    
    private ProductAddService ProductAddService;
    @Autowired //Anotació que injecta tots els mètodes i possibles dependències de GosService al controlador    
    private PedidosService PedidosService;
    @Autowired
    private StockPedidosService stockPedidosService;
    
    

    @PostMapping("/modificadopedido")
    public String guardarPedido(@ModelAttribute("pedidos") Pedidos pedidos, BindingResult result,
            @RequestParam("selector") int productoId,
            @RequestParam("cantidad") int cantidad,
            Principal principal,
            RedirectAttributes redirect) {
        Prenda prenda = prendadao.findByid(productoId);
        if (prenda == null || cantidad <= 0) {
            redirect.addFlashAttribute("error", "Selecciona una prenda y una cantidad válidas.");
            return "redirect:/pedidos/editarpedidos/" + pedidos.getID();
        }
        try {
            // Devuelve al stock lo que tenía el pedido y descuenta lo nuevo (solo la diferencia real)
            stockPedidosService.modificarLinea(pedidos.getID(), productoId, cantidad, UsuarioConectado.nombreDe(principal));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/editarpedidos/" + pedidos.getID();
        }
        pedidos.setPrecioTotal(prenda.getPrecio() * cantidad);
        PedidosService.addPedidos(pedidos);
        return "redirect:/pedidos/gestionpedidos";
    }
}
