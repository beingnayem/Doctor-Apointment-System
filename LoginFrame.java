import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField user;
    private JPasswordField pass;

    public LoginFrame() {
        setTitle("Fake Doctor Appointment — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 280);
        setLocationRelativeTo(null);

        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0,0, new Color(99,132,255), getWidth(), getHeight(), new Color(123,213,245));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setPreferredSize(new Dimension(420, 70));
        header.setLayout(new GridBagLayout());

        JLabel title = AppointmentManagementService.labelMaker("Fake Doctor Appointment");
        title.setForeground(Color.WHITE);
        header.add(title);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);

        JLabel userLbl = AppointmentManagementService.labelMaker("Username:");
        JLabel passLbl = AppointmentManagementService.labelMaker("Password:");

        c.gridx = 0; 
        c.gridy = 0; 
        c.anchor = GridBagConstraints.LINE_END;
        form.add(userLbl, c);
        c.gridy++; 
        form.add(passLbl, c);

        user = AppointmentManagementService.textFieldMaker(16);
        user.setFont(AppointmentManagementService.LABEL_FONT);

        pass = new JPasswordField(16);
        pass.setFont(AppointmentManagementService.LABEL_FONT);

        c.gridx = 1; 
        c.gridy = 0; 
        c.anchor = GridBagConstraints.LINE_START;
        form.add(user, c);
        c.gridy++; 
        form.add(pass, c);

        JButton login = AppointmentManagementService.primaryButton("Login");
        login.setFocusPainted(false);
        login.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));

        c.gridx = 1; c.gridy++; c.anchor = GridBagConstraints.CENTER;
        form.add(login, c);

        login.addActionListener(new LoginBtnHandler());

        var root = new BorderLayout();
        setLayout(root);
        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
    }

    private class LoginBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if ("admin".equals(user.getText()) && "admin".equals(new String(pass.getPassword()))) {
                new MainFrame().setVisible(true);
                dispose();
            } 
            else {
                JLabel msg = new JLabel("Invalid credentials (use admin/admin).");
                msg.setFont(AppointmentManagementService.LABEL_FONT);
                JOptionPane.showMessageDialog(LoginFrame.this, msg, "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
