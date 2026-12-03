/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cat.copernic.roap.DAO;

import cat.copernic.roap.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

/**
 *
 * @author Adrix
 */
public interface UsuarioDAO extends JpaRepository<Usuario,String>{
    Usuario findByDNI(String DNI);

    /** El login identifica al usuario por su nombre (ver UsuarioAuth). */
    Usuario findFirstByNombre(String nombre);
}
