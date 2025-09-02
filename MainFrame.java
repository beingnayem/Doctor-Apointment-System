import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private DoctorPanel doctorPanel;
    private PatientPanel patientPanel;
    private AppointmentPanel appointmentPanel;
    private ReportPanel reportPanel;
    
    public MainFrame() {
        setTitle("Fake Appointment System");
        setSize(1200, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        JButton refreshBtn = AppointmentManagementService.defaultButton("Refresh All");

        JButton aboutBtn = AppointmentManagementService.defaultButton("About");

        toolbar.add(refreshBtn);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(aboutBtn);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(AppointmentManagementService.LABEL_FONT);

        doctorPanel = new DoctorPanel();
        patientPanel = new PatientPanel();
        appointmentPanel = new AppointmentPanel();
        reportPanel = new ReportPanel();

        tabs.addTab("Doctors", doctorPanel);
        tabs.addTab("Patients", patientPanel);
        tabs.addTab("Appointments", appointmentPanel);
        tabs.addTab("Reports", reportPanel);

        refreshBtn.addActionListener(new RefreshAllTabsHandler());
        aboutBtn.addActionListener(new AboutBtnHandler());

        getContentPane().add(toolbar, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
    }

    private class RefreshAllTabsHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refreshAllTabs(doctorPanel, patientPanel, appointmentPanel);
        }
    }

    private class AboutBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JLabel msg = new JLabel("<html>Fake Appointment System<br>Version 1.0<br>Developed by Efty</html>");
            msg.setFont(AppointmentManagementService.LABEL_FONT);
            JOptionPane.showMessageDialog(MainFrame.this, msg, "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void refreshAllTabs(DoctorPanel d, PatientPanel p, AppointmentPanel a) {
        d.refresh();
        p.refresh();
        a.refresh();
    }
}
