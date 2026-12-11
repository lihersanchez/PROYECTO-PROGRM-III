package domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import db.GestorBD;

public class GestorTienda {
    private List<Usuario> usuarios;
    private List<Articulo> catalogo;
    private List<Transaccion> transacciones;
    private List<Conversacion> conversaciones;
    private Usuario usuarioActivo;

    public GestorTienda() {
        this.usuarios = new ArrayList<>();
        this.catalogo = new ArrayList<>();
        this.transacciones = new ArrayList<>();
        this.conversaciones = new ArrayList<>();
        GestorBD.inicializarTablas();
        cargarDatosDesdeBD();
        if (this.usuarios.isEmpty()) {
            cargarDatosIniciales();
        }
    }

    private void cargarDatosDesdeBD() {
        List<Usuario> usuariosBD = GestorBD.obtenerTodosLosUsuarios();
        Map<String, Usuario> usuariosPorNombre = new HashMap<>();
        for (Usuario u : usuariosBD) {
            usuarios.add(u);
            usuariosPorNombre.put(u.getNombreUsuario(), u);
        }

        List<Articulo> articulosBD = GestorBD.obtenerTodosLosArticulos(usuariosPorNombre);
        Map<Integer, Articulo> articulosPorId = new HashMap<>();
        for (Articulo a : articulosBD) {
            catalogo.add(a);
            articulosPorId.put(a.getId(), a);
            a.getVendedor().publicarArticulo(a);
        }

        List<Transaccion> transaccionesBD = GestorBD.obtenerTodasLasTransacciones(usuariosPorNombre, articulosPorId);
        for (Transaccion t : transaccionesBD) {
            transacciones.add(t);
            t.getComprador().agregarCompra(t);
        }

        GestorBD.cargarFavoritos(usuariosPorNombre, articulosPorId);
        conversaciones.addAll(GestorBD.obtenerTodasLasConversaciones(usuariosPorNombre, articulosPorId));
    }

    private void cargarDatosIniciales() {
        Usuario u1 = new Usuario("Moreno", "moreno@mail.com", "1234", "Bilbao");
        Usuario u2 = new Usuario("Ignacio", "ignacio@mail.com", "1234", "Madrid");
        Usuario u3 = new Usuario("TechStore", "tech@mail.com", "1234", "Barcelona");
        Usuario admin = new Usuario("admin", "admin@urbandeal.local", "Admin1234", "Bilbao", true);

        Usuario[] iniciales = { u1, u2, u3, admin };
        for (Usuario u : iniciales) {
            if (GestorBD.insertarUsuario(u)) {
                usuarios.add(u);
            }
        }

        publicarArticulo(new Articulo("Chaqueta vaquera", "Corte oversize, perfecta para entretiempo", "Levi's", "M", 25.00,
                Categoria.MUJER, Subcategoria.ABRIGOS, EstadoArticulo.MUY_BUENO, u1, "resources/images/chaqueta.png"));

        publicarArticulo(new Articulo("Zapatillas Air Max", "Poco uso, incluye caja original", "Nike", "42", 45.00,
                Categoria.HOMBRE, Subcategoria.CALZADO, EstadoArticulo.BUENO, u2, "resources/images/zapatillas.png"));

        publicarArticulo(new Articulo("Auriculares BT WH-1000", "Cancelación activa de ruido, batería intacta", "Sony", "Única", 60.00,
                Categoria.ELECTRONICA, Subcategoria.AUDIO, EstadoArticulo.NUEVO_CON_ETIQUETA, u3, "resources/images/auriculares.png"));

        publicarArticulo(new Articulo("Vestido floral verano", "Tejido ligero, puesto una sola vez", "Zara", "S", 15.50,
                Categoria.MUJER, Subcategoria.VESTIDOS, EstadoArticulo.NUEVO_SIN_ETIQUETA, u1, "resources/images/vestido.png"));

        publicarArticulo(new Articulo("Lámpara minimalista", "Luz cálida, ideal para escritorio", "Ikea", "Única", 12.00,
                Categoria.HOGAR, Subcategoria.DECORACION, EstadoArticulo.MUY_BUENO, u2, "resources/images/lampara.png"));
    }

