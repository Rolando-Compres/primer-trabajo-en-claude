package biblioteca.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clase abstracta base de todas las entidades del sistema.
 * Contiene los atributos comunes (id y fecha de registro) y
 * implementa la interfaz {@link Identificable}.
 */
public abstract class EntidadBase implements Identificable, Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDate fechaRegistro;

    protected EntidadBase() {
        this.fechaRegistro = LocalDate.now();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return id == ((EntidadBase) obj).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
