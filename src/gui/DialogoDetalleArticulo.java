package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import domain.Articulo;
import domain.GestorTienda;
import domain.Transaccion;

public class DialogoDetalleArticulo extends JDialog {
    private static final long serialVersionUID = 1L;
    private boolean comprado = false;
    private boolean quiereContactar = false;
    private int indiceFoto = 0;

    public DialogoDetalleArticulo(JFramePrincipal padre, GestorTienda gestor, Articulo art) {
        super(padre, art.getTitulo(), true);
        setSize(760, 500);
        setLocationRelativeTo(padre);

        JPanel root = new JPanel(new BorderLayout(20, 15));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel panelGaleria = new JPanel(new BorderLayout(8, 8));
        panelGaleria.setBackground(new Color(248, 250, 252));
        panelGaleria.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235)),
                new EmptyBorder(10, 10, 10, 10)));

        List<ImageIcon> fotos = JFramePrincipal.cargarFotosArticulo(art.getRutaImagen(), 320, 320);
        JLabel lblImg = new JLabel(fotos.get(0));
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblContador = new JLabel("Foto 1 de " + fotos.size(), SwingConstants.CENTER);
        lblContador.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblContador.setForeground(Color.GRAY);

        JButton btnAnt = new JButton("◀");
        JButton btnSig = new JButton("▶");
        btnAnt.setEnabled(fotos.size() > 1);
        btnSig.setEnabled(fotos.size() > 1);

        btnAnt.addActionListener(e -> {
            indiceFoto = (indiceFoto - 1 + fotos.size()) % fotos.size();
            lblImg.setIcon(fotos.get(indiceFoto));
            lblContador.setText("Foto " + (indiceFoto + 1) + " de " + fotos.size());
        });
        btnSig.addActionListener(e -> {
            indiceFoto = (indiceFoto + 1) % fotos.size();
            lblImg.setIcon(fotos.get(indiceFoto));
            lblContador.setText("Foto " + (indiceFoto + 1) + " de " + fotos.size());
        });

        JPanel barraNavFotos = new JPanel(new BorderLayout());
        barraNavFotos.setOpaque(false);
        barraNavFotos.add(btnAnt, BorderLayout.WEST);
        barraNavFotos.add(lblContador, BorderLayout.CENTER);
        barraNavFotos.add(btnSig, BorderLayout.EAST);

        panelGaleria.add(lblImg, BorderLayout.CENTER);
        panelGaleria.add(barraNavFotos, BorderLayout.SOUTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);

        JLabel lblCategoria = new JLabel(art.getCategoria() + " > " + art.getSubcategoria());
        lblCategoria.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCategoria.setForeground(Color.GRAY);

        JLabel lblTit = new JLabel(art.getTitulo());
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 21));

        double tasa = art.getPrecio() * 0.05 + 0.70;
        JLabel lblPrec = new JLabel(String.format("%.2f €", art.getPrecio()));
        lblPrec.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblPrec.setForeground(JFramePrincipal.COLOR_PRIMARIO);

        JLabel lblTasa = new JLabel(String.format("+ %.2f € Protección al comprador", tasa));
        lblTasa.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTasa.setForeground(Color.GRAY);

        JTextArea txtDesc = new JTextArea(art.getDescripcion());
        txtDesc.setWrapStyleWord(true);
        txtDesc.setLineWrap(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(new Color(248, 249, 250));
        txtDesc.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel gridSpecs = new JPanel(new GridLayout(3, 2, 6, 4));
        gridSpecs.setBackground(Color.WHITE);
        gridSpecs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
        gridSpecs.add(new JLabel("Marca: " + art.getMarca()));
        gridSpecs.add(new JLabel("Talla: " + art.getTalla()));
        gridSpecs.add(new JLabel("Estado: " + art.getEstado()));
        gridSpecs.add(new JLabel("Likes: ♥ " + art.getLikes()));
        gridSpecs.add(new JLabel("Vendedor: " + art.getVendedor().getNombreUsuario()));
        gridSpecs.add(new JLabel("Ubicación: " + art.getVendedor().getCiudad()));

        JComboBox<String> cbEnvio = new JComboBox<>(new String[] {
                "Punto Pack - 2.99 €",
                "Envío a domicilio - 4.99 €"
        });
        cbEnvio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel lblTotal = new JLabel();
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        Runnable actualizarTotal = () -> {
            double envio = cbEnvio.getSelectedIndex() == 0 ? 2.99 : 4.99;
            lblTotal.setText(String.format("Total final con envío: %.2f €", art.getPrecio() + tasa + envio));
        };
        actualizarTotal.run();
        cbEnvio.addActionListener(e -> actualizarTotal.run());

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton btnComprar = JFramePrincipal.crearBotonConResaltado("Comprar ahora");
        btnComprar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        btnComprar.setForeground(Color.WHITE);
        btnComprar.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnComprar.addActionListener(e -> {
            if (!padre.asegurarSesion()) return;
            double costeEnvio = cbEnvio.getSelectedIndex() == 0 ? 2.99 : 4.99;
            try {
                Transaccion t = gestor.comprarArticulo(art, costeEnvio);
                comprado = true;
                JOptionPane.showMessageDialog(this,
                        String.format("¡Compra realizada!\nPedido #%d\nTotal pagado: %.2f €",
                                t.getCodigoPedido(), t.getTotalPagado()),
                        "Confirmación de compra", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar la compra", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnChat = JFramePrincipal.crearBotonConResaltado("Contactar vendedor");
        btnChat.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnChat.addActionListener(e -> {
            quiereContactar = true;
            dispose();
        });

        panelBotones.add(btnComprar);
        panelBotones.add(btnChat);

        info.add(lblCategoria);
        info.add(Box.createVerticalStrut(4));
        info.add(lblTit);
        info.add(Box.createVerticalStrut(6));
        info.add(lblPrec);
        info.add(lblTasa);
        info.add(Box.createVerticalStrut(10));
        info.add(txtDesc);
        info.add(Box.createVerticalStrut(10));
        info.add(gridSpecs);
        info.add(Box.createVerticalStrut(10));
        info.add(cbEnvio);
        info.add(Box.createVerticalStrut(6));
        info.add(lblTotal);
        info.add(Box.createVerticalStrut(12));
        info.add(panelBotones);

        root.add(panelGaleria, BorderLayout.WEST);
        root.add(info, BorderLayout.CENTER);
        setContentPane(root);
    }

    public boolean isComprado() { return comprado; }
    public boolean isQuiereContactar() { return quiereContactar; }
}