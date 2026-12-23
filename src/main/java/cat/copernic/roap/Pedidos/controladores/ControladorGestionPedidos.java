/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.roap.Pedidos.controladores;

import cat.copernic.roap.DAO.EnvioDAO;
import cat.copernic.roap.DAO.PedidosDAO;
import cat.copernic.roap.DAO.ProductAddedDAO;
import cat.copernic.roap.Encargos.serveis.PrendaService;
import cat.copernic.roap.Pedidos.servicios.EnvioService;
import cat.copernic.roap.Pedidos.servicios.PedidosService;
import cat.copernic.roap.Pedidos.servicios.ProductAddService;
import cat.copernic.roap.Pedidos.servicios.ProductosService;
import cat.copernic.roap.models.Envio;
import cat.copernic.roap.models.Pedidos;
import cat.copernic.roap.models.ProductAdded;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 *
 * @author Adrix
 */
@Controller
public class ControladorGestionPedidos {

    @Autowired
    private cat.copernic.roap.Pedidos.servicios.ClienteService clienteService;

    @Autowired 
    private EnvioDAO EnvioDAO;
    @Autowired
    private cat.copernic.roap.Pedidos.servicios.StockPedidosService stockPedidosService;

    @Autowired  
    private PedidosService pedidosService;
    
    @Autowired   
    private EnvioService envioService;
    @Autowired   
    private ProductAddedDAO productAddedDAO;
    @Autowired 
    private ProductAddService productAddService;
    @Autowired 
    private PrendaService PrendaService;
    
    /**
     * Método que genera la respuesta para la ruta "/pedidos/gestionpedidos".
     *
     * @param model el modelo utilizado para pasar datos a la vista
     * @return la vista "Pedidos/GestionPedidos"
     */
    @GetMapping("/pedidos/gestionpedidos")
    public String inici(Model model) { //Aquest és el mètode que generarà la resposta (recurs a retornar)
        model.addAttribute("pedidos", pedidosService.listarPedidos());
        model.addAttribute("clientes", clienteService.nombresPorDni());
        //log.info("Executant el controlador Spring MVC"); //Afegeix al log el missatge passat com a paràmetre.
        return "Pedidos/GestionPedidos"; //Retorn de la pàgina Login.html.
    }
    /**
     * Método para eliminar un pedido.
     *
     * @param pedidos el pedido a eliminar
     * @return redirige a la ruta "/pedidos/gestionpedidos"
     */
    @PostMapping("/pedidos/eliminarpedidos/{ID}")
    @org.springframework.transaction.annotation.Transactional
    public String eliminarPedido(Pedidos pedidos, java.security.Principal principal) {

        /*Eliminem el gos passat per paràmetre, al qual li correspón l'idgos de @GetMapping mitjançant 
         *el mètode eliminarGos de la capa de servei.*/
        
        int idpedidos = pedidos.getID();
        // Las unidades del pedido vuelven al stock (queda registrado en el Inventario)
        stockPedidosService.eliminarLinea(idpedidos, cat.copernic.roap.UsuarioConectado.nombreDe(principal));
        Envio envio = EnvioDAO.findByIdpedido(idpedidos);
        if (envio != null) {
            envioService.eliminarEnvio(envio);
        }
        pedidosService.eliminarPedidos(pedidos);
        
        

        return "redirect:/pedidos/gestionpedidos"; //Retornem a la pàgina inicial dels gossos mitjançant redirect
    }
    /**
     * Método para editar un pedido.
     *
     * @param pedidos el pedido a editar
     * @param model   el modelo utilizado para pasar datos a la vista
     * @return la vista "Pedidos/ModificarPedidos"
     */
    @GetMapping("/pedidos/editarpedidos/{ID}")
    public String editarPedido(Pedidos pedidos, Model model) {

        
        /*Cerquem el gos passat per paràmetre, al qual li correspón l'idgos de @GetMapping mitjançant 
         *el mètode cercarGos de la capa de servei.*/
        model.addAttribute("prendas", PrendaService.listarPrenda());
        // Prenda y cantidad actuales, para que el formulario no las cambie sin querer
        model.addAttribute("linea", productAddedDAO.findBypedidoid(pedidos.getID()));
        model.addAttribute("pedidos", pedidosService.buscarPedidos(pedidos));
        

        return "Pedidos/ModificarPedidos"; //Retorna la pàgina amb el formulari de les dades del gos
    }

}
