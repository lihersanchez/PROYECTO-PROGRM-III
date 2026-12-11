package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import domain.Articulo;
import domain.Conversacion;
import domain.Mensaje;
import domain.Usuario;

public class PanelChat extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color COLOR_BORDE = new Color(213, 227, 228);
    private static final Color BURBUJA_PROPIA = new Color(0, 119, 130);
    private static final Color BURBUJA_OTRO = Color.WHITE;

    private final Conversacion conversacion;
    private final Usuario usuario;
    private final JPanel contenedorMensajes = new JPanel();
    private final JScrollPane scrollMensajes;
    private final JTextField entrada = new JTextField();

    public PanelChat(Conversacion conversacion, Usuario usuario, JFramePrincipal ventanaPrincipal) {
        setLayout(new BorderLayout(12, 12));
        setBackground(JFramePrincipal.COLOR_FONDO_GRIS);
        setBorder(new EmptyBorder(18, 28, 18, 28));
        this.conversacion = conversacion;
        this.usuario = usuario;

        Usuario otro = (usuario == conversacion.getComprador())
                ? conversacion.getVendedor()
                : conversacion.getComprador();
        Articulo art = conversacion.getArticulo();

        JPanel cabecera = new JPanel(new BorderLayout(14, 0));
        cabecera.setBackground(Color.WHITE);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        if (ventanaPrincipal != null) {
            JButton btnAtras = JFramePrincipal.crearBotonConResaltado("← Volver");
            btnAtras.setBackground(new Color(233, 242, 243));
            btnAtras.setForeground(JFramePrincipal.COLOR_PRIMARIO);
            btnAtras.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnAtras.addActionListener(e -> ventanaPrincipal.mostrarConversaciones());
            cabecera.add(btnAtras, BorderLayout.WEST);
        }

        JPanel infoArticulo = new JPanel(new BorderLayout(12, 0));
        infoArticulo.setOpaque(false);
        JLabel lblMiniatura = new JLabel(JFramePrincipal.cargarIcono(art.getRutaImagen(), 48, 48));

        JPanel textosCabecera = new JPanel();
        textosCabecera.setLayout(new BoxLayout(textosCabecera, BoxLayout.Y_AXIS));
        textosCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel(art.getTitulo() + "  ·  " + String.format("%.2f €", art.getPrecio()));
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitulo.setForeground(new Color(25, 50, 54));

        JLabel lblInterlocutor = new JLabel("Conversación con " + otro.getNombreUsuario()
                + " (" + otro.getCiudad() + ")  ·  " + (art.isVendido() ? "Vendido" : "Disponible"));
        lblInterlocutor.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInterlocutor.setForeground(new Color(84, 105, 109));

        textosCabecera.add(lblTitulo);
        textosCabecera.add(Box.createVerticalStrut(3));
        textosCabecera.add(lblInterlocutor);

        infoArticulo.add(lblMiniatura, BorderLayout.WEST);
        infoArticulo.add(textosCabecera, BorderLayout.CENTER);
        cabecera.add(infoArticulo, BorderLayout.CENTER);
        add(cabecera, BorderLayout.NORTH);

        contenedorMensajes.setLayout(new BoxLayout(contenedorMensajes, BoxLayout.Y_AXIS));
        contenedorMensajes.setBackground(JFramePrincipal.COLOR_FONDO_GRIS);
        contenedorMensajes.setBorder(new EmptyBorder(12, 12, 12, 12));

        scrollMensajes = new JScrollPane(contenedorMensajes);
        scrollMensajes.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
        scrollMensajes.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollMensajes, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(0, 8));
        panelInferior.setOpaque(false);

        JPanel barraSugerencias = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraSugerencias.setOpaque(false);
        String[] sugerencias = {
            "¡Hola! ¿Sigue disponible?",
            "¿Podrías enviarlo hoy mismo?",
            "¿Aceptas una pequeña rebaja?"
        };
        for (String sug : sugerencias) {
            JButton chip = JFramePrincipal.crearBotonConResaltado(sug);
            chip.setFont(new Font("SansSerif", Font.PLAIN, 11));
            chip.setBackground(Color.WHITE);
            chip.setForeground(JFramePrincipal.COLOR_PRIMARIO);
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                    new EmptyBorder(4, 10, 4, 10)));
            chip.addActionListener(e -> {
                entrada.setText(sug);
                entrada.requestFocusInWindow();
            });
            barraSugerencias.add(chip);
        }

        JPanel redaccion = new JPanel(new BorderLayout(10, 0));
        redaccion.setBackground(Color.WHITE);
        redaccion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(6, 12, 6, 8)));

        entrada.setFont(new Font("SansSerif", Font.PLAIN, 14));
        entrada.setBorder(null);

        JButton enviar = JFramePrincipal.crearBotonConResaltado("Enviar mensaje");
        enviar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        enviar.setForeground(Color.WHITE);
        enviar.setFont(new Font("SansSerif", Font.BOLD, 13));

        enviar.addActionListener(e -> enviarMensaje());
        entrada.addActionListener(e -> enviarMensaje());

        redaccion.add(entrada, BorderLayout.CENTER);
        redaccion.add(enviar, BorderLayout.EAST);

        panelInferior.add(barraSugerencias, BorderLayout.NORTH);
        panelInferior.add(redaccion, BorderLayout.SOUTH);
        add(panelInferior, BorderLayout.SOUTH);

        actualizarHistorial();
    }

    private void enviarMensaje() {
        String texto = entrada.getText();
        if (texto != null && !texto.trim().isEmpty()) {
            conversacion.enviarMensaje(usuario, texto);
            entrada.setText("");
        }
    }

    public void actualizarHistorial() {
        contenedorMensajes.removeAll();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM HH:mm");

        if (conversacion.getMensajes().isEmpty()) {
            JLabel lblVacio = new JLabel("Aún no hay mensajes. Escribe el primero para iniciar la negociación.");
            lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 13));
            lblVacio.setForeground(new Color(84, 105, 109));
            contenedorMensajes.add(lblVacio);
        } else {
            for (Mensaje m : conversacion.getMensajes()) {
                boolean esMio = m.getEmisor().getNombreUsuario().equals(usuario.getNombreUsuario());
                contenedorMensajes.add(crearFilaBurbuja(m, esMio, formato));
                contenedorMensajes.add(Box.createVerticalStrut(10));
            }
        }

        contenedorMensajes.revalidate();
        contenedorMensajes.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollMensajes.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private JPanel crearFilaBurbuja(Mensaje m, boolean esMio, DateTimeFormatter formato) {
        JPanel fila = new JPanel(new FlowLayout(esMio ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel burbuja = new JPanel();
        burbuja.setLayout(new BoxLayout(burbuja, BoxLayout.Y_AXIS));
        burbuja.setBackground(esMio ? BURBUJA_PROPIA : BURBUJA_OTRO);
        burbuja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(esMio ? BURBUJA_PROPIA : COLOR_BORDE, 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel lblMeta = new JLabel((esMio ? "Tú" : m.getEmisor().getNombreUsuario())
                + " · " + m.getFecha().format(formato));
        lblMeta.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblMeta.setForeground(esMio ? new Color(210, 240, 242) : new Color(84, 105, 109));

        String textoHtml = "<html><body style='width: 340px'>"
                + m.getTexto().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                + "</body></html>";
        JLabel lblTexto = new JLabel(textoHtml);
        lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTexto.setForeground(esMio ? Color.WHITE : new Color(25, 50, 54));

        burbuja.add(lblMeta);
        burbuja.add(Box.createVerticalStrut(4));
        burbuja.add(lblTexto);

        fila.add(burbuja);
        return fila;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        conversacion.agregarPanel(this);
        actualizarHistorial();
    }

    @Override
    public void removeNotify() {
        conversacion.quitarPanel(this);
        super.removeNotify();
    }
}