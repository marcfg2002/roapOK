package cat.copernic.roap.Pedidos.servicios;

import cat.copernic.roap.DAO.ProductAddedDAO;
import cat.copernic.roap.DAO.DevolucionDAO;
import cat.copernic.roap.Inventario.servicios.InventarioService;
import cat.copernic.roap.models.ProductAdded;
import cat.copernic.roap.models.Devolucion;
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
    private DevolucionDAO devolucionDAO;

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

    /**
     * Guarda una devolución nueva y suma sus unidades al stock.
     */
    @Transactional
    public void registrarDevolucion(Devolucion devolucion, String usuario) {
        inventarioService.ajustarStock(devolucion.getPrendaId(), devolucion.getCantidad(), "Devolución", usuario);
        devolucionDAO.save(devolucion);
    }

    /**
     * Guarda los cambios de una devolución y ajusta el stock solo en la diferencia. Antes se volvían a
     * sumar todas las unidades cada vez que se editaba, aunque solo cambiara el estado.
     */
    @Transactional
    public void modificarDevolucion(Devolucion devolucion, String usuario) {
        Devolucion anterior = devolucionDAO.findById(devolucion.getID())
                .orElseThrow(() -> new IllegalArgumentException("La devolución no existe."));
        String motivo = "Devolución #" + devolucion.getID() + " modificada";
        // Las devoluciones antiguas no guardaban la prenda: se supone que es la elegida ahora
        int prendaAnterior = anterior.getPrendaId() != null ? anterior.getPrendaId() : devolucion.getPrendaId();
        if (prendaAnterior == devolucion.getPrendaId()) {
            int diferencia = devolucion.getCantidad() - anterior.getCantidad();
            if (diferencia != 0) {
                inventarioService.ajustarStock(prendaAnterior, diferencia, motivo, usuario);
            }
        } else {
            if (anterior.getCantidad() != 0) {
                inventarioService.ajustarStock(prendaAnterior, -anterior.getCantidad(), motivo, usuario);
            }
            inventarioService.ajustarStock(devolucion.getPrendaId(), devolucion.getCantidad(), motivo, usuario);
        }
        devolucionDAO.save(devolucion);
    }
}
