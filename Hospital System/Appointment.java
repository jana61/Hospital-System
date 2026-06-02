// importing necessary libraries
// importing list class from java.util package to handle lists of appointments

import java.util.ArrayList;

// Represents an appointment between a patient and a doctor
public class Appointment {

    // Appointment details
    protected String appointmentId;
    protected String patientID;
    protected String doctorID;
    protected String appointmentDate;
    protected String appointmentTime;
    protected String status;

    // Appointment status constants --> consistency
    public static final String STATUS_CANCELLED = "Cancelled";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CONFIRMED = "Confirmed";
    
    public Appointment(String appointmentId, String patientID, String doctorID, String appointmentDate, String appointmentTime, String status) {
        this.appointmentId = appointmentId;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    // allows the creation of an appointment object without setting attributes immediately
    public Appointment() {}

    // getter and setter methods for each attribute to allow controlled access
    // and modification of the appointment details (encapsulation)
    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }

    public String getPatientID() {
        return patientID;
    }

    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    public String getDoctorID() {
        return doctorID;
    }

    // sets the appointment date after validation
    public void setAppointmentDate(String appointmentDate) {
        if (appointmentDate == null || appointmentDate.trim().isEmpty()) {
            System.out.println("Error: The Appointment Date cannot be empty.");
            return;
        }
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    // sets the appointment time after validation
    public void setAppointmentTime(String appointmentTime) {
        if (appointmentTime == null || appointmentTime.trim().isEmpty()) {
            System.out.println("Error: The Appointment Time cannot be empty.");
            return;
        }
        this.appointmentTime = appointmentTime;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    // Updates appointment status
    // prevents cancelled appointments from becoming completed
    public void setStatus(String newStatus) {
        if(newStatus == null || newStatus.trim().isEmpty()){
            System.out.println("Invalid status.");
            return;
        }
        if (this.status != null
        && this.status.equalsIgnoreCase(STATUS_CANCELLED)
        && newStatus.equalsIgnoreCase(STATUS_COMPLETED)) {
            System.out.println("Error: Cannot mark a cancelled appointment as completed.");
            return;
        }
        this.status = newStatus;
    }

    public String getStatus() {
        return this.status;
    }

    // Checks if a patient is assigned to a doctor at all before creating an appointment
    // Checks if the assigned doctor ID is not null or empty
    public static boolean isPatientAssigned(String assignedDoctorID) {
        if (assignedDoctorID == null || assignedDoctorID.trim().isEmpty()) {
            System.out.println("Error: Patient is not assigned to a doctor.");
            return false;
        }
        return true;
    }

    // Validates appointment date and time
    public static boolean isValidAppointment(String date, String time) {
        if (date == null || date.trim().isEmpty()) {
            System.out.println("Error: The Appointment Date cannot be empty.");
            return false;
        }

        if (time == null || time.trim().isEmpty()) {
            System.out.println("Error: The Appointment Time cannot be empty.");
            return false;
        }
        return true;
    }

    // Checks if doctor already has an appointment at the same date and time.
    public static boolean isDoubleBooked(ArrayList<Appointment> existingAppointments, String doctorID, String date, String time) {
        for (Appointment appointment : existingAppointments) {

            if (appointment.getDoctorID().equals(doctorID) && appointment.getAppointmentDate().equals(date) && appointment.getAppointmentTime().equals(time) && !appointment.getStatus().equalsIgnoreCase(STATUS_CANCELLED)) {
                return true;  // if a matching appointment is found --> doctor is double booked
            }
        }
        return false;
    }

    // Converts appointment object into CSV format
    // for saving into files
    @Override
    public String toString() {
        return this.getAppointmentId() +
        "," + this.getPatientID() +
        "," + this.getDoctorID() +
        "," + this.getAppointmentDate() +
        "," + this.getAppointmentTime() +
        "," + this.getStatus();
    }
}