    public boolean registrarUsuario(String nombre, String email, String password, String ciudad) {
        for (Usuario u : usuarios) {
            if (u.getNombreUsuario().equalsIgnoreCase(nombre) || u.getEmail().equalsIgnoreCase(email)) {
                return false;
            }
        }
        Usuario nuevo = new Usuario(nombre, email, password, ciudad);
        if (!GestorBD.insertarUsuario(nuevo)) {
            return false;
        }
        usuarios.add(nuevo);
        this.usuarioActivo = nuevo;
        return true;
    }

    public boolean iniciarSesion(String identificador, String password) {
        Usuario encontradoBD = GestorBD.buscarUsuarioPorCredenciales(identificador, password);
        if (encontradoBD != null) {
            for (Usuario u : usuarios) {
                if (u.getNombreUsuario().equalsIgnoreCase(encontradoBD.getNombreUsuario())) {
                    this.usuarioActivo = u;
                    return true;
                }
            }
        }
        return false;
    }

    public void cerrarSesion() {
        this.usuarioActivo = null;
    }

    public Usuario getUsuarioActivo() {
        return usuarioActivo;
    }

    public boolean esAdministradorActivo() {
        return usuarioActivo != null && usuarioActivo.esAdministrador();
    }

    public void recargarSaldo(double cantidad) {
        if (usuarioActivo != null && cantidad > 0) {
            usuarioActivo.ingresarSaldo(cantidad);
            GestorBD.actualizarSaldoUsuario(usuarioActivo.getNombreUsuario(), usuarioActivo.getSaldo());
        }
    }

    public boolean toggleFavorito(Articulo articulo) {
        if (usuarioActivo == null || articulo == null) {
            return false;
        }
        usuarioActivo.toggleFavorito(articulo);
        boolean esFav = usuarioActivo.esFavorito(articulo);
        if (esFav) {
            GestorBD.insertarFavorito(usuarioActivo.getNombreUsuario(), articulo.getId());
        } else {
            GestorBD.eliminarFavorito(usuarioActivo.getNombreUsuario(), articulo.getId());
        }
        GestorBD.actualizarLikesArticulo(articulo.getId(), articulo.getLikes());
        return esFav;
    }

