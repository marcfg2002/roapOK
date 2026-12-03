package cat.copernic.roap.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Petición de un usuario que ha olvidado su contraseña. El administrador la ve en
 * "Gestionar usuarios" y, al asignarle una contraseña nueva, la petición se elimina.
 */
@Data
@Entity
@Table(name = "SolicitudContrasena")
public class SolicitudContrasena implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "dni")
    private String dni;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "fecha")
    private LocalDateTime fecha;
}
