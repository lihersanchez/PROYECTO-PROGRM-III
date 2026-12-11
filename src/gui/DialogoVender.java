package gui;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import domain.Articulo;
import domain.Categoria;
import domain.EstadoArticulo;
import domain.GestorTienda;
import domain.Subcategoria;

public class DialogoVender extends JDialog {
    private static final long serialVersionUID = 1L;
    private boolean publicado = false;
    private String rutaSeleccionada = "resources/images/logo.jpg";

    public DialogoVender(JFrame padre, GestorTienda gestor) {
        super(padre, "Publicar un artículo en UrbanDeal", true);
        setSize(680, 470);
        setLocationRelativeTo(padre);

        JPanel root = new JPanel(new BorderLayout(16, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel panelFoto = new JPanel(new BorderLayout(8, 8));
        panelFoto.setBackground(new Color(248, 250, 252));
        panelFoto.setPreferredSize(new Dimension(230, 0));
        panelFoto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 230)),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel lblPreview = new JLabel(JFramePrincipal.cargarIcono(rutaSeleccionada, 200, 220));
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblNombreArchivo = new JLabel("Imagen por defecto", SwingConstants.CENTER);
        lblNombreArchivo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblNombreArchivo.setForeground(Color.GRAY);

        JButton btnFoto = JFramePrincipal.crearBotonConResaltado("Subir fotografía...");
        btnFoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                rutaSeleccionada = f.getAbsolutePath();
                lblNombreArchivo.setText(f.getName());
                lblPreview.setIcon(JFramePrincipal.cargarIcono(rutaSeleccionada, 200, 220));
            }
        });

        panelFoto.add(lblNombreArchivo, BorderLayout.NORTH);
        panelFoto.add(lblPreview, BorderLayout.CENTER);
        panelFoto.add(btnFoto, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTitulo = new JTextField();
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JTextField txtMarca = new JTextField();
        JTextField txtTalla = new JTextField();
        JTextField txtPrecio = new JTextField();

        JComboBox<Categoria> cbCategoria = new JComboBox<>(Categoria.values());
        JComboBox<Subcategoria> cbSubcategoria = new JComboBox<>();
        JComboBox<EstadoArticulo> cbEstado = new JComboBox<>(EstadoArticulo.values());

        cbCategoria.addActionListener(e -> actualizarSubcategorias(cbCategoria, cbSubcategoria));
        actualizarSubcategorias(cbCategoria, cbSubcategoria);

        agregarFila(form, gbc, 0, "Título *:", txtTitulo);
        agregarFila(form, gbc, 1, "Descripción:", new JScrollPane(txtDesc));
        agregarFila(form, gbc, 2, "Marca:", txtMarca);
        agregarFila(form, gbc, 3, "Talla:", txtTalla);
        agregarFila(form, gbc, 4, "Precio (€) *:", txtPrecio);
        agregarFila(form, gbc, 5, "Categoría:", cbCategoria);
        agregarFila(form, gbc, 6, "Subcategoría:", cbSubcategoria);
        agregarFila(form, gbc, 7, "Estado:", cbEstado);

        JButton btnPublicar = JFramePrincipal.crearBotonConResaltado("Publicar artículo");
        btnPublicar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        btnPublicar.setForeground(Color.WHITE);
        btnPublicar.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnPublicar.addActionListener(e -> {
            try {
                String titulo = txtTitulo.getText().trim();
                double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
                if (titulo.isEmpty() || precio <= 0) {
                    throw new IllegalArgumentException();
                }
                Articulo nuevo = new Articulo(
                        titulo,
                        txtDesc.getText().trim(),
                        txtMarca.getText().trim().isEmpty() ? "Sin marca" : txtMarca.getText().trim(),
                        txtTalla.getText().trim().isEmpty() ? "Única" : txtTalla.getText().trim(),
                        precio,
                        (Categoria) cbCategoria.getSelectedItem(),
                        (Subcategoria) cbSubcategoria.getSelectedItem(),
                        (EstadoArticulo) cbEstado.getSelectedItem(),
                        gestor.getUsuarioActivo(),
                        rutaSeleccionada);
                gestor.publicarArticulo(nuevo);
                publicado = true;
                JOptionPane.showMessageDialog(this, "¡Artículo publicado con éxito!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Revisa el título e introduce un precio numérico válido.",
                        "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.setBackground(Color.WHITE);
        sur.add(btnPublicar);

        root.add(panelFoto, BorderLayout.WEST);
        root.add(form, BorderLayout.CENTER);
        root.add(sur, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.25;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        panel.add(comp, gbc);
    }

    private void actualizarSubcategorias(JComboBox<Categoria> cbCat, JComboBox<Subcategoria> cbSub) {
        Categoria sel = (Categoria) cbCat.getSelectedItem();
        cbSub.removeAllItems();
        for (Subcategoria sub : Subcategoria.values()) {
            if (sub.perteneceACategoria(sel)) {
                cbSub.addItem(sub);
            }
        }
    }

    public boolean isPublicado() {
        return publicado;
    }
}