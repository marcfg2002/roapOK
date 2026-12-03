/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.copernic.roap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 *
 * @author Adrix
 */
/* Classe de configuració de Spring Security: autenticació (usuaris de la BD amb BCrypt)
 * i autorització per rols.
 */
@Configuration //Indica al sistema que és una classe de configuració
@EnableWebSecurity //Habilita la seguretat web
@Slf4j
public class WebApplication {

    /**
     * Codificador de contrasenyes. Spring Security el combina automàticament amb el
     * UserDetailsService de l'aplicació (UsuarioAuth): l'usuari introduït al formulari
     * es busca per DNI i la contrasenya es compara amb el hash BCrypt guardat a la BD.
     *
     * @return codificador BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // Rols: 1 = administrador, 2 = proveïdor, 3 = gestió de comandes
    private static final String ADMIN = "1";
    private static final String PROVEIDOR = "2";
    private static final String COMANDES = "3";

    /**
     * Configura la autorización del sistema.
     * Utiliza el método filterChain para configurar el acceso de los usuarios a la aplicación según sus roles, lo que se conoce como autorización.
     * Se pasa un objeto de la clase HttpSecurity de Spring Security como parámetro, lo que permite llamar a los métodos para configurar las restricciones de acceso a la aplicación.
     * 
     * @param http HttpSecurity utilizado para configurar la autorización.
     * @return SecurityFilterChain configurado con las restricciones de acceso.
     * @throws Exception si ocurre algún error durante la configuración de la autorización.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Els formularis no envien token CSRF; es manté desactivat com a l'original
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(requests -> requests
                        // Públic: login, recuperar contrasenya, recursos estàtics i pàgina d'error
                        .requestMatchers("/login", "/remember", "/errors/**",
                                "/css/**", "/imatges/**", "/webjars/**").permitAll()
                        // Gestió d'usuaris i mòduls: només administradors
                        .requestMatchers("/gestionusers", "/gestionusers/**", "/guardarUsuario",
                                "/gestionmodulo", "/guardarModulo").hasAuthority(ADMIN)
                        // Encàrrecs (vista de l'administrador)
                        .requestMatchers("/encargos", "/añadirEncargo", "/gestionarEncargos", "/guardarEncargo",
                                "/editarEncargo/**", "/eliminarEncargo/**", "/borrarEncargo").hasAuthority(ADMIN)
                        // Encàrrecs (vista del proveïdor): prendes, categories i consulta
                        .requestMatchers("/encargosproveedor", "/consultarEncargo",
                                "/añadirPrenda", "/gestionarPrendas", "/guardarPrenda", "/editar/**", "/eliminar/**",
                                "/añadirCategoria", "/gestionarCategoria", "/guardarCategoria", "/editarcat/**",
                                "/eliminarcat/**", "/seleccionarCategoria").hasAnyAuthority(ADMIN, PROVEIDOR)
                        // Inventari: administradors i personal de comandes
                        .requestMatchers("/inventario", "/inventario/**").hasAnyAuthority(ADMIN, COMANDES)
                        // Comandes, clients, enviaments i devolucions
                        .requestMatchers("/pedidos", "/pedidos/**", "/guardarPedido", "/guardarCliente",
                                "/guardarEnvio", "/guardarDevolucion", "/modificadopedido",
                                "/modificardevolucion").hasAnyAuthority(ADMIN, COMANDES)
                        // La resta (pàgina inicial, etc.) requereix haver iniciat sessió
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .defaultSuccessUrl("/inicial"))
                .logout(logout -> logout.permitAll())
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/errors/error403"))
                .build();
    }

}
