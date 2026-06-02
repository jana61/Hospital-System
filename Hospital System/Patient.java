import java.util.ArrayList;
import java.util.Scanner;

public class Patient extends User {

    private String patientID;
    private int age;
    private String gender;
    Doctor assignedDoctor = null;                               // each patient can only have one assigned doctor
    ArrayList<Appointment> appointments = new ArrayList<>();    // list of appointments for this patient

    //parameterized constructor that initializes all fields, including those inherited from User
    public Patient(String name, String username, String password, String patientID, int age, String gender, String phoneNumber) {
        super(name, password, phoneNumber, username);// call User constructor to initialize inherited fields
        setPatientID(patientID);
        setAge(age);
        setGender(gender);
    }
    // Setters and getters for Patient-specific attributes
    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }

    public String getPatientID() {
        return patientID;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getGender() {
        return gender;
    }

    public void setAssignedDoctor(Doctor doctor) {
        this.assignedDoctor = doctor;
    }

    public Doctor getAssignedDoctor() {
        return assignedDoctor;
    }
    // Override the displayOptions method to provide a menu of actions that a patient can perform
    // The method uses a loop to continuously display the menu until the patient chooses to log out, and it includes input validation to ensure that the user enters valid choices
    @Override
    public void displayOptions(Scanner input) {
        int num = 0;
        do {
            System.out.println("\n--- Patient Menu ---");
            System.out.println("1) View personal information");
            System.out.println("2) View assigned doctor");
            System.out.println("3) View appointments");
            System.out.println("4) Book an appointment");
            System.out.println("5) Cancel an appointment");
            System.out.println("6) Log Out");
            System.out.print("Enter choice: ");

            // Validate that the input is an integer before processing
            if(input.hasNextInt()){
                num = input.nextInt();
                input.nextLine();
            } else {
                input.nextLine();
                continue;
            }

            switch (num) {
                case 1:
                    displayPatientInfo();
                    break;
                case 2:
                    displayAssignedDoctor();
                    break;
                case 3:
                    displayPatientAppointments();
                    break;
                case 4:
                    bookAppointment(input);
                    break;
                case 5:
                    cancelAppointment(input);
                    break;
                case 6:
                    setLoggedout(true);
                    System.out.println("Logged Out successfully");
                    break;
                default:
                    System.out.println("Number is invalid");
                    break;
            }
        } while (num != 6);
    }

    // Method to display the patient's personal information
    public void displayPatientInfo() {

        System.out.println("-- Personal Information --");
        System.out.println("Patient ID: " + getPatientID());
        System.out.println("Patient Name: " + getName());
        System.out.println("Patient Age: " + getAge());
        System.out.println("Patient Gender: " + getGender());
        System.out.println("Phone Number: " + getphoneNumber());
    }

    // Method to display the patient's appointments, filtering the system's list of appointments to show only those that belong to the patient
    public void displayPatientAppointments() {
        System.out.println("-- My Appointments --\n");
        if (appointments.isEmpty()) {
            System.out.println("No Appointments are assigned!\n");
        } else {
            for (Appointment appointment : appointments) {
                if (appointment.getPatientID().equals(patientID)) {
                    System.out.println("Appointment ID : " + appointment.getAppointmentId());
                    System.out.println("Doctor ID: " + appointment.getDoctorID());
                    System.out.println("Date: " + appointment.getAppointmentDate());
                    System.out.println("Time: " + appointment.getAppointmentTime());
                    System.out.println("Status: " + appointment.getStatus());
                }
            }
            System.out.println("All Appointments are displayed\n");
        }

    }

    // Method to display the patient's assigned doctor, checking if a doctor is assigned
    public void displayAssignedDoctor() {

        System.out.println("-- My Assigned Doctor --\n");
        if (assignedDoctor == null) {
            System.out.println("No Assigned Doctor!\n");
        } else {
            System.out.println("Doctor ID: " + assignedDoctor.getdoctorID());
            System.out.println("Doctor Name: " + assignedDoctor.getName());
        }
    }

    // Method to cancel an appointment for the patient, ensuring the appointment exists and updating its status to "Cancelled" before saving the changes to file
    public void cancelAppointment(Scanner input) {

        if (appointments.isEmpty()) {
            System.out.println("No appointments to cancel!");
            return;
        }

        System.out.print("Enter Appointment ID to cancel: ");
        String apptId = input.nextLine().trim();
        boolean found = false;

        //Search for the appointment with the given ID in the patient's list of appointments and update its status
        for(Appointment appointment : appointments){
            if (appointment.getAppointmentId().equalsIgnoreCase(apptId)) {
                appointment.setStatus("Cancelled");
                found = true;
                break;
            }
        }

        // If the appointment is found and cancelled, save the updated list of appointments to file; otherwise, display an error message
        if (found) {
            FileManager.saveAppointment(HospitalSystem.getAppointments());
            System.out.println("Appointment Cancelled successfully and saved to file.");
        } else {
            System.out.println("Appointment ID not found.");
        }
    }

    // Method to book an appointment for the patient
    public void bookAppointment(Scanner input) {

        System.out.println("Book an Appointment:");
        // Check if the patient has an assigned doctor before allowing them to book an appointment
        if (assignedDoctor == null) {
            System.out.println("You are not assigned to a doctor yet. Cannot book an appointment.\n");

        } else {

            System.out.print("Enter appointment date (YYYY/MM/DD): ");
            String date = input.nextLine();
            System.out.print("Enter appointment time (HH:MM): ");
            String time = input.nextLine();

            // Validate the appointment date and time format and check for double booking before creating a new appointment
            if(!Appointment.isValidAppointment(date, time)) return;

            if(Appointment.isDoubleBooked(HospitalSystem.getAppointments(), assignedDoctor.getdoctorID(), date, time)){
                System.err.println("Error Doctor already has an appointment at this date and time.");
                return;
            }

            String appointmentID = ("A" + (HospitalSystem.getAppointments().size() + 1)).trim();
            
            // Create a new appointment with the provided details and add it to the system's list of appointments
            // The new appointment is also added to the assigned doctor's list of appointments to maintain consistency across the system
            Appointment newAppointment = new Appointment(appointmentID, this.patientID, assignedDoctor.getdoctorID(), date, time, Appointment.STATUS_CONFIRMED);
            HospitalSystem.getAppointments().add(newAppointment);
            assignedDoctor.appointments.add(newAppointment);
            appointments.add(newAppointment);

            System.out.println("Appointment booked successfully!");
            System.out.println("Appointment ID : " + appointmentID);
            System.out.println("Doctor: " + assignedDoctor.getName());
            System.out.println("Date: " + date);
            System.out.println("Time: " + time);
            System.out.println("Status: " + Appointment.STATUS_CONFIRMED + "\n");
            FileManager.saveAppointment(HospitalSystem.getAppointments());
        }

    }

    // Override toString() to provide a comma-separated representation of the Patient's information, including assigned doctor ID if available
    //override method from User abstract class
    @Override
    public String toString() {
        String docID = (assignedDoctor != null) ? assignedDoctor.getdoctorID() : "none";
        return getName() + "," + getUserName() + "," + getPassword() + "," + getPatientID() + "," + getAge() + "," + getGender() + "," + getphoneNumber() + "," + docID; 
    }
}