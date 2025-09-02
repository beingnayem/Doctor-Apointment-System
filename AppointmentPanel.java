import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class AppointmentPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField;
    private JComboBox<Doctor> doctorBox;
    private JComboBox<Patient> patientBox;
    private JSpinner dateTimeSpinner;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public AppointmentPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        JPanel headerPanel = AppointmentManagementService.makeHeader("Fake Appointment Management", "Book, search, update, delete appointments");
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel searchLbl = AppointmentManagementService.labelMaker("Search by Appointment ID:");

        searchField = AppointmentManagementService.textFieldMaker(12);

        JButton searchBtn = AppointmentManagementService.primaryButton("Search by ID");

        searchPanel.add(searchLbl);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Doctor", "Patient", "Date"}, 0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = AppointmentManagementService.tableMaker(model);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,225,235)),
                BorderFactory.createEmptyBorder(12,12,12,12)
        ));
        
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx=0; 
        c.gridy=0; 
        c.anchor=GridBagConstraints.LINE_END;

        JLabel docLbl = AppointmentManagementService.labelMaker("Doctor:");
        form.add(docLbl, c);

        c.gridx+=10;
        JLabel patLbl = AppointmentManagementService.labelMaker("Patient:");
        form.add(patLbl, c);

        c.gridx+=10;
        JLabel dtLbl = AppointmentManagementService.labelMaker("Date & Time:");
        form.add(dtLbl, c);

        doctorBox = new JComboBox<>();
        doctorBox.setFont(AppointmentManagementService.FIELD_FONT);
        patientBox = new JComboBox<>();
        patientBox.setFont(AppointmentManagementService.FIELD_FONT);

        dateTimeSpinner = new JSpinner(new SpinnerDateModel());
        dateTimeSpinner.setFont(AppointmentManagementService.FIELD_FONT);
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(dateTimeSpinner, "yyyy-MM-dd HH:mm");
        dateTimeSpinner.setEditor(timeEditor);
        dateTimeSpinner.setValue(new Date());

        c.gridx=1; 
        c.gridy=0; 
        c.anchor=GridBagConstraints.LINE_START;
        form.add(doctorBox, c);
        c.gridx+=10; 
        form.add(patientBox, c);
        c.gridx+=10; 
        form.add(dateTimeSpinner, c);

        JButton bookBtn = AppointmentManagementService.primaryButton("Book");
        JButton updateBtn = AppointmentManagementService.defaultButton("Update");
        JButton deleteBtn = AppointmentManagementService.dangerButton("Delete");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(bookBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btnPanel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        AppointmentManagementService.addRefreshListener(this::refresh);

        bookBtn.addActionListener(new BookBtnHandler());
        updateBtn.addActionListener(new UpdateBtnHandler());
        deleteBtn.addActionListener(new DeleteBtnHandler());
        searchBtn.addActionListener(new SearchBtnHandler());
        searchField.getDocument().addDocumentListener(new LiveSearchHandler());
        table.getSelectionModel().addListSelectionListener(new TableSelectionHandler());

        refresh();
    }

    private class BookBtnHandler implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                Doctor d = (Doctor) doctorBox.getSelectedItem();
                Patient p = (Patient) patientBox.getSelectedItem();
                String date = dateFormat.format((Date) dateTimeSpinner.getValue());
                String id = AppointmentManagementService.generateAppointmentID(date);
                if (d == null || p == null || date.isEmpty())
                    throw new IllegalArgumentException("Doctor, patient, and date are required.");
                if (AppointmentManagementService.findAppointmentById(id) != null) {
                    JOptionPane.showMessageDialog(AppointmentPanel.this, "Appointment ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                AppointmentManagementService.addAppointment(new Appointment(id, d.getId(), p.getId(), date));
                clearForm();
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, "Create failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(AppointmentPanel.this, "Select a row."); return; }
            try {
                String id = model.getValueAt(row, 0).toString();
                Appointment a = AppointmentManagementService.findAppointmentById(id);
                if (a != null) {
                    Doctor d = (Doctor) doctorBox.getSelectedItem();
                    Patient p = (Patient) patientBox.getSelectedItem();
                    String date = dateFormat.format((Date) dateTimeSpinner.getValue());
                    if (d != null) a.setDoctorId(d.getId());
                    if (p != null) a.setPatientId(p.getId());
                    a.setDate(date);
                    AppointmentManagementService.updateAppointment(a);
                }
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, "Update failed: " + ex.getMessage());
            }
        }
    }

    private class DeleteBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(AppointmentPanel.this, "Select a row."); return; }
            int confirm = JOptionPane.showConfirmDialog(AppointmentPanel.this, "Delete selected appointment?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            String id = model.getValueAt(row, 0).toString();
            AppointmentManagementService.deleteAppointment(id);
        }
    }

    private class SearchBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String id = searchField.getText().trim();
            Appointment a = AppointmentManagementService.findAppointmentById(id);
            if (a == null) {
                JOptionPane.showMessageDialog(AppointmentPanel.this, "No appointment found with ID " + id, "Not found", JOptionPane.INFORMATION_MESSAGE);
            } 
            else {
                Doctor d = AppointmentManagementService.findDoctorById(a.getDoctorId());
                Patient p = AppointmentManagementService.findPatientById(a.getPatientId());
                String message = "Appointment ID: " + a.getId() +
                        "\nDoctor: " + (d != null ? d.getName() : "Unknown") +
                        "\nPatient: " + (p != null ? p.getName() : "Unknown") +
                        "\nDate: " + a.getDate();
                JOptionPane.showMessageDialog(AppointmentPanel.this, message, "Appointment Found", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private class LiveSearchHandler implements DocumentListener {
        
        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        
        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        
        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }

        private void filter() {
            performSearch(searchField.getText().trim().toLowerCase());
        }
    }

    private class TableSelectionHandler implements ListSelectionListener {
        
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int r = table.getSelectedRow();
            if (r >= 0) {
                Appointment a = AppointmentManagementService.getAppointments().get(r);
                try {
                    Date parsed = dateFormat.parse(a.getDate());
                    dateTimeSpinner.setValue(parsed);
                } 
                catch (Exception ex) {
                    dateTimeSpinner.setValue(new Date());
                }
                setComboSelectionById(doctorBox, a.getDoctorId());
                setComboSelectionById(patientBox, a.getPatientId());
            }
        }
    }

    private void performSearch(String text) {
        if (text.isEmpty()) { refresh(); return; }
        model.setRowCount(0);
        Boolean find = false;
        for (Appointment a : AppointmentManagementService.getAppointments()) {
            if (a.getId().toLowerCase().contains(text)) {
                Doctor d = AppointmentManagementService.findDoctorById(a.getDoctorId());
                Patient p = AppointmentManagementService.findPatientById(a.getPatientId());
                model.addRow(new Object[]{a.getId(), d != null ? d.getName() : "Unknown", p != null ? p.getName() : "Unknown", a.getDate()});
                find = true;
            }
        }
        if (!find) {
            model.addRow(new Object[]{"No Match", "for", text});
        }
    }

    private void setComboSelectionById(JComboBox<?> box, String id) {
        for (int i=0;i<box.getItemCount();i++) {
            Object o = box.getItemAt(i);
            if (o instanceof Doctor d && d.getId().equals(id)) { box.setSelectedIndex(i); return; }
            if (o instanceof Patient p && p.getId().equals(id)) { box.setSelectedIndex(i); return; }
        }
    }

    private void clearForm() {
        dateTimeSpinner.setValue(new Date());
    }

    public void refresh() {
        doctorBox.removeAllItems();
        for (Doctor d : AppointmentManagementService.getDoctors()) doctorBox.addItem(d);
        patientBox.removeAllItems();
        for (Patient p : AppointmentManagementService.getPatients()) patientBox.addItem(p);

        model.setRowCount(0);
        List<Doctor> docs = AppointmentManagementService.getDoctors();
        List<Patient> pats = AppointmentManagementService.getPatients();

        for (Appointment a : AppointmentManagementService.getAppointments()) {
            Doctor d = docs.stream().filter(x -> x.getId().equals(a.getDoctorId())).findFirst().orElse(null);
            Patient p = pats.stream().filter(x -> x.getId().equals(a.getPatientId())).findFirst().orElse(null);
            String dText = (d==null) ? ("Doctor(ID:"+a.getDoctorId()+")") : (d.getName()+" (ID:"+d.getId()+")");
            String pText = (p==null) ? ("Patient(ID:"+a.getPatientId()+")") : (p.getName()+" (ID:"+p.getId()+")");
            model.addRow(new Object[]{ a.getId(), dText, pText, a.getDate() });
        }
    }
}
