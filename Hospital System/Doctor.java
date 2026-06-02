import java.util.ArrayList;
import java.util.Scanner;

// Doctor class extends User, inheriting common fields like name, password, and phone number.
// A doctor has a specialization, department, a list of assigned patients, and a list of appointmets.
public class Doctor extends User {

    private String doctorID;            // Unique identifier for the doctor
    private String specialization;      // Medical specialization
    private String department;          // Hospital department
    
    // Public lists allow HospitalSystem to directly link appointments and patients
    // after loading from file without going through a method call
    public ArrayList<Patient> assignedPatients = new ArrayList<>();
    public ArrayList<Appointment> appointments = new ArrayList<>();

    // Constructor - calls the parent User constructor for shared fields,
    // then initializes doctor-specific fields
    public Doctor(String doctorID, String name, String username, String password, String specialization, String department, String phoneNumber) {
        super(name, password, phoneNumber, username);
        this.doctorID = doctorID;
        this.specialization = specialization;
        this.department = department;
    }

    // Getters
    public String getdoctorID() { return doctorID; }

    public String getSpecialization() { return specialization; }

    public String getDepartment() { return department; }

    // Displays the doctor menu and routes to the appropriate method based on input.
    // Overrides the abstract displayOptions() method from User.
    // Uses hasNextInt() to guard against crashes if the user types a non-number (letter or sth).
    // Loops until the doctor selects logout (option 5).
    @Override
    public void displayOptions(Scanner input) {
        int num = 0;
        do {
            System.out.println("\n**Doctor Menu**");
            System.out.println("1) View Personal Information");
            System.out.println("2) View My Assigned Patients");
            System.out.println("3) View My Appointments");
            System.out.println("4) Update Appointment Status");
            System.out.println("5) Log Out");
            System.out.print("Enter choice: ");
            
            // Guard against InputMismatchException if user types a non-integer
            if (input.hasNextInt()) {
                num = input.nextInt();
                input.nextLine(); // Clear the newline left in the buffer after nextInt()
            } else {
                input.nextLine(); // Discard invalid input and loop again
                continue;
            }

            switch (num) {
                case 1:
                displayDoctorInfo();
                break;
                case 2:
                displayAssignedpatients();
                break;
                case 3:
                displayDoctorAppointment();
                break;
                case 4:
                updateAppointmentStatus(input);
                break;
                case 5:
                    setLoggedout(true);
                    System.out.println("Logged Out successfully");
                    break;
                default:
                    System.out.println("Invalid Choice! Please try again.");
            }
        } while (num != 5);
    }

    // Displays the doctor's personal profile info
    public void displayDoctorInfo() {
        System.out.println("\n--Personal Information--");
        System.out.println("Doctor ID: " + doctorID);
        System.out.println("Name: " + getName());
        System.out.println("Specialization: " + specialization);
        System.out.println("Department: " + department);
        System.out.println("Phone Number: " + getphoneNumber());
    }

    // Displays all patients currently assigned to this doctor
    public void displayAssignedpatients() {
        System.out.println("\n--My Assigned Patients--");
        if (assignedPatients.isEmpty()) {
            System.out.println("No patients currently assigned to you.");
        } else {
            for (Patient p : assignedPatients) {
                System.out.println("ID: " + p.getPatientID() + " | Name: " + p.getName() + " | Phone: " + p.getphoneNumber());
            }
        }
    }

    // Displays all appointments scheduled for this doctor
    public void displayDoctorAppointment() {
        System.out.println("\n--My Appointments--");
        if (appointments.isEmpty()) {
            System.out.println("No appointments scheduled.");
        } else {
            for (Appointment app : appointments) {
                System.out.println("Appt ID: " + app.getAppointmentId() +
                                    " | Patient ID: " + app.getPatientID() +
                                    " | Date: " + app.getAppointmentDate() +
                                    " | Status: " + app.getStatus());
            }
        }
    }

    // Allows the doctor to update the status of one of their appointments.
    // The doctor enters appointment ID then chooses a new status.
    public void updateAppointmentStatus(Scanner input) {
        // prevent update if there are no appointments
        if (appointments.isEmpty()) {
            System.out.println("No appointments to update.");
            return;
        }
        
        System.out.print("Enter Appointment ID to update: ");

        String id = input.nextLine();
        
        boolean found = false;

        // Search for appointment using entered ID
        for (Appointment app : appointments) {

            if (app.getAppointmentId().equalsIgnoreCase(id)) {
                found = true;
                System.out.println("Current Status: " + app.getStatus());
                System.out.println("Choose New Status:\n1) Confirmed\n2) Completed\n3) Cancelled");
                int choice = input.nextInt();
                input.nextLine(); // Clear scanner buffer

                // Update appointment status based on choice
                switch (choice) {

                    case 1: app.setStatus(Appointment.STATUS_CONFIRMED);
                    System.out.println("Appointment Status Updated to Confirmed!\n");
                    // Save updated appointments to file
                    FileManager.saveAppointment(HospitalSystem.getAppointments());
                    break;

                    case 2: app.setStatus(Appointment.STATUS_COMPLETED);
                    System.out.println("Appointment Status Updated to Completed!\n");
                    FileManager.saveAppointment(HospitalSystem.getAppointments());
                    break;

                    case 3: app.setStatus(Appointment.STATUS_CANCELLED);
                        System.out.println("Appointment Status Updated to Cancelled!\n");
                        FileManager.saveAppointment(HospitalSystem.getAppointments());
                        break;

                    default:
                        System.out.println("Invalid choice. Status not changed.");
                        return;
                }
                
                // Save changes after update
                FileManager.saveAppointment(HospitalSystem.getAppointments());
                System.out.println("Status updated and saved successfully!");
                break;
            }
        }
        // If the appointment ID was not found (protection)
        if (!found) System.out.println("Appointment ID not found.");
    }

    // converts doctor object into CSV format for file storage
    @Override
    public String toString() {
        return doctorID + "," + getName() + "," + getUserName() + "," + getPassword() + "," + specialization + "," + department + "," + getphoneNumber();
    }
}
