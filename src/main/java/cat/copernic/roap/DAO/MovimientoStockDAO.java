package cat.copernic.roap.DAO;

import cat.copernic.roap.models.MovimientoStock;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoStockDAO extends JpaRepository<MovimientoStock, Integer> {

    List<MovimientoStock> findTop50ByOrderByFechaDesc();

    List<MovimientoStock> findByPrendaIdOrderByFechaDesc(int prendaId);
}
