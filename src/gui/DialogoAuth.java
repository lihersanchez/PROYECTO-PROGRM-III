package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import domain.GestorTienda;

public class DialogoAuth extends JDialog {
    private static final long serialVersionUID = 1L;
    private boolean autenticado = false;

    public DialogoAuth(JFrame padre, GestorTienda gestor) {
        super(padre, "Acceso a UrbanDeal", true);
        setSize(450, 390);
        setLocationRelativeTo(padre);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel banner = new JPanel(new GridLayout(2, 1));
        banner.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        banner.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel lblTitulo = new JLabel("Bienvenido a UrbanDeal");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Compra y vende moda y tecnología de segunda mano");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(225, 245, 242));
        banner.add(lblTitulo);
        banner.add(lblSub);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel pLogin = new JPanel(new GridBagLayout());
        pLogin.setBackground(Color.WHITE);
        pLogin.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pLogin.add(new JLabel("Usuario o Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        pLogin.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pLogin.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        pLogin.add(txtPass, gbc);

        JButton btnEntrar = JFramePrincipal.crearBotonConResaltado("Iniciar sesión");
        btnEntrar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnDemo = JFramePrincipal.crearBotonConResaltado("Acceso rápido (Moreno)");
        btnDemo.addActionListener(e -> {
            gestor.iniciarSesion("Moreno", "1234");
            autenticado = true;
            dispose();
        });

        JPanel pBotonesLogin = new JPanel(new GridLayout(1, 2, 10, 0));
        pBotonesLogin.setBackground(Color.WHITE);
        pBotonesLogin.add(btnDemo);
        pBotonesLogin.add(btnEntrar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        pLogin.add(pBotonesLogin, gbc);

        JLabel lblHint = new JLabel("Cuentas demo: Moreno (1234) | Ignacio (1234) | admin (Admin1234)", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblHint.setForeground(Color.GRAY);
        gbc.gridy = 3;
        pLogin.add(lblHint, gbc);

        btnEntrar.addActionListener(e -> {
            if (gestor.iniciarSesion(txtUser.getText().trim(), new String(txtPass.getPassword()))) {
                autenticado = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de acceso", JOptionPane.ERROR_MESSAGE);
            }
        });
        getRootPane().setDefaultButton(btnEntrar);

        JPanel pReg = new JPanel(new GridBagLayout());
        pReg.setBackground(Color.WHITE);
        pReg.setBorder(new EmptyBorder(14, 20, 14, 20));
        GridBagConstraints gbcR = new GridBagConstraints();
        gbcR.insets = new Insets(5, 4, 5, 4);
        gbcR.fill = GridBagConstraints.HORIZONTAL;

        JTextField rUser = new JTextField();
        JTextField rEmail = new JTextField();
        JTextField rCiudad = new JTextField();
        JPasswordField rPass = new JPasswordField();

        agregarCampo(pReg, gbcR, 0, "Usuario *:", rUser);
        agregarCampo(pReg, gbcR, 1, "Email *:", rEmail);
        agregarCampo(pReg, gbcR, 2, "Ciudad:", rCiudad);
        agregarCampo(pReg, gbcR, 3, "Contraseña *:", rPass);

        JButton btnRegistrar = JFramePrincipal.crearBotonConResaltado("Crear cuenta (+100 € bienvenida)");
        btnRegistrar.setBackground(JFramePrincipal.COLOR_PRIMARIO);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbcR.gridx = 0; gbcR.gridy = 4; gbcR.gridwidth = 2;
        pReg.add(btnRegistrar, gbcR);

        btnRegistrar.addActionListener(e -> {
            String nombre = rUser.getText().trim();
            String email = rEmail.getText().trim();
            String ciudad = rCiudad.getText().trim();
            String pass = new String(rPass.getPassword());

            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Rellena usuario, email y contraseña.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Introduce un correo electrónico válido.", "Email inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ciudad.isEmpty()) ciudad = "Sin especificar";

            if (gestor.registrarUsuario(nombre, email, pass, ciudad)) {
                autenticado = true;
                JOptionPane.showMessageDialog(this, "¡Bienvenido a UrbanDeal, " + nombre + "! Tienes 100,00 € de saldo inicial.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Ese nombre de usuario o email ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        tabs.addTab("Iniciar sesión", pLogin);
        tabs.addTab("Registrarse", pReg);

        root.add(banner, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void agregarCampo(JPanel p, GridBagConstraints gbc, int y, String label, JComponent c) {
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0.35;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        p.add(c, gbc);
    }

    public boolean isAutenticado() {
        return autenticado;
    }
}