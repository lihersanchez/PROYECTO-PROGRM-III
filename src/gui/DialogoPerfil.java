package gui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import domain.Articulo;
import domain.GestorTienda;
import domain.Transaccion;
import domain.Usuario;

public class DialogoPerfil extends JDialog {
    private static final long serialVersionUID = 1L;
    private final GestorTienda gestor;
    private final Usuario usuario;
    private JLabel lblSaldo;
    private JLabel lblResumen;
    private JTabbedPane tabs;

    private ModeloTablaArmario modeloArmario;
    private JTable tablaArmario;

    public DialogoPerfil(JFrame padre, GestorTienda gestor) {
        super(padre, "Perfil de usuario", true);
        this.gestor = gestor;
        this.usuario = gestor.getUsuarioActivo();

        setTitle("Perfil de " + usuario.getNombreUsuario() + " — UrbanDeal");
        setSize(820, 540);
        setLocationRelativeTo(padre);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBackground(new Color(245, 248, 250));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 230)),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel panelDatosUsuario = new JPanel(new GridLayout(2, 1, 2, 2));
        panelDatosUsuario.setOpaque(false);
        JLabel lblNombre = new JLabel(usuario.getNombreUsuario() + "  (" + usuario.getCiudad() + ")");
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblResumen = new JLabel();
        lblResumen.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblResumen.setForeground(Color.DARK_GRAY);
        panelDatosUsuario.add(lblNombre);
        panelDatosUsuario.add(lblResumen);

        JPanel panelMonedero = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        panelMonedero.setOpaque(false);
        lblSaldo = new JLabel();
        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSaldo.setForeground(JFramePrincipal.COLOR_PRIMARIO);

        JButton btnRecargar = JFramePrincipal.crearBotonConResaltado("+ Recargar saldo");
        btnRecargar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        btnRecargar.setForeground(Color.WHITE);
        btnRecargar.addActionListener(e -> recargarSaldoPersonalizado());

        panelMonedero.add(lblSaldo);
        panelMonedero.add(btnRecargar);

        header.add(panelDatosUsuario, BorderLayout.CENTER);
        header.add(panelMonedero, BorderLayout.EAST);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabs.addTab("", crearPanelArmario());
        tabs.addTab("", crearPanelFavoritos());
        tabs.addTab("", crearPanelCompras());
        actualizarCabeceraYTitulos();

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel crearPanelArmario() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        modeloArmario = new ModeloTablaArmario(new ArrayList<>(usuario.getArticulosEnVenta()));
        tablaArmario = new JTable(modeloArmario);
        configurarTabla(tablaArmario);

        tablaArmario.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(new Font("SansSerif", Font.BOLD, 12));
                if ("VENDIDO".equals(value)) {
                    c.setForeground(new Color(180, 40, 40));
                } else {
                    c.setForeground(new Color(0, 130, 100));
                }
                return c;
            }
        });

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        barraAcciones.setBackground(Color.WHITE);

        JButton btnEditar = JFramePrincipal.crearBotonConResaltado("Editar precio");
        JButton btnEliminar = JFramePrincipal.crearBotonConResaltado("Eliminar artículo");
        btnEliminar.setForeground(new Color(180, 40, 40));

        btnEditar.addActionListener(e -> editarPrecioSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        barraAcciones.add(btnEditar);
        barraAcciones.add(btnEliminar);

        panel.add(new JScrollPane(tablaArmario), BorderLayout.CENTER);
        panel.add(barraAcciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelFavoritos() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        List<Articulo> favs = new ArrayList<>(usuario.getFavoritos());
        ModeloTablaFavoritos modFavs = new ModeloTablaFavoritos(favs);
        JTable tablaFavs = new JTable(modFavs);
        configurarTabla(tablaFavs);

        JButton btnQuitarFav = JFramePrincipal.crearBotonConResaltado("Quitar de favoritos");
        btnQuitarFav.addActionListener(e -> {
            int filaVista = tablaFavs.getSelectedRow();
            if (filaVista < 0) {
                JOptionPane.showMessageDialog(this, "Selecciona un artículo de favoritos.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int filaModelo = tablaFavs.convertRowIndexToModel(filaVista);
            Articulo art = favs.get(filaModelo);
            gestor.toggleFavorito(art);
            favs.remove(filaModelo);
            modFavs.fireTableDataChanged();
            actualizarCabeceraYTitulos();
        });

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.setBackground(Color.WHITE);
        sur.add(btnQuitarFav);

        panel.add(new JScrollPane(tablaFavs), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelCompras() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        ModeloTablaCompras modCompras = new ModeloTablaCompras(usuario.getHistorialCompras());
        JTable tablaCompras = new JTable(modCompras);
        configurarTabla(tablaCompras);

        panel.add(new JScrollPane(tablaCompras), BorderLayout.CENTER);
        return panel;
    }

    private void configurarTabla(JTable tabla) {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(240, 244, 248));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setRowSorter(new TableRowSorter<>(tabla.getModel()));
    }

    private void recargarSaldoPersonalizado() {
        String[] opciones = { "10 €", "25 €", "50 €", "100 €" };
        String sel = (String) JOptionPane.showInputDialog(this,
                "Selecciona el importe a añadir a tu monedero:",
                "Recargar saldo", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[2]);
        if (sel != null) {
            double importe = Double.parseDouble(sel.replace(" €", ""));
            gestor.recargarSaldo(importe);
            actualizarCabeceraYTitulos();
            JOptionPane.showMessageDialog(this, String.format("Se han añadido %.2f € a tu monedero.", importe));
        }
    }

    private void editarPrecioSeleccionado() {
        int filaVista = tablaArmario.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un artículo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int filaModelo = tablaArmario.convertRowIndexToModel(filaVista);
        Articulo art = modeloArmario.getArticuloAt(filaModelo);
        if (art.isVendido()) {
            JOptionPane.showMessageDialog(this, "No se puede modificar un artículo ya vendido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String entrada = JOptionPane.showInputDialog(this,
                "Nuevo precio (€) para \"" + art.getTitulo() + "\":",
                String.format("%.2f", art.getPrecio()).replace(',', '.'));
        if (entrada == null) return;
        try {
            double nuevoPrecio = Double.parseDouble(entrada.trim().replace(',', '.'));
            if (nuevoPrecio <= 0) throw new NumberFormatException();
            if (gestor.actualizarPrecioArticulo(art, nuevoPrecio)) {
                modeloArmario.fireTableRowsUpdated(filaModelo, filaModelo);
                JOptionPane.showMessageDialog(this, "Precio actualizado correctamente.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Introduce un precio numérico válido mayor que 0.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        int filaVista = tablaArmario.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un artículo primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int filaModelo = tablaArmario.convertRowIndexToModel(filaVista);
        Articulo art = modeloArmario.getArticuloAt(filaModelo);
        if (art.isVendido()) {
            JOptionPane.showMessageDialog(this, "No se puede eliminar un artículo ya vendido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres eliminar \"" + art.getTitulo() + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION && gestor.eliminarArticulo(art)) {
            modeloArmario.eliminarFila(filaModelo);
            actualizarCabeceraYTitulos();
            JOptionPane.showMessageDialog(this, "Artículo eliminado correctamente.");
        }
    }

    private void actualizarCabeceraYTitulos() {
        lblSaldo.setText(String.format("Saldo: %.2f €", usuario.getSaldo()));
        long vendidos = usuario.getArticulosEnVenta().stream().filter(Articulo::isVendido).count();
        lblResumen.setText(String.format("Email: %s  |  En venta: %d  |  Vendidos: %d  |  Compras: %d",
                usuario.getEmail(),
                usuario.getArticulosEnVenta().size() - vendidos,
                vendidos,
                usuario.getHistorialCompras().size()));

        tabs.setTitleAt(0, "Mi Armario (" + usuario.getArticulosEnVenta().size() + ")");
        tabs.setTitleAt(1, "Favoritos (" + usuario.getFavoritos().size() + ")");
        tabs.setTitleAt(2, "Mis Compras (" + usuario.getHistorialCompras().size() + ")");
    }

    private static class ModeloTablaArmario extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] cols = { "Artículo", "Marca", "Categoría", "Precio", "Estado", "Likes" };
        private final List<Articulo> datos;

        public ModeloTablaArmario(List<Articulo> datos) { this.datos = datos; }
        public Articulo getArticuloAt(int row) { return datos.get(row); }
        public void eliminarFila(int row) { datos.remove(row); fireTableRowsDeleted(row, row); }

        @Override public int getRowCount() { return datos.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Articulo a = datos.get(row);
            return switch (col) {
                case 0 -> a.getTitulo();
                case 1 -> a.getMarca();
                case 2 -> a.getCategoria().toString();
                case 3 -> String.format("%.2f €", a.getPrecio());
                case 4 -> a.isVendido() ? "VENDIDO" : "EN VENTA";
                case 5 -> a.getLikes();
                default -> "";
            };
        }
    }

    private static class ModeloTablaFavoritos extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] cols = { "Artículo", "Marca", "Talla", "Vendedor", "Precio", "Disponibilidad" };
        private final List<Articulo> datos;

        public ModeloTablaFavoritos(List<Articulo> datos) { this.datos = datos; }
        @Override public int getRowCount() { return datos.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Articulo a = datos.get(row);
            return switch (col) {
                case 0 -> a.getTitulo();
                case 1 -> a.getMarca();
                case 2 -> a.getTalla();
                case 3 -> a.getVendedor().getNombreUsuario();
                case 4 -> String.format("%.2f €", a.getPrecio());
                case 5 -> a.isVendido() ? "Vendido" : "Disponible";
                default -> "";
            };
        }
    }

    private static class ModeloTablaCompras extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] cols = { "Pedido", "Artículo", "Vendedor", "Artículo (€)", "Envío + Tasa", "Total Pagado", "Fecha" };
        private final List<Transaccion> datos;
        private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        public ModeloTablaCompras(List<Transaccion> datos) { this.datos = datos; }
        @Override public int getRowCount() { return datos.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int col) { return cols[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Transaccion t = datos.get(row);
            return switch (col) {
                case 0 -> "#" + t.getCodigoPedido();
                case 1 -> t.getArticulo().getTitulo();
                case 2 -> t.getVendedor().getNombreUsuario();
                case 3 -> String.format("%.2f €", t.getPrecioArticulo());
                case 4 -> String.format("%.2f €", t.getCosteEnvio() + t.getTasaProteccionComprador());
                case 5 -> String.format("%.2f €", t.getTotalPagado());
                case 6 -> t.getFechaCompra() != null ? t.getFechaCompra().format(fmt) : "-";
                default -> "";
            };
        }
    }
}