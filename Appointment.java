 import java.io.Serializable;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String doctorId;
    private String patientId;
    private String date;

    public Appointment(String id, String doctorId, String patientId, String date) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.date = date;
    }

    public String getId() { 
        return id; 
    }
    
    public String getDoctorId() { 
        return doctorId; 
    }

    public String getPatientId() { 
        return patientId; 
    }

    public String getDate() { 
        return date; 
    }

    public void setDoctorId(String doctorId) { 
        this.doctorId = doctorId; 
    }

    public void setPatientId(String patientId) { 
        this.patientId = patientId; 
    }

    public void setDate(String date) { 
        this.date = date; 
    }

    @Override
    public String toString() {
        return "Appt#" + id + " | Doctor:" + doctorId + " | Patient:" + patientId + " | " + date;
    }
}
