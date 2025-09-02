import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.*;
import java.util.List;

public class DoctorPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField nameField, specField, searchField;
    private JButton searchBtn, resetBtn, addBtn, updBtn, delBtn;

    public DoctorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        JPanel headerPanel = AppointmentManagementService.makeHeader("Fake Doctor Management", "Add, search, update, delete doctors");
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JLabel searchLabel = AppointmentManagementService.labelMaker("Search by ID or Name:");
        
        searchField = AppointmentManagementService.textFieldMaker(12);

        searchBtn = AppointmentManagementService.primaryButton("Search");
        resetBtn = AppointmentManagementService.dangerButton("Reset");


        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Specialization"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        table = AppointmentManagementService.tableMaker(model);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);

        JLabel nameLbl = AppointmentManagementService.labelMaker("Name:");
        c.gridx=0; 
        c.gridy=0; 
        c.anchor=GridBagConstraints.LINE_END;
        form.add(nameLbl, c);

        nameField = AppointmentManagementService.textFieldMaker(16);
        c.gridx=1; 
        c.anchor=GridBagConstraints.LINE_START;
        form.add(nameField, c);

        JLabel specLbl = AppointmentManagementService.labelMaker("Specialization:");
        c.gridx=2; 
        c.anchor=GridBagConstraints.LINE_END;
        form.add(specLbl, c);

        specField = AppointmentManagementService.textFieldMaker(16);
        c.gridx=3; 
        c.anchor=GridBagConstraints.LINE_START;
        form.add(specField, c);

        addBtn = AppointmentManagementService.primaryButton("Add");
        updBtn = AppointmentManagementService.defaultButton("Update");
        delBtn = AppointmentManagementService.dangerButton("Delete");

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(addBtn);
        btns.add(updBtn);
        btns.add(delBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        addBtn.addActionListener(new AddBtnHandler());
        updBtn.addActionListener(new UpdateBtnHandler());
        delBtn.addActionListener(new DeleteBtnHandler());
        searchBtn.addActionListener(new SearchBtnHandler());
        resetBtn.addActionListener(new ResetBtnHandler());
        table.getSelectionModel().addListSelectionListener(new TableSelectionHandler());
        searchField.getDocument().addDocumentListener(new LiveSearchHandler());

        refresh();
    }


    private class AddBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = nameField.getText().trim();
                String spec = specField.getText().trim();
                if (name.isEmpty() || spec.isEmpty()) 
                    throw new IllegalArgumentException("Name and specialization are required.");

                String id = AppointmentManagementService.generateDoctorID(spec);
                List<Doctor> list = AppointmentManagementService.getDoctors();

                if (list.stream().anyMatch(d -> d.getId().equals(id))) {
                    JOptionPane.showMessageDialog(DoctorPanel.this, "Doctor ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                list.add(new Doctor(id, name, spec));
                AppointmentManagementService.saveDoctors(list);
                refresh();
                clearForm();
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(DoctorPanel.this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { 
                JOptionPane.showMessageDialog(DoctorPanel.this, "Select a row."); 
                return; 
            }
            try {
                String id = model.getValueAt(row, 0).toString();
                List<Doctor> list = AppointmentManagementService.getDoctors();
                for (Doctor d : list) {
                    if (d.getId().equals(id)) {
                        d.setName(nameField.getText().trim());
                        d.setSpecialization(specField.getText().trim());
                        break;
                    }
                }
                AppointmentManagementService.saveDoctors(list);
                refresh();
            } 
            catch (Exception ex) {
                JOptionPane.showMessageDialog(DoctorPanel.this, "Update failed: " + ex.getMessage());
            }
        }
    }

    private class DeleteBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.getSelectedRow();
            if (row < 0) { 
                JOptionPane.showMessageDialog(DoctorPanel.this, "Select a row."); 
                return; 
            }
            int confirm = JOptionPane.showConfirmDialog(DoctorPanel.this, "Delete selected doctor?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            String id = model.getValueAt(row, 0).toString();
            List<Doctor> list = AppointmentManagementService.getDoctors();
            list.removeIf(d -> d.getId().equals(id));
            AppointmentManagementService.saveDoctors(list);
            refresh();
        }
    }

    private class SearchBtnHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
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
                nameField.setText(model.getValueAt(r,1).toString());
                specField.setText(model.getValueAt(r,2).toString());
            }
        }
    }

    private class LiveSearchHandler implements DocumentListener {
        @Override public void insertUpdate(DocumentEvent e) { filter(); }
        @Override public void removeUpdate(DocumentEvent e) { filter(); }
        @Override public void changedUpdate(DocumentEvent e) { filter(); }

        private void filter() {
            performSearch(searchField.getText().trim().toLowerCase());
        }
    }

    private void performSearch(String text) {
        if (text.isEmpty()) { refresh(); return; }
        model.setRowCount(0);
        Boolean find = false;
        for (Doctor d : AppointmentManagementService.getDoctors()) {
            if (d.getId().toLowerCase().contains(text) || d.getName().toLowerCase().contains(text)) {
                model.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialization()});
                find = true;
            }
        }
        if (!find) {
            model.addRow(new Object[]{"No Match", "for", text});
        }
    }

    private void clearForm() {
        nameField.setText(""); 
        specField.setText("");
    }

    public void refresh() {
        model.setRowCount(0);
        for (Doctor d : AppointmentManagementService.getDoctors()) {
            model.addRow(new Object[]{ d.getId(), d.getName(), d.getSpecialization() });
        }
    }
}