    public List<EstadisticaUsuario> getEstadisticasUsuarios() {
        List<EstadisticaUsuario> resultado = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            int publicados = 0;
            int disponibles = 0;
            int compras = 0;
            int ventas = 0;
            double gastado = 0;
            double ingresos = 0;
            double importeArticulos = 0;
            double envios = 0;
            double tasas = 0;

            for (Articulo articulo : catalogo) {
                if (articulo.getVendedor() == usuario) {
                    publicados++;
                    if (!articulo.isVendido()) {
                        disponibles++;
                    }
                }
            }

            for (Transaccion transaccion : transacciones) {
                if (transaccion.getComprador() == usuario) {
                    compras++;
                    gastado += transaccion.getTotalPagado();
                    importeArticulos += transaccion.getPrecioArticulo();
                    envios += transaccion.getCosteEnvio();
                    tasas += transaccion.getTasaProteccionComprador();
                }
                if (transaccion.getVendedor() == usuario) {
                    ventas++;
                    ingresos += transaccion.getPrecioArticulo();
                }
            }

            resultado.add(new EstadisticaUsuario(usuario.getNombreUsuario(), publicados, disponibles,
                    compras, ventas, gastado, ingresos, importeArticulos, envios, tasas));
        }
        return resultado;
    }

    public void publicarArticulo(Articulo art) {
        GestorBD.insertarArticulo(art);
        catalogo.add(art);
        art.getVendedor().publicarArticulo(art);
    }

    public boolean actualizarPrecioArticulo(Articulo art, double nuevoPrecio) {
        if (art == null || art.isVendido() || nuevoPrecio <= 0) {
            return false;
        }
        if (GestorBD.actualizarPrecioArticulo(art.getId(), nuevoPrecio)) {
            art.setPrecio(nuevoPrecio);
            return true;
        }
        return false;
    }

    public boolean actualizarArticulo(Articulo art) {
        if (art == null) {
            return false;
        }
        return GestorBD.actualizarArticulo(art);
    }

    public boolean eliminarArticulo(Articulo art) {
        if (art == null || art.isVendido()) {
            return false;
        }
        if (!GestorBD.eliminarArticulo(art.getId())) {
            return false;
        }
        catalogo.remove(art);
        art.getVendedor().eliminarArticuloEnVenta(art);
        for (Usuario u : usuarios) {
            u.quitarFavoritoSinCambiarLikes(art);
        }
        conversaciones.removeIf(c -> c.getArticulo() == art);
        return true;
    }

    public List<Articulo> getArticulosDisponibles() {
        List<Integer> ids = GestorBD.obtenerIdsArticulosDisponibles();
        return resolverArticulosPorIds(ids);
    }

    public List<Articulo> filtrarPorCategoria(Categoria cat) {
        List<Integer> ids = GestorBD.obtenerIdsArticulosPorCategoria(cat);
        return resolverArticulosPorIds(ids);
    }

    public List<Articulo> buscarPorTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return getArticulosDisponibles();
        }
        List<Integer> ids = GestorBD.buscarIdsArticulosPorTexto(texto);
        return resolverArticulosPorIds(ids);
    }

    private List<Articulo> resolverArticulosPorIds(List<Integer> ids) {
        Map<Integer, Articulo> porId = new HashMap<>();
        for (Articulo a : catalogo) {
            porId.put(a.getId(), a);
        }
        List<Articulo> resultado = new ArrayList<>();
        for (Integer id : ids) {
            Articulo art = porId.get(id);
            if (art != null) {
                resultado.add(art);
            }
        }
        return resultado;
    }

    public Transaccion comprarArticulo(Articulo articulo, double costeEnvio) throws IllegalStateException {
        if (usuarioActivo == null) {
            throw new IllegalStateException("Debes iniciar sesión para comprar.");
        }
        if (articulo.isVendido()) {
            throw new IllegalStateException("Este artículo ya ha sido vendido.");
        }
        if (articulo.getVendedor() == usuarioActivo) {
            throw new IllegalStateException("No puedes comprar tu propio artículo.");
        }

        double tasaProteccion = 0.70 + (articulo.getPrecio() * 0.05);
        double total = articulo.getPrecio() + tasaProteccion + costeEnvio;

        if (!usuarioActivo.descontarSaldo(total)) {
            throw new IllegalStateException(String.format("Saldo insuficiente. Necesitas %.2f € y tienes %.2f €.",
                    total, usuarioActivo.getSaldo()));
        }

        articulo.getVendedor().ingresarSaldo(articulo.getPrecio());

        Transaccion transaccion = new Transaccion(articulo, usuarioActivo, costeEnvio);
        GestorBD.actualizarSaldoUsuario(usuarioActivo.getNombreUsuario(), usuarioActivo.getSaldo());
        GestorBD.actualizarSaldoUsuario(articulo.getVendedor().getNombreUsuario(), articulo.getVendedor().getSaldo());
        GestorBD.actualizarEstadoVendidoArticulo(articulo.getId(), true);
        GestorBD.insertarTransaccion(transaccion);

        transacciones.add(transaccion);
        usuarioActivo.agregarCompra(transaccion);
        return transaccion;
    }

    public Conversacion contactarVendedor(Articulo articulo) {
        if (usuarioActivo == null) {
            throw new IllegalStateException("Inicia sesión para contactar al vendedor.");
        }
        if (articulo.getVendedor() == usuarioActivo) {
            throw new IllegalStateException("No puedes enviarte mensajes a ti mismo sobre tu propio artículo.");
        }
        for (Conversacion conversacion : conversaciones) {
            if (conversacion.getArticulo() == articulo && conversacion.getComprador() == usuarioActivo) {
                return conversacion;
            }
        }
        Conversacion nueva = new Conversacion(articulo, usuarioActivo);
        GestorBD.insertarConversacion(nueva);
        conversaciones.add(nueva);
        return nueva;
    }

    public List<Conversacion> getConversacionesUsuarioActivo() {
        List<Conversacion> resultado = new ArrayList<>();
        if (usuarioActivo == null) {
            return resultado;
        }
        for (Conversacion c : conversaciones) {
            if (c.getComprador() == usuarioActivo || c.getVendedor() == usuarioActivo) {
                resultado.add(c);
            }
        }
        return resultado;
    }
}
