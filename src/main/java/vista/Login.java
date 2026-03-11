package vista;

import javax.swing.*;
import java.awt.*;
import controlador.LoginControlador;
import modelo.Empleado;

// Ventana de inicio de sesión para la aplicación El Ktire
public class Login extends JFrame {
    // Campo de texto para el usuario
    private JTextField usuarioField;
    // Campo de contraseña
    private JPasswordField contraseniaField;
    // Botón para iniciar sesión
    private JButton loginButton;

    // Constructor de la ventana Login
    public Login() {
        setTitle("El Ktire - Login"); // Título de la ventana
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Cierra la app al cerrar ventana
        setSize(430, 320); // Tamaño de la ventana
        setLocationRelativeTo(null); // Centra la ventana
        setResizable(false); // No permite redimensionar
        // Panel principal con colores de pizzería y fondo degradado
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Fondo degradado rojo/naranja típico de pizzerías
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(139, 0, 0); // Rojo oscuro
                Color color2 = new Color(255, 99, 71); // Tomate
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null); // Layout absoluto
        setContentPane(mainPanel);

        // Logo de la pizzería
        JLabel iconLabel = new JLabel();
        iconLabel.setBounds(15, 10, 100, 100);
        ImageIcon icon = new ImageIcon(getClass().getResource("/Imagenes/elktire.png"));
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        iconLabel.setIcon(new ImageIcon(img));
        mainPanel.add(iconLabel);

        // Título de la ventana
        JLabel titulo = new JLabel("Bienvenido a El K´tire");
        titulo.setBounds(120, 30, 260, 30);
        titulo.setFont(new Font("Serif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        mainPanel.add(titulo);

        // Subtítulo
        JLabel subtitulo = new JLabel("Inicia sesión para continuar");
        subtitulo.setBounds(120, 60, 260, 20);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setForeground(Color.WHITE);
        mainPanel.add(subtitulo);

        // Etiqueta y campo de usuario
        JLabel usuarioLabel = new JLabel("Usuario:");
        usuarioLabel.setBounds(60, 120, 80, 25);
        usuarioLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        usuarioLabel.setForeground(Color.WHITE);
        mainPanel.add(usuarioLabel);

        usuarioField = new JTextField();
        usuarioField.setBounds(150, 120, 200, 28);
        usuarioField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        usuarioField.setBackground(new Color(255, 250, 240));
        usuarioField.setBorder(BorderFactory.createLineBorder(new Color(178, 34, 34)));
        mainPanel.add(usuarioField);

        // Etiqueta y campo de contraseña
        JLabel contraseniaLabel = new JLabel("Contraseña:");
        contraseniaLabel.setBounds(60, 160, 90, 25);
        contraseniaLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        contraseniaLabel.setForeground(Color.WHITE);
        mainPanel.add(contraseniaLabel);

        contraseniaField = new JPasswordField();
        contraseniaField.setBounds(150, 160, 200, 28);
        contraseniaField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        contraseniaField.setBackground(new Color(255, 250, 240));
        contraseniaField.setBorder(BorderFactory.createLineBorder(new Color(178, 34, 34)));
        mainPanel.add(contraseniaField);

        // Botón de inicio de sesión
        loginButton = new JButton("Iniciar sesión");
        loginButton.setBounds(140, 210, 150, 35);
        loginButton.setBackground(new Color(178, 34, 34));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createLineBorder(new Color(139, 0, 0), 2));
        mainPanel.add(loginButton);

        // Acción al presionar el botón de inicio de sesión
        loginButton.addActionListener(e -> login());
    }

    // Método para iniciar sesión
    private void login() {
        String usuario = usuarioField.getText();
        String contrasenia = new String(contraseniaField.getPassword());
        LoginControlador controlador = new LoginControlador();
        Empleado empleado = controlador.validarEmpleado(usuario, contrasenia);
        if (empleado != null) {
            JOptionPane.showMessageDialog(this, "Bienvenido " + empleado.getNombre1());
            this.dispose();
            new MenuPrincipal(empleado.getNombre1(), usuario).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
        }
    }

    // Método main para ejecutar la aplicación
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}
