package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

import domain.Articulo;
import domain.GestorTienda;
import domain.Transaccion;
import domain.Usuario;

public class DialogoPerfil extends JDialog {
    private static final long serialVersionUID = 1L;

    public DialogoPerfil(JFrame padre, GestorTienda gestor) {
        super(padre, "Perfil de usuario", true);
        Usuario u = gestor.getUsuarioActivo();
        setTitle("Perfil de " + u.getNombreUsuario());
        setSize(640, 480);
        setLocationRelativeTo(padre);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JLabel lblInfo = new JLabel(String.format("Usuario: %s (%s) | Saldo: %.2f €",
                u.getNombreUsuario(), u.getCiudad(), u.getSaldo()));
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton btnRecargar = JFramePrincipal.crearBotonConResaltado("+ Recargar 50 €");
        btnRecargar.addActionListener(e -> {
            gestor.recargarSaldo(50.0);
            lblInfo.setText(String.format("Usuario: %s (%s) | Saldo: %.2f €",
                    u.getNombreUsuario(), u.getCiudad(), u.getSaldo()));
            JOptionPane.showMessageDialog(this, "Se han añadido 50,00 € a tu monedero.");
        });
        top.add(lblInfo);
        top.add(btnRecargar);

        JTabbedPane tabs = new JTabbedPane();

        // Pestaña Mi Armario con opciones de editar precio (UPDATE) y eliminar (DELETE)
        List<Articulo> articulosArmario = new ArrayList<>(u.getArticulosEnVenta());
        DefaultListModel<String> modArmario = new DefaultListModel<>();
        for (Articulo a : articulosArmario) {
            modArmario.addElement(formatearArticuloArmario(a));
        }
        JList<String> listaArmario = new JList<>(modArmario);

        JPanel panelArmario = new JPanel(new BorderLayout(8, 8));
        panelArmario.add(new JScrollPane(listaArmario), BorderLayout.CENTER);

        JPanel botonesArmario = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        JButton btnEditarPrecio = JFramePrincipal.crearBotonConResaltado("Editar precio");
        JButton btnEliminar = JFramePrincipal.crearBotonConResaltado("Eliminar artículo");

        btnEditarPrecio.addActionListener(e -> {
            int idx = listaArmario.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona un artículo primero.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Articulo art = articulosArmario.get(idx);
            if (art.isVendido()) {
                JOptionPane.showMessageDialog(this, "No se puede modificar un artículo ya vendido.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String entrada = JOptionPane.showInputDialog(this,
                    "Nuevo precio (€) para \"" + art.getTitulo() + "\":",
                    String.format("%.2f", art.getPrecio()).replace(",", "."));
            if (entrada == null) {
                return;
            }
            try {
                double nuevoPrecio = Double.parseDouble(entrada.trim().replace(",", "."));
                if (nuevoPrecio <= 0) {
                    throw new NumberFormatException();
                }
                if (gestor.actualizarPrecioArticulo(art, nuevoPrecio)) {
                    modArmario.set(idx, formatearArticuloArmario(art));
                    JOptionPane.showMessageDialog(this, "Precio actualizado correctamente.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Introduce un precio numérico válido mayor que 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            int idx = listaArmario.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona un artículo primero.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Articulo art = articulosArmario.get(idx);
            if (art.isVendido()) {
                JOptionPane.showMessageDialog(this, "No se puede eliminar un artículo ya vendido.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirmar = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que quieres eliminar \"" + art.getTitulo() + "\"?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (confirmar == JOptionPane.YES_OPTION && gestor.eliminarArticulo(art)) {
                articulosArmario.remove(idx);
                modArmario.remove(idx);
                tabs.setTitleAt(0, "Mi Armario (" + articulosArmario.size() + ")");
                JOptionPane.showMessageDialog(this, "Artículo eliminado correctamente.");
            }
        });

        botonesArmario.add(btnEditarPrecio);
        botonesArmario.add(btnEliminar);
        panelArmario.add(botonesArmario, BorderLayout.SOUTH);

        tabs.addTab("Mi Armario (" + articulosArmario.size() + ")", panelArmario);

        DefaultListModel<String> modFavs = new DefaultListModel<>();
        for (Articulo a : u.getFavoritos()) {
            modFavs.addElement(a.getTitulo() + " (" + a.getMarca() + ") - " + String.format("%.2f €", a.getPrecio()));
        }
        tabs.addTab("Favoritos (" + u.getFavoritos().size() + ")", new JScrollPane(new JList<>(modFavs)));

        DefaultListModel<String> modCompras = new DefaultListModel<>();
        for (Transaccion t : u.getHistorialCompras()) {
            modCompras.addElement(String.format("Pedido #%d: %s - Total: %.2f €",
                    t.getCodigoPedido(), t.getArticulo().getTitulo(), t.getTotalPagado()));
        }
        tabs.addTab("Mis Compras (" + u.getHistorialCompras().size() + ")", new JScrollPane(new JList<>(modCompras)));

        root.add(top, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        add(root);
    }

    private String formatearArticuloArmario(Articulo a) {
        return a.getTitulo() + " - " + String.format("%.2f €", a.getPrecio())
                + (a.isVendido() ? " [VENDIDO]" : " [EN VENTA]");
    }
}
