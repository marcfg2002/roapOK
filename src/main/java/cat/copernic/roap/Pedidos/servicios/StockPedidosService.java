package cat.copernic.roap.Pedidos.servicios;

import cat.copernic.roap.DAO.ProductAddedDAO;
import cat.copernic.roap.DAO.UsuarioDAO;
import cat.copernic.roap.Inventario.servicios.InventarioService;
import cat.copernic.roap.models.ProductAdded;
import cat.copernic.roap.models.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mantiene el stock de prendas sincronizado con los pedidos.
 * Cada cambio queda registrado como movimiento en el Inventario.
 */
@Service
public class StockPedidosService {

    @Autowired
    private ProductAddedDAO productAddedDAO;

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private UsuarioDAO usuarioDAO;

    /** DNI del usuario conectado (el login guarda su nombre como identificador). */
    public String dniDe(String nombreUsuario) {
        Usuario u = usuarioDAO.findFirstByNombre(nombreUsuario);
        return u != null ? u.getDNI() : null;
    }

    /** Descuenta el stock y guarda la línea del pedido. */
    @Transactional
    public void registrarLinea(int pedidoId, int prendaId, int cantidad, String usuario) {
        inventarioService.ajustarStock(prendaId, -cantidad, "Pedido #" + pedidoId, usuario);
        ProductAdded linea = new ProductAdded();
        linea.setPedidoid(pedidoId);
        linea.setPrendaid(prendaId);
        linea.setCantidad(cantidad);
        productAddedDAO.save(linea);
    }

    /**
     * Cambia la prenda o la cantidad de un pedido: devuelve al stock lo que tenía
     * y descuenta lo nuevo. Si no hay suficiente stock, no se cambia nada.
     */
    @Transactional
    public void modificarLinea(int pedidoId, int prendaId, int cantidad, String usuario) {
        ProductAdded linea = productAddedDAO.findBypedidoid(pedidoId);
        if (linea == null) {
            registrarLinea(pedidoId, prendaId, cantidad, usuario);
            return;
        }
        if (linea.getPrendaid() == prendaId && linea.getCantidad() == cantidad) {
            return;
        }
        inventarioService.ajustarStock(linea.getPrendaid(), linea.getCantidad(), "Pedido #" + pedidoId + " modificado", usuario);
        inventarioService.ajustarStock(prendaId, -cantidad, "Pedido #" + pedidoId + " modificado", usuario);
        linea.setPrendaid(prendaId);
        linea.setCantidad(cantidad);
        productAddedDAO.save(linea);
    }

    /** Al borrar un pedido, sus unidades vuelven al stock. */
    @Transactional
    public void eliminarLinea(int pedidoId, String usuario) {
        ProductAdded linea = productAddedDAO.findBypedidoid(pedidoId);
        if (linea == null) {
            return;
        }
        inventarioService.ajustarStock(linea.getPrendaid(), linea.getCantidad(), "Pedido #" + pedidoId + " eliminado", usuario);
        productAddedDAO.delete(linea);
    }
}
