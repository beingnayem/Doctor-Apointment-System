import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class PatientPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField nameField, ageField;
    private JTextField searchField;

    public PatientPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        JPanel headerPanel = AppointmentManagementService.makeHeader("Fake Patient Management", "Add, search, update, delete patients");
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel searchLabel = AppointmentManagementService.labelMaker("Search by ID or Name:");
        searchField = AppointmentManagementService.textFieldMaker(12);

        JButton searchBtn = AppointmentManagementService.primaryButton("Search");
        JButton resetBtn = AppointmentManagementService.dangerButton("Reset");


        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Age"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = AppointmentManagementService.tableMaker(model);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);

        JLabel nameLbl = AppointmentManagementService.labelMaker("Name:");
        c.gridx = 0; 
        c.gridy = 0; 
        c.anchor = GridBagConstraints.LINE_END;
        form.add(nameLbl, c);

        nameField = AppointmentManagementService.textFieldMaker(16);
        c.gridx = 1; 
        c.anchor = GridBagConstraints.LINE_START;
        form.add(nameField, c);

        JLabel ageLbl = AppointmentManagementService.labelMaker("Age:");
        c.gridx = 2; 
        c.anchor = GridBagConstraints.LINE_END;
        form.add(ageLbl, c);

        ageField = AppointmentManagementService.textFieldMaker(8);
        c.gridx = 3; 
        c.anchor = GridBagConstraints.LINE_START;
        form.add(ageField, c);

        JButton addBtn = AppointmentManagementService.primaryButton("Add");
        JButton updBtn = AppointmentManagementService.defaultButton("Update");
        JButton delBtn = AppointmentManagementService.dangerButton("Delete");

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(addBtn); btns.add(updBtn); btns.add(delBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        AppointmentManagementService.addRefreshListener(this::refresh);

        addBtn.addActionListener(new AddBtnHandler());
        updBtn.addActionListener(new UpdateBtnHandler());
        delBtn.addActionListener(new DeleteBtnHandler());
        searchField.getDocument().addDocumentListener(new LiveSearchHandler());
        searchBtn.addActionListener(new SearchBtnHandler());
        resetBtn.addActionListener(new ResetBtnHandler());
        table.getSelectionModel().addListSelectionListener(new TableSelectionHandler());

        refresh();
    }

    private class AddBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String id = AppointmentManagementService.genaratePatientID(ageField.getText().trim());
                if (name.isEmpty() || age < 0) throw new IllegalArgumentException("Name and valid age required.");
                if (AppointmentManagementService.findPatientById(id) != null) {
                    JOptionPane.showMessageDialog(PatientPanel.this, "Patient ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                AppointmentManagementService.addPatient(new Patient(id, name, age));
                clearForm();
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(PatientPanel.this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(PatientPanel.this, "Select a row."); return; }
            try {
                String id = model.getValueAt(row, 0).toString();
                Patient p = AppointmentManagementService.findPatientById(id);
                if (p != null) {
                    p.setName(nameField.getText().trim());
                    p.setAge(Integer.parseInt(ageField.getText().trim()));
                    AppointmentManagementService.updatePatient(p);
                }
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(PatientPanel.this, "Update failed: " + ex.getMessage());
            }
        }
    }

    private class DeleteBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(PatientPanel.this, "Select a row."); return; }
            int confirm = JOptionPane.showConfirmDialog(PatientPanel.this, "Delete selected patient?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            String id = model.getValueAt(row, 0).toString();
            AppointmentManagementService.deletePatient(id);
        }
    }

    private class SearchBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            performSearch(searchField.getText().trim().toLowerCase());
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

    private class ResetBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            searchField.setText("");
            refresh();
        }
    }

    private class TableSelectionHandler implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int r = table.getSelectedRow();
            if (r >= 0) {
                nameField.setText(model.getValueAt(r, 1).toString());
                ageField.setText(model.getValueAt(r, 2).toString());
            }
        }
    }

    private void performSearch(String text) {
        if (text.isEmpty()) { refresh(); return; }
        model.setRowCount(0);
        Boolean find = false;
        for (Patient p : AppointmentManagementService.getPatients()) {
            if (String.valueOf(p.getId()).contains(text) || p.getName().toLowerCase().contains(text) || String.valueOf(p.getAge()).contains(text)) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getAge()});
                find = true;
            }
        }
        if (!find) {
            model.addRow(new Object[]{"No Match", "for", text});
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
    }

    public void refresh() {
        model.setRowCount(0);
        for (Patient p : AppointmentManagementService.getPatients()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getAge()});
        }
    }
}
