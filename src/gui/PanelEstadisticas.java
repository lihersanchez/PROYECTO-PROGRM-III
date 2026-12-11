package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import domain.EstadisticaUsuario;
import domain.GestorTienda;

public class PanelEstadisticas extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color COLOR_BORDE = new Color(213, 227, 228);

    private final GestorTienda gestor;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final GraficoBarrasPanel panelGrafico;

    private JLabel lblKpiUsuarios;
    private JLabel lblKpiOperaciones;
    private JLabel lblKpiVolumen;
    private JLabel lblKpiComisiones;

    public PanelEstadisticas(GestorTienda gestor) {
        super(new BorderLayout(14, 14));
        this.gestor = gestor;
        setBackground(JFramePrincipal.COLOR_FONDO_GRIS);
        setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel zonaNorte = new JPanel(new BorderLayout(12, 12));
        zonaNorte.setOpaque(false);

        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setOpaque(false);
        JLabel titulo = new JLabel("Panel de Administración y Estadísticas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(new Color(25, 50, 54));

        JButton actualizar = JFramePrincipal.crearBotonConResaltado("Actualizar datos");
        actualizar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        actualizar.setForeground(Color.WHITE);
        actualizar.setFont(new Font("SansSerif", Font.BOLD, 13));
        actualizar.addActionListener(e -> cargarDatos());

        barraTitulo.add(titulo, BorderLayout.WEST);
        barraTitulo.add(actualizar, BorderLayout.EAST);

        JPanel gridKpis = new JPanel(new GridLayout(1, 4, 14, 0));
        gridKpis.setOpaque(false);
        lblKpiUsuarios = new JLabel("0");
        lblKpiOperaciones = new JLabel("0");
        lblKpiVolumen = new JLabel("0,00 €");
        lblKpiComisiones = new JLabel("0,00 €");

        gridKpis.add(crearTarjetaKpi("Usuarios registrados", lblKpiUsuarios));
        gridKpis.add(crearTarjetaKpi("Compras completadas", lblKpiOperaciones));
        gridKpis.add(crearTarjetaKpi("Volumen en artículos", lblKpiVolumen));
        gridKpis.add(crearTarjetaKpi("Ingresos envíos y tasas", lblKpiComisiones));

        zonaNorte.add(barraTitulo, BorderLayout.NORTH);
        zonaNorte.add(gridKpis, BorderLayout.CENTER);
        add(zonaNorte, BorderLayout.NORTH);

        String[] columnas = {
            "Usuario", "Publicados", "En venta", "Compras", "Ventas", "Gastado (€)", "Ingresos (€)"
        };
        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int col) {
                return switch (col) {
                    case 0 -> String.class;
                    case 1, 2, 3, 4 -> Integer.class;
                    default -> Double.class;
                };
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setFillsViewportHeight(true);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(233, 242, 243));
        tabla.setRowSorter(new TableRowSorter<>(modelo));

        DefaultTableCellRenderer renderCeldas = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 250, 250));
                }
                if (column == 0) {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                }
                if (value instanceof Double) {
                    setText(String.format("%.2f €", (Double) value));
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, renderCeldas);
        tabla.setDefaultRenderer(Integer.class, renderCeldas);
        tabla.setDefaultRenderer(Double.class, renderCeldas);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() != -1) {
                    int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
                    String usuario = (String) modelo.getValueAt(fila, 0);
                    int publicados = (int) modelo.getValueAt(fila, 1);
                    int compras = (int) modelo.getValueAt(fila, 3);
                    int ventas = (int) modelo.getValueAt(fila, 4);
                    double gastado = (double) modelo.getValueAt(fila, 5);
                    double ingresos = (double) modelo.getValueAt(fila, 6);

                    JOptionPane.showMessageDialog(PanelEstadisticas.this,
                            String.format("Resumen de %s:\n- Artículos publicados: %d\n- Compras: %d (%.2f €)\n- Ventas: %d (%.2f €)",
                                    usuario, publicados, compras, gastado, ventas, ingresos),
                            "Detalle de usuario", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));

        panelGrafico = new GraficoBarrasPanel();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTabla, panelGrafico);
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setOpaque(false);

        add(split, BorderLayout.CENTER);

        JLabel lblPie = new JLabel("Haz doble clic sobre un usuario de la tabla para ver su ficha detallada o pulsa en las cabeceras para ordenar.");
        lblPie.setForeground(new Color(84, 105, 109));
        add(lblPie, BorderLayout.SOUTH);

        cargarDatos();
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTit.setForeground(new Color(84, 105, 109));

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblValor.setForeground(JFramePrincipal.COLOR_PRIMARIO);

        card.add(lblTit);
        card.add(Box.createVerticalStrut(4));
        card.add(lblValor);
        return card;
    }

    private void cargarDatos() {
        modelo.setRowCount(0);
        List<EstadisticaUsuario> datos = gestor.getEstadisticasUsuarios();
        int compras = 0;
        double articulos = 0, envios = 0, tasas = 0;
        for (EstadisticaUsuario dato : datos) {
            modelo.addRow(new Object[] {
                dato.getUsuario(), dato.getPublicados(), dato.getDisponibles(),
                dato.getCompras(), dato.getVentas(), dato.getGastado(), dato.getIngresos()
            });
            compras += dato.getCompras();
            articulos += dato.getImporteArticulos();
            envios += dato.getEnvios();
            tasas += dato.getTasas();
        }
        lblKpiUsuarios.setText(String.valueOf(datos.size()));
        lblKpiOperaciones.setText(String.valueOf(compras));
        lblKpiVolumen.setText(String.format("%.2f €", articulos));
        lblKpiComisiones.setText(String.format("%.2f €", envios + tasas));
        panelGrafico.setDatos(datos);
    }

    private static class GraficoBarrasPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private List<EstadisticaUsuario> datos = new ArrayList<>();

        public GraficoBarrasPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(360, 0));
            setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1, true));
        }

        public void setDatos(List<EstadisticaUsuario> datos) {
            this.datos = datos;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(new Color(25, 50, 54));
            g2.drawString("Actividad económica por usuario (€)", 18, 28);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(JFramePrincipal.COLOR_PRIMARIO);
            g2.fillRect(18, 40, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Ingresos ventas", 35, 50);

            g2.setColor(new Color(235, 140, 60));
            g2.fillRect(140, 40, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Gasto compras", 157, 50);

            if (datos.isEmpty()) {
                g2.dispose();
                return;
            }

            double maxVal = 10.0;
            for (EstadisticaUsuario d : datos) {
                maxVal = Math.max(maxVal, Math.max(d.getIngresos(), d.getGastado()));
            }

            int margenIzq = 20;
            int margenDer = 20;
            int baseY = getHeight() - 45;
            int altoMax = Math.max(60, baseY - 80);
            int anchoDisp = Math.max(100, getWidth() - margenIzq - margenDer);
            int grupoAncho = anchoDisp / datos.size();
            int barraAncho = Math.min(26, Math.max(10, grupoAncho / 3));

            g2.setColor(COLOR_BORDE);
            g2.drawLine(margenIzq, baseY, getWidth() - margenDer, baseY);

            for (int i = 0; i < datos.size(); i++) {
                EstadisticaUsuario d = datos.get(i);
                int centroX = margenIzq + i * grupoAncho + grupoAncho / 2;

                int hIngresos = (int) ((d.getIngresos() / maxVal) * altoMax);
                int hGastado = (int) ((d.getGastado() / maxVal) * altoMax);

                g2.setColor(JFramePrincipal.COLOR_PRIMARIO);
                g2.fillRoundRect(centroX - barraAncho - 2, baseY - hIngresos, barraAncho, hIngresos, 4, 4);

                g2.setColor(new Color(235, 140, 60));
                g2.fillRoundRect(centroX + 2, baseY - hGastado, barraAncho, hGastado, 4, 4);

                g2.setColor(new Color(25, 50, 54));
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                String nombre = d.getUsuario();
                int textoW = g2.getFontMetrics().stringWidth(nombre);
                g2.drawString(nombre, centroX - textoW / 2, baseY + 18);
            }
            g2.dispose();
        }
    }
}