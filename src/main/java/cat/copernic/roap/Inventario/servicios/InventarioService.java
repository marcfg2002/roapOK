package cat.copernic.roap.Inventario.servicios;

import cat.copernic.roap.DAO.MovimientoStockDAO;
import cat.copernic.roap.DAO.PrendaDAO;
import cat.copernic.roap.models.MovimientoStock;
import cat.copernic.roap.models.Prenda;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica del módulo de Inventario: consulta del stock de prendas, avisos de stock bajo
 * y entradas/salidas de unidades con historial.
 */
@Service
public class InventarioService {

    @Autowired
    private PrendaDAO prendaDAO;

    @Autowired
    private MovimientoStockDAO movimientoDAO;

    /** Por debajo de este número de unidades una prenda se considera con stock bajo. */
    @Value("${roap.inventario.stock-minimo:5}")
    private int stockMinimo;

    public int getStockMinimo() {
        return stockMinimo;
    }

    public boolean esStockBajo(Prenda prenda) {
        return prenda.getUnidades() <= stockMinimo;
    }

    /**
     * Lista las prendas filtradas por texto (nombre, tipo o color) y categoría.
     * Las de stock bajo aparecen primero.
     */
    @Transactional(readOnly = true)
    public List<Prenda> listar(String texto, Integer categoria, boolean soloStockBajo) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return prendaDAO.findAll().stream()
                .filter(p -> busqueda.isEmpty()
                        || contiene(p.getNombre(), busqueda)
                        || contiene(p.getTipo(), busqueda)
                        || contiene(p.getColor(), busqueda))
                .filter(p -> categoria == null || p.getCategoria() == categoria)
                .filter(p -> !soloStockBajo || esStockBajo(p))
                .sorted(Comparator.comparing((Prenda p) -> !esStockBajo(p))
                        .thenComparing(Prenda::getUnidades)
                        .thenComparing(p -> p.getNombre() == null ? "" : p.getNombre()))
                .toList();
    }

    private static boolean contiene(String campo, String busqueda) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(busqueda);
    }

    /** Resumen para la cabecera del inventario. */
    @Transactional(readOnly = true)
    public Resumen resumen() {
        List<Prenda> prendas = prendaDAO.findAll();
        int unidades = prendas.stream().mapToInt(Prenda::getUnidades).sum();
        double valor = prendas.stream().mapToDouble(p -> (double) p.getUnidades() * p.getPrecio()).sum();
        long bajas = prendas.stream().filter(this::esStockBajo).count();
        return new Resumen(prendas.size(), unidades, valor, bajas);
    }

    public record Resumen(int referencias, int unidades, double valor, long stockBajo) { }

    /**
     * Suma o resta unidades de una prenda y guarda el movimiento.
     *
     * @param cantidad positiva para entradas, negativa para salidas
     * @throws IllegalArgumentException si la prenda no existe, la cantidad es 0
     *         o la salida dejaría el stock en negativo
     */
    @Transactional
    public Prenda ajustarStock(int prendaId, int cantidad, String motivo, String usuario) {
        Prenda prenda = prendaDAO.findById(prendaId)
                .orElseThrow(() -> new IllegalArgumentException("La prenda no existe."));
        if (cantidad == 0) {
            throw new IllegalArgumentException("La cantidad no puede ser 0.");
        }
        int resultado = prenda.getUnidades() + cantidad;
        if (resultado < 0) {
            throw new IllegalArgumentException("No hay suficiente stock de \"" + prenda.getNombre()
                    + "\": quedan " + prenda.getUnidades() + " unidades.");
        }
        prenda.setUnidades(resultado);
        prendaDAO.save(prenda);

        MovimientoStock mov = new MovimientoStock();
        mov.setPrendaId(prenda.getId());
        mov.setPrenda(prenda.getNombre());
        mov.setCantidad(cantidad);
        mov.setStockResultante(resultado);
        mov.setMotivo(motivo == null || motivo.isBlank() ? (cantidad > 0 ? "Entrada" : "Salida") : motivo.trim());
        mov.setUsuario(usuario);
        mov.setFecha(LocalDateTime.now());
        movimientoDAO.save(mov);
        return prenda;
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> ultimosMovimientos() {
        return movimientoDAO.findTop50ByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public List<MovimientoStock> movimientosDe(int prendaId) {
        return movimientoDAO.findByPrendaIdOrderByFechaDesc(prendaId);
    }
}
