package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

import domain.Articulo;
import domain.Categoria;
import domain.Conversacion;
import domain.GestorTienda;
import domain.Usuario;

public class JFramePrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    public static final Color COLOR_PRIMARIO = new Color(0, 119, 130);
    public static final Color COLOR_FONDO_GRIS = new Color(241, 246, 246);

    private final GestorTienda gestor = new GestorTienda();
    private static final Color COLOR_BORDE = new Color(213, 227, 228);
    private static final Color COLOR_TEXTO = new Color(25, 50, 54);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(84, 105, 109);

    private final JPanel contenido = new JPanel(new BorderLayout());

    private JTextField txtBuscar;
    private JButton btnLogin;
    private JButton btnPerfil;
    private JButton btnEstadisticas;
    private JLabel lblSaldoHeader;
    private int ordenCatalogo;

    public JFramePrincipal() {
        configurarVentana();
        inicializarComponentes();
        cargarCatalogoEnSegundoPlano();
    }

    private void configurarVentana() {
        setTitle("UrbanDeal");
        setSize(1280, 800);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon icono = new ImageIcon("resources/images/logo.jpg");
        if (icono.getImage() != null) {
            this.setIconImage(icono.getImage());
        }
    }

    // Requisito Entrega 1: Thread independiente de la GUI para tarea costosa de carga
    private void cargarCatalogoEnSegundoPlano() {
        JPanel panelCarga = new JPanel(new BorderLayout(10, 10));
        panelCarga.setBackground(COLOR_FONDO_GRIS);
        panelCarga.setBorder(new EmptyBorder(220, 350, 220, 350));

        JLabel lblCargando = new JLabel("Cargando catálogo de UrbanDeal...", SwingConstants.CENTER);
        lblCargando.setFont(new Font("SansSerif", Font.BOLD, 16));

        JProgressBar barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);
        barraProgreso.setForeground(COLOR_PRIMARIO);

        panelCarga.add(lblCargando, BorderLayout.NORTH);
        panelCarga.add(barraProgreso, BorderLayout.CENTER);
        mostrarContenido(panelCarga);

        Thread hiloCarga = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    for (int i = 0; i <= 100; i += 20) {
                        final int progreso = i;
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                barraProgreso.setValue(progreso);
                            }
                        });
                        Thread.sleep(120);
                    }
                    final List<Articulo> iniciales = gestor.getArticulosDisponibles();
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            mostrarCatalogo(iniciales, "Novedades en UrbanDeal");
                        }
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        hiloCarga.start();
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);

        JPanel panelDeNavegacion = new JPanel(new BorderLayout());
        panelDeNavegacion.setBackground(Color.WHITE);
        panelDeNavegacion.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE));

        JPanel panelDeNavegacionNorte = new JPanel(new BorderLayout(15, 0));
        panelDeNavegacionNorte.setBackground(Color.WHITE);
        panelDeNavegacionNorte.setBorder(new EmptyBorder(10, 25, 10, 25));

        // Logo con MouseListener
        JLabel lblLogo = new JLabel("UrbanDeal");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblLogo.setForeground(COLOR_PRIMARIO);
        File archivoLogo = new File("resources/images/logoconnombre.jpg");
        if (archivoLogo.exists()) {
            ImageIcon iconoOriginal = new ImageIcon(archivoLogo.getPath());
            Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(180, 55, Image.SCALE_SMOOTH);
            lblLogo = new JLabel(new ImageIcon(imagenEscalada));
        }

        lblLogo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblLogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                txtBuscar.setText("");
                mostrarCatalogo(gestor.getArticulosDisponibles(), "Novedades en UrbanDeal");
            }
        });
        panelDeNavegacionNorte.add(lblLogo, BorderLayout.WEST);

        // Buscador con KeyListener (requisito obligatorio Entrega 1)
        JPanel panelBuscador = new JPanel(new BorderLayout(8, 0));
        panelBuscador.setBackground(new Color(233, 242, 243));
        panelBuscador.setBorder(new EmptyBorder(6, 12, 6, 12));

        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtBuscar.setBackground(new Color(233, 242, 243));
        txtBuscar.setBorder(null);
        txtBuscar.setToolTipText("Escribe para buscar en tiempo real o pulsa ESC para limpiar");

        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    txtBuscar.setText("");
                    mostrarCatalogo(gestor.getArticulosDisponibles(), "Todos los artículos");
                } else {
                    ejecutarBusqueda();
                }
            }
        });

        JButton btnBuscar = crearBotonConResaltado("Buscar");
        btnBuscar.setBackground(Color.WHITE);
        btnBuscar.setForeground(COLOR_PRIMARIO);
        btnBuscar.setFocusable(false);
        btnBuscar.addActionListener(e -> ejecutarBusqueda());

        panelBuscador.add(new JLabel("Buscar:"), BorderLayout.WEST);
        panelBuscador.add(txtBuscar, BorderLayout.CENTER);
        panelBuscador.add(btnBuscar, BorderLayout.EAST);
        panelDeNavegacionNorte.add(panelBuscador, BorderLayout.CENTER);

        // Botones de navegación
        JPanel panelAcciones = new JPanel(new GridBagLayout());
        panelAcciones.setBackground(Color.WHITE);

        lblSaldoHeader = new JLabel("");
        lblSaldoHeader.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSaldoHeader.setForeground(new Color(60, 60, 60));

        JButton btnTienda = crearBotonNav("Tienda");
        btnTienda.addActionListener(e -> mostrarCatalogo(gestor.getArticulosDisponibles(), "Todos los artículos"));

        JButton btnMensajes = crearBotonNav("Mensajes");
        btnMensajes.addActionListener(e -> mostrarConversaciones());

        btnEstadisticas = crearBotonNav("Estadísticas");
        btnEstadisticas.setVisible(false);
        btnEstadisticas.addActionListener(e -> {
            if (gestor.esAdministradorActivo()) {
                mostrarContenido(new PanelEstadisticas(gestor));
            } else {
                JOptionPane.showMessageDialog(this, "Acceso reservado al administrador.",
                        "Acceso denegado", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnPerfil = crearBotonNav("Mi Perfil");
        btnPerfil.setVisible(false);
        btnPerfil.addActionListener(e -> {
            if (gestor.getUsuarioActivo() != null) {
                DialogoPerfil dialogo = new DialogoPerfil(this, gestor);
                dialogo.setVisible(true);
                actualizarEstadoSesionUI();
            }
        });

        btnLogin = crearBotonNav("Regístrate | Inicia sesión");
        btnLogin.addActionListener(e -> gestionarBotonAuth());

        JButton btnVender = crearBotonConResaltado("Vender ahora");
        btnVender.setBackground(COLOR_PRIMARIO);
        btnVender.setForeground(Color.WHITE);
        btnVender.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnVender.setFocusable(false);
        btnVender.addActionListener(e -> {
            if (asegurarSesion()) {
                DialogoVender dialogo = new DialogoVender(this, gestor);
                dialogo.setVisible(true);
                if (dialogo.isPublicado()) {
                    mostrarCatalogo(gestor.getArticulosDisponibles(), "Novedades en UrbanDeal");
                }
            }
        });

        GridBagConstraints filaAcciones = new GridBagConstraints();
        filaAcciones.gridy = 0;
        filaAcciones.weighty = 1;
        filaAcciones.fill = GridBagConstraints.VERTICAL;
        filaAcciones.insets = new Insets(6, 8, 6, 0);
        panelAcciones.add(lblSaldoHeader, filaAcciones);
        panelAcciones.add(btnTienda, filaAcciones);
        panelAcciones.add(btnMensajes, filaAcciones);
        panelAcciones.add(btnEstadisticas, filaAcciones);
        panelAcciones.add(btnPerfil, filaAcciones);
        panelAcciones.add(btnLogin, filaAcciones);
        filaAcciones.insets.right = 8;
        panelAcciones.add(btnVender, filaAcciones);

        panelDeNavegacionNorte.add(panelAcciones, BorderLayout.EAST);

        // Barra de categorías
        JPanel panelDeNavegacionSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 8));
        panelDeNavegacionSur.setBackground(Color.WHITE);

        JButton btnTodo = crearBotonCategoria("Todo");
        btnTodo.addActionListener(e -> mostrarCatalogo(gestor.getArticulosDisponibles(), "Todos los artículos"));
        panelDeNavegacionSur.add(btnTodo);

        for (Categoria cat : Categoria.values()) {
            JButton boton = crearBotonCategoria(cat.toString());
            boton.addActionListener(e -> mostrarCatalogo(gestor.filtrarPorCategoria(cat), "Categoría: " + cat.toString()));
            panelDeNavegacionSur.add(boton);
        }

        panelDeNavegacion.add(panelDeNavegacionNorte, BorderLayout.NORTH);
        panelDeNavegacion.add(panelDeNavegacionSur, BorderLayout.SOUTH);

        panelPrincipal.add(panelDeNavegacion, BorderLayout.NORTH);
        panelPrincipal.add(contenido, BorderLayout.CENTER);

        this.add(panelPrincipal);
    }

    static JButton crearBotonConResaltado(String texto) {
        JButton boton = new JButton(texto);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new MouseAdapter() {
            private Color fondoNormal;
            private boolean fondoVisible;

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!boton.isEnabled()) {
                    return;
                }
                fondoNormal = boton.getBackground();
                fondoVisible = boton.isContentAreaFilled();
                boton.setContentAreaFilled(true);
                boton.setBackground(COLOR_PRIMARIO.equals(fondoNormal)
                        ? COLOR_PRIMARIO.darker() : new Color(220, 242, 243));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (fondoNormal != null) {
                    boton.setBackground(fondoNormal);
                    boton.setContentAreaFilled(fondoVisible);
                    fondoNormal = null;
                }
            }
        });
        return boton;
    }

    private JButton crearBotonNav(String texto) {
        JButton btn = crearBotonConResaltado(texto);
        btn.setForeground(COLOR_PRIMARIO);
        btn.setBackground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusable(false);
        return btn;
    }

    private JButton crearBotonCategoria(String texto) {
        JButton boton = crearBotonConResaltado(texto);
        boton.setFocusable(false);
        boton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setForeground(new Color(80, 80, 80));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setForeground(COLOR_PRIMARIO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setForeground(new Color(80, 80, 80));
            }
        });
        return boton;
    }

    private void mostrarContenido(Component panel) {
        contenido.removeAll();
        contenido.add(panel, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
    }

    private void ejecutarBusqueda() {
        String query = txtBuscar.getText();
        List<Articulo> resultados = gestor.buscarPorTexto(query);
        String titulo = query.trim().isEmpty()
                ? "Todos los artículos"
                : "Resultados para \"" + query + "\"";
        mostrarCatalogo(resultados, titulo);
    }

    public void mostrarCatalogo(List<Articulo> articulos, String titulo) {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(COLOR_FONDO_GRIS);
        contenedor.setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(COLOR_TEXTO);
        JLabel lblCantidad = new JLabel(articulos.size() == 1 ? "1 producto" : articulos.size() + " productos");
        lblCantidad.setForeground(COLOR_TEXTO_SECUNDARIO);

        JPanel textosCabecera = new JPanel(new BorderLayout(0, 4));
        textosCabecera.setOpaque(false);
        textosCabecera.add(lblTitulo, BorderLayout.NORTH);
        textosCabecera.add(lblCantidad, BorderLayout.SOUTH);

        JComboBox<String> selectorOrden = new JComboBox<>(new String[] {
                "Orden original", "Precio: de menor a mayor", "Precio: de mayor a menor"
        });
        selectorOrden.getAccessibleContext().setAccessibleName("Ordenar productos");
        selectorOrden.setSelectedIndex(ordenCatalogo);
        selectorOrden.setEnabled(articulos.size() > 1);

        JPanel opcionesCabecera = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        opcionesCabecera.setOpaque(false);
        opcionesCabecera.add(selectorOrden);

        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);
        cabecera.setBorder(new EmptyBorder(0, 0, 18, 0));
        cabecera.add(textosCabecera, BorderLayout.CENTER);
        cabecera.add(opcionesCabecera, BorderLayout.EAST);
        contenedor.add(cabecera, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 4, 20, 20));
        grid.setBackground(COLOR_FONDO_GRIS);

        rellenarCatalogo(grid, articulos);
        selectorOrden.addActionListener(e -> {
            ordenCatalogo = selectorOrden.getSelectedIndex();
            rellenarCatalogo(grid, articulos);
        });

        JPanel panelEnvoltorGrid = new JPanel(new BorderLayout());
        panelEnvoltorGrid.setBackground(COLOR_FONDO_GRIS);
        panelEnvoltorGrid.add(grid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(panelEnvoltorGrid);
        scroll.setBorder(null);
        contenedor.add(scroll, BorderLayout.CENTER);
        mostrarContenido(contenedor);
    }

    private void rellenarCatalogo(JPanel grid, List<Articulo> articulos) {
        grid.removeAll();
        if (articulos.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay artículos disponibles en esta categoría o búsqueda.");
            lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 16));
            lblVacio.setForeground(Color.GRAY);
            grid.add(lblVacio);
        } else {
            List<Articulo> ordenados = new ArrayList<>(articulos);
            Comparator<Articulo> porPrecio = Comparator.comparingDouble(Articulo::getPrecio);
            if (ordenCatalogo == 1) {
                ordenados.sort(porPrecio);
            } else if (ordenCatalogo == 2) {
                ordenados.sort(porPrecio.reversed());
            }
            for (Articulo articulo : ordenados) {
                grid.add(crearTarjetaArticulo(articulo));
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    private void agregarEscuchaTarjeta(Component componente, MouseAdapter escucha) {
        componente.addMouseListener(escucha);
        if (componente instanceof Container) {
            for (Component hijo : ((Container) componente).getComponents()) {
                agregarEscuchaTarjeta(hijo, escucha);
            }
        }
    }

    private JPanel crearTarjetaArticulo(Articulo art) {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        Border bordeNormal = BorderFactory.createLineBorder(COLOR_BORDE, 2, true);
        Border bordeResaltado = BorderFactory.createLineBorder(COLOR_PRIMARIO, 2, true);
        tarjeta.setBorder(bordeNormal);

        JPanel topCard = new JPanel(new BorderLayout());
        topCard.setOpaque(false);
        topCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lblVendedor = new JLabel(art.getVendedor().getNombreUsuario() + " (" + art.getVendedor().getCiudad() + ")");
        lblVendedor.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblVendedor.setForeground(COLOR_TEXTO_SECUNDARIO);
        topCard.add(lblVendedor, BorderLayout.WEST);

        JLabel lblImagen = new JLabel("", SwingConstants.CENTER);
        lblImagen.setPreferredSize(new Dimension(240, 190));
        lblImagen.setBackground(new Color(246, 249, 249));
        lblImagen.setOpaque(true);
        List<ImageIcon> fotos = cargarFotosArticulo(art.getRutaImagen(), 220, 180);
        lblImagen.setIcon(fotos.get(0));
        if (fotos.size() > 1) {
            JLabel lblFotos = new JLabel("1 / " + fotos.size());
            lblFotos.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblFotos.setForeground(COLOR_PRIMARIO);
            lblFotos.setBorder(new EmptyBorder(0, 8, 0, 0));
            topCard.add(lblFotos, BorderLayout.EAST);
            lblImagen.addPropertyChangeListener("icon", e -> {
                int posicion = fotos.indexOf(e.getNewValue()) + 1;
                lblFotos.setText(posicion + " / " + fotos.size());
            });
        }
        lblImagen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblImagen.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrirDetalleArticulo(art);
            }
        });

        JPanel pieTarjeta = new JPanel();
        pieTarjeta.setLayout(new BoxLayout(pieTarjeta, BoxLayout.Y_AXIS));
        pieTarjeta.setOpaque(false);
        pieTarjeta.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel filaPrecioLikes = new JPanel(new BorderLayout());
        filaPrecioLikes.setOpaque(false);
        filaPrecioLikes.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPrecio = new JLabel(String.format("%.2f €", art.getPrecio()));
        lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblPrecio.setForeground(COLOR_PRIMARIO);

        Usuario activo = gestor.getUsuarioActivo();
        boolean esFav = activo != null && activo.esFavorito(art);
        JButton btnLike = crearBotonConResaltado((esFav ? "♥ " : "♡ ") + art.getLikes());
        btnLike.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnLike.setForeground(esFav ? Color.RED : Color.GRAY);
        btnLike.setBorderPainted(false);
        btnLike.setContentAreaFilled(false);
        btnLike.setFocusable(false);
        btnLike.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnLike.addActionListener(e -> {
            if (!asegurarSesion()) {
                return;
            }
            boolean ahoraFav = gestor.toggleFavorito(art);
            btnLike.setText((ahoraFav ? "♥ " : "♡ ") + art.getLikes());
            btnLike.setForeground(ahoraFav ? Color.RED : Color.GRAY);
        });

        filaPrecioLikes.add(lblPrecio, BorderLayout.WEST);
        filaPrecioLikes.add(btnLike, BorderLayout.EAST);

        JLabel lblTitulo = new JLabel(art.getTitulo());
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMeta = new JLabel(art.getMarca() + " · Talla " + art.getTalla());
        lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMeta.setForeground(COLOR_TEXTO_SECUNDARIO);
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filaBotones = new JPanel(new GridLayout(1, 2, 6, 0));
        filaBotones.setOpaque(false);
        filaBotones.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaBotones.setBorder(new EmptyBorder(8, 0, 0, 0));

        JButton btnVer = crearBotonConResaltado("Ver / Comprar");
        btnVer.setBackground(COLOR_PRIMARIO);
        btnVer.setForeground(Color.WHITE);
        btnVer.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnVer.setFocusable(false);
        btnVer.addActionListener(e -> abrirDetalleArticulo(art));

        JButton btnChat = crearBotonConResaltado("Mensaje");
        btnChat.setBackground(new Color(233, 242, 243));
        btnChat.setForeground(COLOR_PRIMARIO);
        btnChat.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnChat.setFocusable(false);
        btnChat.addActionListener(e -> contactarVendedor(art));

        filaBotones.add(btnVer);
        filaBotones.add(btnChat);

        pieTarjeta.add(lblTitulo);
        pieTarjeta.add(Box.createVerticalStrut(3));
        pieTarjeta.add(lblMeta);
        pieTarjeta.add(Box.createVerticalStrut(6));
        pieTarjeta.add(filaPrecioLikes);
        pieTarjeta.add(filaBotones);

        tarjeta.add(topCard, BorderLayout.NORTH);
        tarjeta.add(lblImagen, BorderLayout.CENTER);
        tarjeta.add(pieTarjeta, BorderLayout.SOUTH);

        Timer cambiarFoto = new Timer(1200, e -> {
            int siguiente = (fotos.indexOf(lblImagen.getIcon()) + 1) % fotos.size();
            lblImagen.setIcon(fotos.get(siguiente));
        });
        tarjeta.addHierarchyListener(e -> {
            if (!tarjeta.isShowing()) {
                cambiarFoto.stop();
                lblImagen.setIcon(fotos.get(0));
            }
        });

        MouseAdapter resaltarTarjeta = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tarjeta.setBackground(new Color(230, 246, 247));
                tarjeta.setBorder(bordeResaltado);
                if (fotos.size() > 1 && !cambiarFoto.isRunning()) {
                    lblImagen.setIcon(fotos.get(1));
                    cambiarFoto.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!tarjeta.contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), tarjeta))) {
                    tarjeta.setBackground(Color.WHITE);
                    tarjeta.setBorder(bordeNormal);
                    cambiarFoto.stop();
                    lblImagen.setIcon(fotos.get(0));
                }
            }
        };
        agregarEscuchaTarjeta(tarjeta, resaltarTarjeta);

        return tarjeta;
    }

    static List<ImageIcon> cargarFotosArticulo(String ruta, int anchoMaximo, int altoMaximo) {
        List<ImageIcon> fotos = new ArrayList<>();

        if (ruta != null && ruta.lastIndexOf('.') > 0) {
            String base = ruta.substring(0, ruta.lastIndexOf('.'));
            for (int numero = 2; new File(base + "-" + numero + ".png").isFile(); numero++) {
                ImageIcon foto = new ImageIcon(base + "-" + numero + ".png");
                if (foto.getIconWidth() > 0 && foto.getIconHeight() > 0) {
                    int margenX = (int) Math.ceil(foto.getIconWidth() * 0.015);
                    int margenY = (int) Math.ceil(foto.getIconHeight() * 0.004);
                    int anchoRecorte = foto.getIconWidth() - 2 * margenX;
                    int altoRecorte = foto.getIconHeight() - 2 * margenY;
                    if (anchoRecorte <= 0 || altoRecorte <= 0) {
                        continue;
                    }
                    BufferedImage recorte = new BufferedImage(anchoRecorte, altoRecorte, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D dibujo = recorte.createGraphics();
                    dibujo.drawImage(foto.getImage(), 0, 0, anchoRecorte, altoRecorte,
                            margenX, margenY, margenX + anchoRecorte, margenY + altoRecorte, null);
                    dibujo.dispose();

                    double escala = Math.min((double) anchoMaximo / anchoRecorte, (double) altoMaximo / altoRecorte);
                    int ancho = Math.max(1, (int) (anchoRecorte * escala));
                    int alto = Math.max(1, (int) (altoRecorte * escala));
                    fotos.add(new ImageIcon(recorte.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)));
                }
            }
        }
        if (fotos.isEmpty()) {
            fotos.add(cargarIcono(ruta, anchoMaximo, altoMaximo));
        }
        return fotos;
    }

    public static ImageIcon cargarIcono(String ruta, int ancho, int alto) {
        ImageIcon icono = null;
        if (ruta != null && new File(ruta).exists()) {
            icono = new ImageIcon(ruta);
        }
        if (icono == null || icono.getIconWidth() <= 0) {
            icono = new ImageIcon("resources/images/logo.jpg");
        }
        Image imagenEscalada = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(imagenEscalada);
    }

    private void abrirDetalleArticulo(Articulo art) {
        DialogoDetalleArticulo dialogo = new DialogoDetalleArticulo(this, gestor, art);
        dialogo.setVisible(true);
        if (dialogo.isComprado()) {
            actualizarEstadoSesionUI();
        } else if (dialogo.isQuiereContactar()) {
            contactarVendedor(art);
        }
    }

    public void contactarVendedor(Articulo articulo) {
        if (!asegurarSesion()) {
            return;
        }
        try {
            Conversacion chat = gestor.contactarVendedor(articulo);
            abrirChat(chat);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abrirChat(Conversacion conversacion) {
        PanelChat panelChat = new PanelChat(conversacion, gestor.getUsuarioActivo(), this);
        mostrarContenido(panelChat);
    }

    public void mostrarConversaciones() {
        if (!asegurarSesion()) {
            return;
        }

        JPanel contenedor = new JPanel(new BorderLayout(12, 12));
        contenedor.setBackground(COLOR_FONDO_GRIS);
        contenedor.setBorder(new EmptyBorder(20, 28, 20, 28));

        JLabel titulo = new JLabel("Bandeja de mensajes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(COLOR_TEXTO);
        contenedor.add(titulo, BorderLayout.NORTH);

        List<Conversacion> conversaciones = gestor.getConversacionesUsuarioActivo();
        if (conversaciones.isEmpty()) {
            JPanel panelVacio = new JPanel(new BorderLayout());
            panelVacio.setBackground(Color.WHITE);
            panelVacio.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
            JLabel vacio = new JLabel("No tienes conversaciones todavía. Ve a Tienda y pulsa 'Mensaje' en un artículo.", SwingConstants.CENTER);
            vacio.setFont(new Font("SansSerif", Font.ITALIC, 15));
            vacio.setForeground(COLOR_TEXTO_SECUNDARIO);
            panelVacio.add(vacio, BorderLayout.CENTER);
            contenedor.add(panelVacio, BorderLayout.CENTER);
            mostrarContenido(contenedor);
            return;
        }

        JPanel panelDetalleChat = new JPanel(new BorderLayout());
        panelDetalleChat.setBackground(COLOR_FONDO_GRIS);

        JPanel listaIzquierda = new JPanel();
        listaIzquierda.setLayout(new BoxLayout(listaIzquierda, BoxLayout.Y_AXIS));
        listaIzquierda.setBackground(Color.WHITE);
        listaIzquierda.setBorder(new EmptyBorder(8, 8, 8, 8));

        for (Conversacion conv : conversaciones) {
            Usuario otro = conv.getComprador() == gestor.getUsuarioActivo()
                    ? conv.getVendedor() : conv.getComprador();
            String ultimoMsg = conv.getMensajes().isEmpty()
                    ? "Sin mensajes aún"
                    : conv.getMensajes().get(conv.getMensajes().size() - 1).getTexto();

            JPanel item = new JPanel(new BorderLayout(10, 4));
            item.setBackground(Color.WHITE);
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE),
                    new EmptyBorder(10, 10, 10, 10)));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

            JLabel lblMini = new JLabel(cargarIcono(conv.getArticulo().getRutaImagen(), 46, 46));
            JLabel lblInfo = new JLabel("<html><b>" + conv.getArticulo().getTitulo() + "</b><br>"
                    + "<span style='color:#007782'>" + otro.getNombreUsuario() + "</span> · "
                    + "<font color='gray'>" + ultimoMsg + "</font></html>");

            item.add(lblMini, BorderLayout.WEST);
            item.add(lblInfo, BorderLayout.CENTER);

            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    panelDetalleChat.removeAll();
                    panelDetalleChat.add(new PanelChat(conv, gestor.getUsuarioActivo(), null), BorderLayout.CENTER);
                    panelDetalleChat.revalidate();
                    panelDetalleChat.repaint();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    item.setBackground(new Color(233, 242, 243));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    item.setBackground(Color.WHITE);
                }
            });

            listaIzquierda.add(item);
        }

        // Abrir la primera conversación por defecto
        panelDetalleChat.add(new PanelChat(conversaciones.get(0), gestor.getUsuarioActivo(), null), BorderLayout.CENTER);

        JScrollPane scrollLista = new JScrollPane(listaIzquierda);
        scrollLista.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
        scrollLista.setPreferredSize(new Dimension(330, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, panelDetalleChat);
        split.setDividerLocation(340);
        split.setBorder(null);
        split.setOpaque(false);

        contenedor.add(split, BorderLayout.CENTER);
        mostrarContenido(contenedor);
    }
    public boolean asegurarSesion() {
        if (gestor.getUsuarioActivo() != null) {
            return true;
        }
        DialogoAuth dialogo = new DialogoAuth(this, gestor);
        dialogo.setVisible(true);
        if (dialogo.isAutenticado()) {
            actualizarEstadoSesionUI();
            return true;
        }
        return false;
    }

    private void gestionarBotonAuth() {
        if (gestor.getUsuarioActivo() != null) {
            int confirmar = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que quieres cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION);
            if (confirmar == JOptionPane.YES_OPTION) {
                gestor.cerrarSesion();
                actualizarEstadoSesionUI();
            }
        } else {
            asegurarSesion();
        }
    }

    public void actualizarEstadoSesionUI() {
        btnEstadisticas.setVisible(gestor.esAdministradorActivo());
        Usuario activo = gestor.getUsuarioActivo();
        if (activo != null) {
            btnLogin.setText("Cerrar sesión");
            btnPerfil.setText(activo.getNombreUsuario());
            btnPerfil.setVisible(true);
            lblSaldoHeader.setText(String.format("Saldo: %.2f €", activo.getSaldo()));
        } else {
            btnLogin.setText("Regístrate | Inicia sesión");
            btnPerfil.setVisible(false);
            lblSaldoHeader.setText("");
        }
        mostrarCatalogo(gestor.getArticulosDisponibles(), "Novedades en UrbanDeal");
    }
}