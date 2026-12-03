package cat.copernic.roap.DAO;

import cat.copernic.roap.models.SolicitudContrasena;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface SolicitudContrasenaDAO extends JpaRepository<SolicitudContrasena, Integer> {

    boolean existsByDni(String dni);

    List<SolicitudContrasena> findAllByOrderByFechaAsc();

    @Transactional
    void deleteByDni(String dni);
}
