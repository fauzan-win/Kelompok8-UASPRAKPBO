import javax.swing.*;
import java.awt.*;

/*
 * Akun demo:
 *   Admin   -> username: admin    | password: admin123
 *   Penyewa -> username: penyewa  | password: penyewa123
 */
public class Main extends JFrame {

    private final SistemRental sistem = new SistemRental();

    public Main() {
        super("GameRent - Sistem Rental Perangkat Gaming");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        tampilkanLogin();
    }

    // Mengganti isi jendela dengan panel lain.
    private void ganti(JPanel panel) {
        setContentPane(panel);
        validate();
        repaint();
    }

    private void tampilkanLogin() {
        ganti(buatPanelLogin());
    }

    // Setelah login berhasil: tampilkan panel sesuai role. 
    private void masuk(User user) {
        if (user.getRole() == Role.ADMIN) {
            ganti(new AdminPanel(sistem, user, this::tampilkanLogin));
        } else {
            ganti(new PenyewaPanel(sistem, user, this::tampilkanLogin));
        }
    }

    private JPanel buatPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.NAVY);

        JTextField tfUsername = new JTextField(18);
        JPasswordField pfPassword = new JPasswordField(18);
        JButton btnLogin = Tema.tombol("Login", Tema.HIJAU);

        JLabel judul = new JLabel("GameRent", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 32f));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Rental Perangkat Terpercaya", SwingConstants.CENTER);
        sub.setForeground(new Color(0xA9CBEA));
        JLabel lblUser = new JLabel("Username");
        lblUser.setForeground(Color.WHITE);
        JLabel lblPass = new JLabel("Password");
        lblPass.setForeground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridwidth = 2;
        c.gridy = 0; panel.add(judul, c);
        c.gridy = 1; panel.add(sub, c);
        c.gridy = 2; panel.add(Box.createVerticalStrut(15), c);
        c.gridwidth = 1;
        c.gridy = 3; c.gridx = 0; panel.add(lblUser, c);
        c.gridx = 1; panel.add(tfUsername, c);
        c.gridy = 4; c.gridx = 0; panel.add(lblPass, c);
        c.gridx = 1; panel.add(pfPassword, c);
        c.gridy = 5; c.gridx = 0; c.gridwidth = 2; panel.add(btnLogin, c);

        Runnable prosesLogin = () -> {
            try {
                // EXCEPTION: login() melempar RentalException kalau username/password salah
                User user = sistem.login(tfUsername.getText().trim(), new String(pfPassword.getPassword()));
                masuk(user);
            } catch (RentalException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Login Gagal", JOptionPane.WARNING_MESSAGE);
                pfPassword.setText("");
            }
        };
        btnLogin.addActionListener(e -> prosesLogin.run());
        pfPassword.addActionListener(e -> prosesLogin.run());   // tekan Enter
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
