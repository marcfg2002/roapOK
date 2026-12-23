/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.roap;

import cat.copernic.roap.DAO.UsuarioDAO;
import cat.copernic.roap.models.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Adrix
 */
@Service("userDetailsService")
public class UsuarioAuth implements UserDetailsService {

    @Autowired
    private UsuarioDAO usuarioDAO;

    /**
     * Carga los detalles de un usuario por su nombre de usuario.
     *
     * @param username el nombre de usuario del usuario a cargar
     * @return los detalles del usuario como un objeto UserDetails
     * @throws UsernameNotFoundException si no se encuentra ningún usuario con
     * el nombre de usuario proporcionado
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Busca el usuario por su DNI en el UsuarioDAO
        Usuario usuari = usuarioDAO.findByDNI(username);

        // Si no se encuentra ningún usuario, lanza una excepción
        if (usuari == null) {
            throw new UsernameNotFoundException(username);
        }

        // Crea y devuelve los detalles del usuario encontrado: DNI, contraseña cifrada y rol
        return new UsuarioConectado(usuari);
    }
}
