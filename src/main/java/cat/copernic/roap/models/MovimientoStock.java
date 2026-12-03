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
 * Entrada o salida de stock de una prenda. Guarda quién la hizo, cuándo y por qué,
 * para que el inventario tenga un historial completo.
 */
@Data
@Entity
@Table(name = "MovimientoStock")
public class MovimientoStock implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "prendaid")
    private int prendaId;

    /** Nombre de la prenda en el momento del movimiento (por si luego se borra). */
    @Column(name = "prenda")
    private String prenda;

    /** Positivo = entrada de stock, negativo = salida. */
    @Column(name = "cantidad")
    private int cantidad;

    /** Unidades que quedaron después del movimiento. */
    @Column(name = "stockresultante")
    private int stockResultante;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "usuario")
    private String usuario;

    @Column(name = "fecha")
    private LocalDateTime fecha;
}
