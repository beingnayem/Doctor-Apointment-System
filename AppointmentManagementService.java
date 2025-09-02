import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.Font;
import java.awt.Color;
import java.awt.BorderLayout;

public class AppointmentManagementService {
    private static final String DOCTOR_FILE = "doctor.dat";
    private static final String PATIENT_FILE = "patient.dat";
    private static final String APPOINTMENT_FILE = "appointment.dat";

    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBHEADER_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FIELD_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TABLE_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private static final List<Runnable> refreshListeners = new ArrayList<>();
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void addRefreshListener(Runnable listener) {
        refreshListeners.add(listener);
    }

    private static void notifyRefresh() {
        for (Runnable r : refreshListeners) r.run();
    }

    private static <T> void saveList(List<T> list, String file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(list);
        } 
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String file) {
        File f = new File(file);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } 
        catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static List<Doctor> getDoctors() { 
        return loadList(DOCTOR_FILE); 
    }

    public static void saveDoctors(List<Doctor> list) { 
        saveList(list, DOCTOR_FILE); 
        notifyRefresh(); 
    }

    public static void addDoctor(Doctor d) {
        List<Doctor> list = getDoctors();
        list.add(d);
        saveDoctors(list);
    }

    public static void updateDoctor(Doctor d) {
        List<Doctor> list = getDoctors();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(d.getId())) {
                list.set(i, d);
                break;
            }
        }
        saveDoctors(list);
    }

    public static void deleteDoctor(String id) {
        List<Doctor> list = getDoctors();
        list.removeIf(doc -> doc.getId().equals(id));
        saveDoctors(list);
    }

    public static Doctor findDoctorById(String id) {
        for (Doctor d : getDoctors()) if (d.getId().equals(id)) return d;
        return null;
    }

    public static String generateDoctorID(String spec){
        return "D-"+ spec.substring(0,2).toUpperCase() + new Random().nextInt(100,999);
    }

    public static List<Patient> getPatients() { 
        return loadList(PATIENT_FILE); 
    }

    public static void savePatients(List<Patient> list) { 
        saveList(list, PATIENT_FILE); 
        notifyRefresh(); 
    }

    public static void addPatient(Patient p) {
        List<Patient> list = getPatients();
        list.add(p);
        savePatients(list);
    }

    public static void updatePatient(Patient p) {
        List<Patient> list = getPatients();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(p.getId())) {
                list.set(i, p);
                break;
            }
        }
        savePatients(list);
    }

    public static void deletePatient(String id) {
        List<Patient> list = getPatients();
        list.removeIf(p -> p.getId().equals(id));
        savePatients(list);
    }

    public static Patient findPatientById(String id) {
        for (Patient p : getPatients()) if (p.getId().equals(id)) return p;
        return null;
    }

    public static String genaratePatientID(String age){
        return "P-"+ new Random().nextInt(1000,9999);
    }

    public static List<Appointment> getAppointments() { 
        return loadList(APPOINTMENT_FILE); 
    }

    public static void saveAppointments(List<Appointment> list) { 
        saveList(list, APPOINTMENT_FILE); 
        notifyRefresh(); 
    }

    public static void addAppointment(Appointment a) {
        List<Appointment> list = getAppointments();
        list.add(a);
        saveAppointments(list);
    }

    public static void updateAppointment(Appointment a) {
        List<Appointment> list = getAppointments();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(a.getId())) {
                list.set(i, a);
                break;
            }
        }
        saveAppointments(list);
    }

    public static void deleteAppointment(String id) {
        List<Appointment> list = getAppointments();
        list.removeIf(a -> a.getId().equals(id));
        saveAppointments(list);
    }

    public static Appointment findAppointmentById(String id) {
        for (Appointment a : getAppointments()) if (a.getId().equals(id)) return a;
        return null;
    }

    public static List<Appointment> getAppointmentsByDoctor(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appt : getAppointments()) {
            if (appt.getDoctorId().equals(doctorId)) {
                result.add(appt);
            }
        }
        return result;
    }

    public static List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appt : getAppointments()) {
            if (appt.getPatientId().equals(patientId)) {
                result.add(appt);
            }
        }
        return result;
    }

    public static int countPatientsForDoctor(String doctorId) {
        Set<String> patientSet = new HashSet<>();
        for (Appointment appt : getAppointments()) {
            if (appt.getDoctorId().equals(doctorId)) {
                patientSet.add(appt.getPatientId());
            }
        }
        return patientSet.size();
    }

    public static List<Appointment> getDailySchedule(LocalDate day) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appt : getAppointments()) {
            LocalDateTime apptDateTime = LocalDateTime.parse(appt.getDate(), DATE_TIME_FORMAT);
            if (apptDateTime.toLocalDate().equals(day)) {
                result.add(appt);
            }
        }
        return result;
    }

    public static List<Appointment> getWeeklySchedule(LocalDate dayInWeek) {
        List<Appointment> result = new ArrayList<>();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        int targetWeek = dayInWeek.get(weekFields.weekOfWeekBasedYear());
        int targetYear = dayInWeek.getYear();

        for (Appointment appt : getAppointments()) {
            LocalDateTime apptDateTime = LocalDateTime.parse(appt.getDate(), DATE_TIME_FORMAT);
            LocalDate apptDate = apptDateTime.toLocalDate();
            int apptWeek = apptDate.get(weekFields.weekOfWeekBasedYear());
            int apptYear = apptDate.getYear();

            if (apptWeek == targetWeek && apptYear == targetYear) {
                result.add(appt);
            }
        }
        return result;
    }

    public static String generateAppointmentID(String date){
        String dt = date.replaceAll("-","").replace(" ", "").replaceAll(":","");
        return "A-"+ dt + new Random().nextInt(10,100);
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BUTTON_FONT);
        b.setBackground(new Color(56, 128, 255));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton defaultButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BUTTON_FONT);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BUTTON_FONT);
        b.setBackground(new Color(235, 87, 87));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    public static JLabel labelMaker(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        return label;
    }

    public static JTextField textFieldMaker(int sz) {
        JTextField field = new JTextField(sz);
        field.setFont(FIELD_FONT);
        return field;
    }

    public static JTable tableMaker(DefaultTableModel tableModel){
        JTable table = new JTable(tableModel);

        table.setFont(AppointmentManagementService.TABLE_FONT);
        table.setRowHeight(22);
        table.getTableHeader().setFont(AppointmentManagementService.LABEL_FONT);
        table.setFillsViewportHeight(true);
        return table;
    }

    public static JPanel makeHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));
        JLabel t = new JLabel(title);
        t.setFont(AppointmentManagementService.HEADER_FONT);
        JLabel s = new JLabel(subtitle);
        s.setFont(AppointmentManagementService.SUBHEADER_FONT);
        s.setForeground(new Color(120,120,130));
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "1");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("control", new java.awt.Color(245, 247, 250));
            UIManager.put("Table.showGrid", false);
        } 
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
