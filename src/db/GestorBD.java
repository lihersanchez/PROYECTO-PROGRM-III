package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import domain.Articulo;
import domain.Categoria;
import domain.Conversacion;
import domain.EstadoArticulo;
import domain.Mensaje;
import domain.Subcategoria;
import domain.Transaccion;
import domain.Usuario;

public class GestorBD {

    private static String urlBD = "jdbc:sqlite:urbandeal.db";

    public static void setUrlBD(String nuevaUrl) {
        urlBD = nuevaUrl;
    }

    public static String getUrlBD() {
        return urlBD;
    }

    public static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection(urlBD);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    // ==================== CREACIÓN DE TABLAS ====================

    public static void inicializarTablas() {
        String sqlUsuarios = """
            CREATE TABLE IF NOT EXISTS usuario (
                nombre_usuario TEXT PRIMARY KEY,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                ciudad TEXT NOT NULL,
                administrador INTEGER NOT NULL DEFAULT 0,
                saldo REAL NOT NULL DEFAULT 100.0
            );
            """;

        String sqlArticulos = """
            CREATE TABLE IF NOT EXISTS articulo (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                descripcion TEXT,
                marca TEXT,
                talla TEXT,
                precio REAL NOT NULL,
                categoria TEXT NOT NULL,
                subcategoria TEXT NOT NULL,
                estado TEXT NOT NULL,
                vendedor_nombre TEXT NOT NULL,
                ruta_imagen TEXT,
                vendido INTEGER NOT NULL DEFAULT 0,
                likes INTEGER NOT NULL DEFAULT 0,
                fecha_publicacion TEXT NOT NULL,
                FOREIGN KEY (vendedor_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE
            );
            """;

        String sqlTransacciones = """
            CREATE TABLE IF NOT EXISTS transaccion (
                codigo_pedido INTEGER PRIMARY KEY AUTOINCREMENT,
                articulo_id INTEGER NOT NULL UNIQUE,
                comprador_nombre TEXT NOT NULL,
                vendedor_nombre TEXT NOT NULL,
                precio_articulo REAL NOT NULL,
                tasa_proteccion REAL NOT NULL,
                coste_envio REAL NOT NULL,
                fecha_compra TEXT NOT NULL,
                FOREIGN KEY (articulo_id) REFERENCES articulo(id) ON DELETE CASCADE,
                FOREIGN KEY (comprador_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE,
                FOREIGN KEY (vendedor_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE
            );
            """;

        String sqlFavoritos = """
            CREATE TABLE IF NOT EXISTS favorito (
                usuario_nombre TEXT NOT NULL,
                articulo_id INTEGER NOT NULL,
                PRIMARY KEY (usuario_nombre, articulo_id),
                FOREIGN KEY (usuario_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE,
                FOREIGN KEY (articulo_id) REFERENCES articulo(id) ON DELETE CASCADE
            );
            """;

        String sqlConversaciones = """
            CREATE TABLE IF NOT EXISTS conversacion (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                articulo_id INTEGER NOT NULL,
                comprador_nombre TEXT NOT NULL,
                vendedor_nombre TEXT NOT NULL,
                UNIQUE (articulo_id, comprador_nombre),
                FOREIGN KEY (articulo_id) REFERENCES articulo(id) ON DELETE CASCADE,
                FOREIGN KEY (comprador_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE,
                FOREIGN KEY (vendedor_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE
            );
            """;

        String sqlMensajes = """
            CREATE TABLE IF NOT EXISTS mensaje (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                conversacion_id INTEGER NOT NULL,
                emisor_nombre TEXT NOT NULL,
                texto TEXT NOT NULL,
                fecha TEXT NOT NULL,
                FOREIGN KEY (conversacion_id) REFERENCES conversacion(id) ON DELETE CASCADE,
                FOREIGN KEY (emisor_nombre) REFERENCES usuario(nombre_usuario) ON DELETE CASCADE
            );
            """;

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlUsuarios);
            stmt.execute(sqlArticulos);
            stmt.execute(sqlTransacciones);
            stmt.execute(sqlFavoritos);
            stmt.execute(sqlConversaciones);
            stmt.execute(sqlMensajes);
        } catch (SQLException e) {
            System.err.println("Error al inicializar las tablas SQLite: " + e.getMessage());
        }
    }

    // ==================== INSERCIONES (PreparedStatement) ====================

    public static boolean insertarUsuario(Usuario usuario) {
        String sql = """
            INSERT INTO usuario (nombre_usuario, email, password, ciudad, administrador, saldo)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.setString(4, usuario.getCiudad());
            ps.setInt(5, usuario.esAdministrador() ? 1 : 0);
            ps.setDouble(6, usuario.getSaldo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
            return false;
        }
    }

    public static int insertarArticulo(Articulo articulo) {
        String sql = """
            INSERT INTO articulo (
                titulo, descripcion, marca, talla, precio, categoria, subcategoria,
                estado, vendedor_nombre, ruta_imagen, vendido, likes, fecha_publicacion
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, articulo.getTitulo());
            ps.setString(2, articulo.getDescripcion());
            ps.setString(3, articulo.getMarca());
            ps.setString(4, articulo.getTalla());
            ps.setDouble(5, articulo.getPrecio());
            ps.setString(6, articulo.getCategoria().name());
            ps.setString(7, articulo.getSubcategoria().name());
            ps.setString(8, articulo.getEstado().name());
            ps.setString(9, articulo.getVendedor().getNombreUsuario());
            ps.setString(10, articulo.getRutaImagen());
            ps.setInt(11, articulo.isVendido() ? 1 : 0);
            ps.setInt(12, articulo.getLikes());
            ps.setString(13, articulo.getFechaPublicacion().toString());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    articulo.setId(idGenerado);
                    return idGenerado;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar artículo: " + e.getMessage());
        }
        return -1;
    }

    public static int insertarTransaccion(Transaccion transaccion) {
        String sql = """
            INSERT INTO transaccion (
                articulo_id, comprador_nombre, vendedor_nombre,
                precio_articulo, tasa_proteccion, coste_envio, fecha_compra
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, transaccion.getArticulo().getId());
            ps.setString(2, transaccion.getComprador().getNombreUsuario());
            ps.setString(3, transaccion.getVendedor().getNombreUsuario());
            ps.setDouble(4, transaccion.getPrecioArticulo());
            ps.setDouble(5, transaccion.getTasaProteccionComprador());
            ps.setDouble(6, transaccion.getCosteEnvio());
            ps.setString(7, transaccion.getFechaCompra().toString());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int codigoGenerado = rs.getInt(1);
                    transaccion.setCodigoPedido(codigoGenerado);
                    return codigoGenerado;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar transacción: " + e.getMessage());
        }
        return -1;
    }

    public static boolean insertarFavorito(String nombreUsuario, int articuloId) {
        String sql = "INSERT OR IGNORE INTO favorito (usuario_nombre, articulo_id) VALUES (?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar favorito: " + e.getMessage());
            return false;
        }
    }

    public static int insertarConversacion(Conversacion conversacion) {
        String sql = """
            INSERT INTO conversacion (articulo_id, comprador_nombre, vendedor_nombre)
            VALUES (?, ?, ?)
            """;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, conversacion.getArticulo().getId());
            ps.setString(2, conversacion.getComprador().getNombreUsuario());
            ps.setString(3, conversacion.getVendedor().getNombreUsuario());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    conversacion.setId(idGenerado);
                    return idGenerado;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar conversación: " + e.getMessage());
        }
        return -1;
    }

    public static boolean insertarMensaje(int conversacionId, Mensaje mensaje) {
        String sql = """
            INSERT INTO mensaje (conversacion_id, emisor_nombre, texto, fecha)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, conversacionId);
            ps.setString(2, mensaje.getEmisor().getNombreUsuario());
            ps.setString(3, mensaje.getTexto());
            ps.setString(4, mensaje.getFecha().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar mensaje: " + e.getMessage());
            return false;
        }
    }

    // ==================== ACTUALIZACIONES (PreparedStatement) ====================

    public static boolean actualizarSaldoUsuario(String nombreUsuario, double nuevoSaldo) {
        String sql = "UPDATE usuario SET saldo = ? WHERE nombre_usuario = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setString(2, nombreUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo de usuario: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarArticulo(Articulo articulo) {
        String sql = """
            UPDATE articulo
            SET titulo = ?, descripcion = ?, marca = ?, talla = ?, precio = ?,
                categoria = ?, subcategoria = ?, estado = ?, ruta_imagen = ?,
                vendido = ?, likes = ?
            WHERE id = ?
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, articulo.getTitulo());
            ps.setString(2, articulo.getDescripcion());
            ps.setString(3, articulo.getMarca());
            ps.setString(4, articulo.getTalla());
            ps.setDouble(5, articulo.getPrecio());
            ps.setString(6, articulo.getCategoria().name());
            ps.setString(7, articulo.getSubcategoria().name());
            ps.setString(8, articulo.getEstado().name());
            ps.setString(9, articulo.getRutaImagen());
            ps.setInt(10, articulo.isVendido() ? 1 : 0);
            ps.setInt(11, articulo.getLikes());
            ps.setInt(12, articulo.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar artículo: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarPrecioArticulo(int articuloId, double nuevoPrecio) {
        String sql = "UPDATE articulo SET precio = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoPrecio);
            ps.setInt(2, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar precio de artículo: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarEstadoVendidoArticulo(int articuloId, boolean vendido) {
        String sql = "UPDATE articulo SET vendido = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vendido ? 1 : 0);
            ps.setInt(2, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado vendido: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarLikesArticulo(int articuloId, int likes) {
        String sql = "UPDATE articulo SET likes = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, likes);
            ps.setInt(2, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar likes de artículo: " + e.getMessage());
            return false;
        }
    }

    // ==================== ELIMINACIONES (PreparedStatement) ====================

    public static boolean eliminarArticulo(int articuloId) {
        String sql = "DELETE FROM articulo WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar artículo: " + e.getMessage());
            return false;
        }
    }

    public static boolean eliminarFavorito(String nombreUsuario, int articuloId) {
        String sql = "DELETE FROM favorito WHERE usuario_nombre = ? AND articulo_id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, articuloId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar favorito: " + e.getMessage());
            return false;
        }
    }

    public static boolean eliminarUsuario(String nombreUsuario) {
        String sql = "DELETE FROM usuario WHERE nombre_usuario = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    // ==================== CONSULTAS (Statement y PreparedStatement) ====================

    public static List<Usuario> obtenerTodosLosUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT nombre_usuario, email, password, ciudad, administrador, saldo FROM usuario";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getString("nombre_usuario"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("ciudad"),
                        rs.getInt("administrador") == 1,
                        rs.getDouble("saldo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public static Usuario buscarUsuarioPorCredenciales(String identificador, String password) {
        String sql = """
            SELECT nombre_usuario, email, password, ciudad, administrador, saldo
            FROM usuario
            WHERE (LOWER(nombre_usuario) = LOWER(?) OR LOWER(email) = LOWER(?))
              AND password = ?
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identificador);
            ps.setString(2, identificador);
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getString("nombre_usuario"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("ciudad"),
                            rs.getInt("administrador") == 1,
                            rs.getDouble("saldo")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar usuario por credenciales: " + e.getMessage());
        }
        return null;
    }

    public static List<Articulo> obtenerTodosLosArticulos(Map<String, Usuario> usuariosPorNombre) {
        List<Articulo> lista = new ArrayList<>();
        String sql = """
            SELECT id, titulo, descripcion, marca, talla, precio, categoria, subcategoria,
                   estado, vendedor_nombre, ruta_imagen, vendido, likes, fecha_publicacion
            FROM articulo
            ORDER BY id ASC
            """;
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Usuario vendedor = usuariosPorNombre.get(rs.getString("vendedor_nombre"));
                if (vendedor == null) {
                    continue;
                }
                Articulo art = construirArticuloDesdeResultSet(rs, vendedor);
                lista.add(art);
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar artículos: " + e.getMessage());
        }
        return lista;
    }

    public static List<Integer> obtenerIdsArticulosDisponibles() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM articulo WHERE vendido = 0 ORDER BY id ASC";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar artículos disponibles: " + e.getMessage());
        }
        return ids;
    }

    public static List<Integer> obtenerIdsArticulosPorCategoria(Categoria categoria) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM articulo WHERE vendido = 0 AND categoria = ? ORDER BY id ASC";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoria.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al filtrar artículos por categoría: " + e.getMessage());
        }
        return ids;
    }

    public static List<Integer> buscarIdsArticulosPorTexto(String texto) {
        List<Integer> ids = new ArrayList<>();
        String sql = """
            SELECT id FROM articulo
            WHERE vendido = 0
              AND (LOWER(titulo) LIKE ? OR LOWER(marca) LIKE ? OR LOWER(descripcion) LIKE ?)
            ORDER BY id ASC
            """;
        String patron = "%" + texto.toLowerCase().trim() + "%";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar artículos por texto: " + e.getMessage());
        }
        return ids;
    }

    public static List<Articulo> obtenerArticulosPorVendedor(Usuario vendedor) {
        List<Articulo> lista = new ArrayList<>();
        String sql = """
            SELECT id, titulo, descripcion, marca, talla, precio, categoria, subcategoria,
                   estado, vendedor_nombre, ruta_imagen, vendido, likes, fecha_publicacion
            FROM articulo
            WHERE vendedor_nombre = ?
            ORDER BY id ASC
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vendedor.getNombreUsuario());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(construirArticuloDesdeResultSet(rs, vendedor));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar artículos por vendedor: " + e.getMessage());
        }
        return lista;
    }

    public static List<Transaccion> obtenerTodasLasTransacciones(
            Map<String, Usuario> usuariosPorNombre,
            Map<Integer, Articulo> articulosPorId) {
        List<Transaccion> lista = new ArrayList<>();
        String sql = """
            SELECT codigo_pedido, articulo_id, comprador_nombre, vendedor_nombre,
                   precio_articulo, tasa_proteccion, coste_envio, fecha_compra
            FROM transaccion
            ORDER BY codigo_pedido ASC
            """;
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Articulo art = articulosPorId.get(rs.getInt("articulo_id"));
                Usuario comprador = usuariosPorNombre.get(rs.getString("comprador_nombre"));
                Usuario vendedor = usuariosPorNombre.get(rs.getString("vendedor_nombre"));
                if (art == null || comprador == null || vendedor == null) {
                    continue;
                }
                Transaccion t = new Transaccion(
                        rs.getInt("codigo_pedido"),
                        art,
                        comprador,
                        vendedor,
                        rs.getDouble("precio_articulo"),
                        rs.getDouble("tasa_proteccion"),
                        rs.getDouble("coste_envio"),
                        LocalDateTime.parse(rs.getString("fecha_compra"))
                );
                lista.add(t);
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar transacciones: " + e.getMessage());
        }
        return lista;
    }

    public static void cargarFavoritos(
            Map<String, Usuario> usuariosPorNombre,
            Map<Integer, Articulo> articulosPorId) {
        String sql = "SELECT usuario_nombre, articulo_id FROM favorito";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Usuario u = usuariosPorNombre.get(rs.getString("usuario_nombre"));
                Articulo a = articulosPorId.get(rs.getInt("articulo_id"));
                if (u != null && a != null) {
                    u.agregarFavoritoCargado(a);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar favoritos: " + e.getMessage());
        }
    }

    public static List<Conversacion> obtenerTodasLasConversaciones(
            Map<String, Usuario> usuariosPorNombre,
            Map<Integer, Articulo> articulosPorId) {
        List<Conversacion> lista = new ArrayList<>();
        String sqlConv = "SELECT id, articulo_id, comprador_nombre FROM conversacion ORDER BY id ASC";
        String sqlMsg = """
            SELECT emisor_nombre, texto, fecha
            FROM mensaje
            WHERE conversacion_id = ?
            ORDER BY id ASC
            """;

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rsConv = stmt.executeQuery(sqlConv);
             PreparedStatement psMsg = conn.prepareStatement(sqlMsg)) {
            while (rsConv.next()) {
                int convId = rsConv.getInt("id");
                Articulo art = articulosPorId.get(rsConv.getInt("articulo_id"));
                Usuario comprador = usuariosPorNombre.get(rsConv.getString("comprador_nombre"));
                if (art == null || comprador == null) {
                    continue;
                }
                Conversacion conv = new Conversacion(convId, art, comprador);

                psMsg.setInt(1, convId);
                try (ResultSet rsMsg = psMsg.executeQuery()) {
                    while (rsMsg.next()) {
                        Usuario emisor = usuariosPorNombre.get(rsMsg.getString("emisor_nombre"));
                        if (emisor != null) {
                            Mensaje msg = new Mensaje(
                                    emisor,
                                    rsMsg.getString("texto"),
                                    LocalDateTime.parse(rsMsg.getString("fecha"))
                            );
                            conv.agregarMensajeCargado(msg);
                        }
                    }
                }
                lista.add(conv);
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar conversaciones: " + e.getMessage());
        }
        return lista;
    }

    private static Articulo construirArticuloDesdeResultSet(ResultSet rs, Usuario vendedor) throws SQLException {
        return new Articulo(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("descripcion"),
                rs.getString("marca"),
                rs.getString("talla"),
                rs.getDouble("precio"),
                Categoria.valueOf(rs.getString("categoria")),
                Subcategoria.valueOf(rs.getString("subcategoria")),
                EstadoArticulo.valueOf(rs.getString("estado")),
                vendedor,
                rs.getString("ruta_imagen"),
                rs.getInt("vendido") == 1,
                rs.getInt("likes"),
                LocalDate.parse(rs.getString("fecha_publicacion"))
        );
    }
}
