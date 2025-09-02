import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportPanel extends JPanel {
    private JComboBox<String> reportTypeBox;
    private JTextField inputField;
    private JTable table;
    private DefaultTableModel tableModel;

    public ReportPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JPanel topPanel = new JPanel(new BorderLayout(0,6));

        JPanel headerPanel = AppointmentManagementService.makeHeader(
                "Fake Report Management",
                "Generate various reports"
        );
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel reportLbl = AppointmentManagementService.labelMaker("Select Report:");

        reportTypeBox = new JComboBox<>(new String[]{
                "Appointments by Doctor",
                "Appointments by Patient",
                "Count Patients per Doctor",
                "Daily Schedule",
                "Weekly Schedule"
        });
        reportTypeBox.setFont(AppointmentManagementService.FIELD_FONT);

        JLabel inputLbl = AppointmentManagementService.labelMaker("Input:");

        inputField = AppointmentManagementService.textFieldMaker(15);

        JButton generateButton = AppointmentManagementService.primaryButton("Generate");

        searchPanel.add(reportLbl);
        searchPanel.add(reportTypeBox);
        searchPanel.add(inputLbl);
        searchPanel.add(inputField);
        searchPanel.add(generateButton);

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Appointment ID", "Date & Time", "Doctor", "Patient"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = AppointmentManagementService.tableMaker(tableModel);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(245, 247, 250) : Color.WHITE);
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        generateButton.addActionListener(new GenerateBtnHandler());
    }

    private class GenerateBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String selected = (String) reportTypeBox.getSelectedItem();
            String input = inputField.getText().trim();
            tableModel.setRowCount(0);

            try {
                switch (selected) {
                    case "Appointments by Doctor":
                        addAppointmentsToTable(AppointmentManagementService.getAppointmentsByDoctor(input));
                        break;

                    case "Appointments by Patient":
                        addAppointmentsToTable(AppointmentManagementService.getAppointmentsByPatient(input));
                        break;

                    case "Count Patients per Doctor":
                        int count = AppointmentManagementService.countPatientsForDoctor(input);
                        JOptionPane.showMessageDialog(
                                ReportPanel.this,
                                "Doctor " + input + " has treated " + count + " unique patients.",
                                "Report Result",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        break;

                    case "Daily Schedule":
                        LocalDate day = parseDate(input);
                        addAppointmentsToTable(AppointmentManagementService.getDailySchedule(day));
                        break;

                    case "Weekly Schedule":
                        LocalDate weekDay = parseDate(input);
                        addAppointmentsToTable(AppointmentManagementService.getWeeklySchedule(weekDay));
                        break;
                }
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        ReportPanel.this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void addAppointmentsToTable(List<Appointment> appointments) {
        for (Appointment a : appointments) {
            Doctor d = AppointmentManagementService.findDoctorById(a.getDoctorId());
            Patient p = AppointmentManagementService.findPatientById(a.getPatientId());

            String dText = (d == null) ? ("Doctor(ID:"+a.getDoctorId()+")") : (d.getName()+" (ID:"+d.getId()+")");
            String pText = (p == null) ? ("Patient(ID:"+a.getPatientId()+")") : (p.getName()+" (ID:"+p.getId()+")");

            tableModel.addRow(new Object[]{ a.getId(), a.getDate(), dText, pText });
        }
    }

    private LocalDate parseDate(String input) {
        if (input.contains(":")) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime dateTime = LocalDateTime.parse(input, formatter);
            return dateTime.toLocalDate();
        } 
        else if (!input.isEmpty()) {
            return LocalDate.parse(input);
        } 
        else { 
            return LocalDate.now();
        }
    }
}
