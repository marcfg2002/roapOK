package cat.copernic.roap;

import cat.copernic.roap.DAO.*;
import cat.copernic.roap.models.*;
import java.sql.Time;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba la aplicación completa (seguridad, controladores, vistas y base de datos en memoria).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TestAplicacionWeb {

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioDAO usuarioDAO;
    @Autowired private ClienteDAO clienteDAO;
    @Autowired private CategoriasDAO categoriasDAO;
    @Autowired private PrendaDAO prendaDAO;
    @Autowired private PedidosDAO pedidosDAO;
    @Autowired private EnvioDAO envioDAO;
    @Autowired private DevolucionDAO devolucionDAO;
    @Autowired private EncargoDAO encargoDAO;
    @Autowired private ModulosDAO modulosDAO;
    @Autowired private MovimientoStockDAO movimientoDAO;

    private Usuario admin;
    private Usuario vendedor;
    private Usuario proveedor;
    private Prenda camiseta;

    @BeforeEach
    void datos() {
        admin = usuario("11111111H", "Ana", 1);
        // Mismo nombre a propósito: el pedido tiene que ser del vendedor que lo crea
        usuario("22222222J", "Alex", 3);
        vendedor = usuario("33333333P", "Alex", 3);
        proveedor = usuario("44444444A", "Pau", 2);

        Cliente cliente = new Cliente();
        cliente.setDNI("12345678Z");
        cliente.setNombre("Marta");
        cliente.setEdat(30);
        cliente.setEmail("marta@example.com");
        cliente.setTelefono(600000000L);
        cliente.setDpostal(8221);
        clienteDAO.save(cliente);

        Categorias categoria = new Categorias();
        categoria.setNombre("Verano");
        categoriasDAO.save(categoria);

        camiseta = new Prenda();
        camiseta.setNombre("Camiseta");
        camiseta.setUnidades(10);
        camiseta.setPrecio(5f);
        camiseta.setTipo("Lana"); // los tejidos de 4 letras también valen
        camiseta.setEstado("Nuevo");
        camiseta.setTalla(40);
        camiseta.setColor("Azul");
        camiseta.setCategoria(categoria.getId());
        prendaDAO.save(camiseta);

        Encargo encargo = new Encargo();
        encargo.setUnidades(3);
        encargo.setPrecio(10);
        encargo.setTipo("Algodón");
        encargo.setEstado("Pendiente");
        encargo.setTalla("M");
        encargo.setPrenda(camiseta);
        encargoDAO.save(encargo);

        Modulos modulo = new Modulos();
        modulo.setNombre("Pedidos");
        modulo.setVendedor(true);
        modulosDAO.save(modulo);
    }

    private Usuario usuario(String dni, String nombre, int rol) {
        Usuario u = new Usuario();
        u.setDNI(dni);
        u.setNombre(nombre);
        u.setContra(EncriptadorContrasenya.encriptarContrasenya("clave-" + dni));
        u.setEdat(30);
        u.setEmail("u" + rol + "@example.com");
        u.setTelefono(600000000);
        u.setDpostal("08221");
        u.setRol(rol);
        return usuarioDAO.save(u);
    }

    private static RequestPostProcessor como(Usuario u) {
        return user(new UsuarioConectado(u));
    }

    private void crearPedido(int cantidad) throws Exception {
        mvc.perform(post("/guardarPedido").with(como(vendedor)).with(csrf())
                .param("selector", "" + camiseta.getId()).param("cantidad", "" + cantidad)
                .param("fecha", "2026-12-23").param("hora", "10:30").param("direccion", "C/ Major 1")
                .param("cliente", "12345678Z")).andExpect(redirectedUrl("/pedidos"));
    }

    private int stock() {
        return prendaDAO.findByid(camiseta.getId()).getUnidades();
    }

    @Test
    @DisplayName("Se entra con el DNI y se muestra el nombre")
    void login() throws Exception {
        mvc.perform(formLogin().user("33333333P").password("clave-33333333P")).andExpect(authenticated().withUsername("33333333P"));
        mvc.perform(formLogin().user("33333333P").password("otra")).andExpect(unauthenticated());
        mvc.perform(get("/inicial").with(como(vendedor))).andExpect(content().string(containsString("Alex")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/inicial", "/gestionusers", "/gestionusers/adduser", "/gestionusers/editaruser/33333333P",
        "/gestionmodulo", "/inventario", "/encargos", "/añadirEncargo", "/gestionarEncargos", "/encargosproveedor",
        "/consultarEncargo", "/añadirPrenda", "/gestionarPrendas", "/añadirCategoria", "/gestionarCategoria",
        "/pedidos", "/pedidos/addpedido", "/pedidos/gestionpedidos", "/pedidos/addclient",
        "/pedidos/seleccionarCliente", "/pedidos/addDevolucion", "/pedidos/gestiondevolucion", "/pedidos/gestionenvio"})
    @DisplayName("Todas las páginas se abren con datos")
    void paginas(String ruta) throws Exception {
        crearPedido(1);
        mvc.perform(get(ruta).with(como(admin))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Las páginas de edición se abren con los datos actuales")
    void edicion() throws Exception {
        crearPedido(2);
        int pedido = pedidosDAO.findAll().get(0).getID();
        mvc.perform(get("/pedidos/editarpedidos/" + pedido).with(como(vendedor)))
                .andExpect(status().isOk()).andExpect(content().string(containsString("max=\"1000\" value=\"2\"")));
        mvc.perform(get("/pedidos/editarenvio/" + envioDAO.findByIdpedido(pedido).getID()).with(como(vendedor))).andExpect(status().isOk());
        mvc.perform(get("/editar/" + camiseta.getId()).with(como(proveedor))).andExpect(status().isOk());
        mvc.perform(get("/editarcat/" + camiseta.getCategoria()).with(como(proveedor))).andExpect(status().isOk());
        mvc.perform(get("/editarEncargo/" + encargoDAO.findAll().get(0).getId()).with(como(admin))).andExpect(status().isOk());
        mvc.perform(get("/inventario/prenda/" + camiseta.getId()).with(como(vendedor))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Cada rol solo entra en lo suyo y sin sesión se va al login")
    void permisos() throws Exception {
        mvc.perform(get("/gestionusers")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/gestionusers").with(como(vendedor))).andExpect(status().isForbidden());
        mvc.perform(get("/pedidos").with(como(proveedor))).andExpect(status().isForbidden());
        mvc.perform(get("/remember")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("No se puede borrar nada con un enlace ni sin el token CSRF")
    void csrfObligatorio() throws Exception {
        String ruta = "/gestionusers/eliminaruser/33333333P";
        mvc.perform(get(ruta).with(como(admin))).andExpect(status().isMethodNotAllowed());
        mvc.perform(post(ruta).with(como(admin))).andExpect(status().isForbidden());
        assertTrue(usuarioDAO.existsById("33333333P"));
        mvc.perform(post(ruta).with(como(admin)).with(csrf())).andExpect(redirectedUrl("/gestionusers"));
        assertFalse(usuarioDAO.existsById("33333333P"));
    }

    @Test
    @DisplayName("El administrador no puede borrarse a sí mismo")
    void noBorrarse() throws Exception {
        mvc.perform(post("/gestionusers/eliminaruser/11111111H").with(como(admin)).with(csrf())).andExpect(flash().attributeExists("error"));
        assertTrue(usuarioDAO.existsById("11111111H"));
    }

    @Test
    @DisplayName("El pedido descuenta stock, guarda al vendedor correcto y al borrarlo devuelve las unidades")
    void pedido() throws Exception {
        crearPedido(4);
        assertEquals(6, stock());
        Pedidos pedido = pedidosDAO.findAll().get(0);
        assertEquals("33333333P", pedido.getVendedor());
        mvc.perform(get("/pedidos/gestionpedidos").with(como(vendedor))).andExpect(content().string(containsString("Marta")));
        assertEquals("Alex", movimientoDAO.findAll().get(0).getUsuario());
        mvc.perform(post("/pedidos/eliminarpedidos/" + pedido.getID()).with(como(vendedor)).with(csrf()))
                .andExpect(redirectedUrl("/pedidos/gestionpedidos"));
        assertEquals(10, stock());
        assertEquals(0, pedidosDAO.count());
    }

    @Test
    @DisplayName("Editar una devolución solo mueve la diferencia de stock")
    void devolucion() throws Exception {
        mvc.perform(post("/guardarDevolucion").with(como(vendedor)).with(csrf()).param("selector", "" + camiseta.getId())
                .param("cantidad", "3").param("fecha", "2026-12-23").param("cliente", "12345678Z"))
                .andExpect(redirectedUrl("/pedidos/gestiondevolucion"));
        assertEquals(13, stock());

        Devolucion d = devolucionDAO.findAll().get(0);
        mvc.perform(get("/pedidos/editardevolucion/" + d.getID()).with(como(vendedor))).andExpect(status().isOk());
        for (int cantidad : new int[]{3, 5, 5, 1}) {
            mvc.perform(post("/modificardevolucion").with(como(vendedor)).with(csrf()).param("ID", "" + d.getID())
                    .param("selector", "" + camiseta.getId()).param("cantidad", "" + cantidad).param("fecha", "2026-12-23")
                    .param("cliente", "12345678Z").param("estado", "Completado")).andExpect(redirectedUrl("/pedidos/gestiondevolucion"));
            assertEquals(10 + cantidad, stock());
        }
    }

    @Test
    @DisplayName("El envío se puede editar con la hora que manda el navegador (HH:mm)")
    void envio() throws Exception {
        crearPedido(1);
        Envio envio = envioDAO.findAll().get(0);
        mvc.perform(post("/guardarEnvio").with(como(vendedor)).with(csrf()).param("ID", "" + envio.getID())
                .param("idpedido", "" + envio.getIdpedido()).param("fecha", "2026-12-24").param("hora", "18:45")
                .param("direccionenvio", "C/ Major 1").param("estado", "Completado")).andExpect(redirectedUrl("/pedidos"));
        assertEquals(Time.valueOf("18:45:00"), envioDAO.findAll().get(0).getHora());
    }

    @Test
    @DisplayName("Editar una prenda no crea otra")
    void editarPrenda() throws Exception {
        mvc.perform(get("/editar/" + camiseta.getId()).with(como(proveedor)))
                .andExpect(content().string(containsString("name=\"id\" value=\"" + camiseta.getId() + "\"")));
        mvc.perform(post("/guardarPrenda").with(como(proveedor)).with(csrf()).param("id", "" + camiseta.getId())
                .param("nombre", "Camiseta básica").param("unidades", "10").param("precio", "6").param("tipo", "Algodón")
                .param("estado", "Nuevo").param("talla", "40").param("color", "Azul").param("categoria", "" + camiseta.getCategoria()))
                .andExpect(redirectedUrl("/gestionarPrendas"));
        assertEquals(1, prendaDAO.count());
        assertEquals("Camiseta básica", prendaDAO.findByid(camiseta.getId()).getNombre());
    }

    @Test
    @DisplayName("Los códigos postales que empiezan por 0 son válidos")
    void codigoPostal() throws Exception {
        mvc.perform(post("/guardarCliente").with(como(vendedor)).with(csrf()).param("DNI", "87654321X").param("nombre", "Joan")
                .param("edat", "40").param("email", "joan@example.com").param("telefono", "600000001").param("dpostal", "08221"))
                .andExpect(redirectedUrl("/pedidos/seleccionarCliente"));
        mvc.perform(get("/pedidos/seleccionarCliente").with(como(vendedor))).andExpect(content().string(containsString("08221")));
    }

    @Test
    @DisplayName("El primer administrador se crea solo si no hay usuarios")
    void primerAdministrador() {
        new PrimerAdministrador(usuarioDAO, "55555555K", "secreta").run(null);
        assertFalse(usuarioDAO.existsById("55555555K"));

        usuarioDAO.deleteAll();
        new PrimerAdministrador(usuarioDAO, "", "").run(null);
        new PrimerAdministrador(usuarioDAO, "no-es-un-dni", "secreta").run(null);
        assertEquals(0, usuarioDAO.count());

        new PrimerAdministrador(usuarioDAO, " 55555555k ", "secreta").run(null);
        assertEquals(1, usuarioDAO.findByDNI("55555555K").getRol());
    }
}
