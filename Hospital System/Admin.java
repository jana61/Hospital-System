import java.util.ArrayList;
import java.util.Scanner;

// Admin class extends User, inheriting common fields like name, password, and phone number.
// The admin is the most privileged user - they can manage doctors, patients, and appointments.
public class Admin extends User {

    Scanner input = new Scanner(System.in); // Scanner for reading admin input from the console
    protected String adminID;              // Unique identifier for the admin

    // Constructor - calls the parent User constructor to set shared fields,
    // then sets the admin-specific field (adminID)
    public Admin(String name, String password, String phoneNumber, String username, String adminID) {
        super(name, password, phoneNumber, username);
        this.adminID = adminID;
    }

    // Getter for adminID
    public String getAdminID() {
        return adminID;
    }

    // Setter for adminID
    public void setAdminID(String adminID) {
        this.adminID = adminID;
    }

    // Adds a new doctor to the system after validating that the ID does not already exist.
    // Prompts the admin for all required doctor details, creates the Doctor object,
    // adds it to the list, and saves it to the file.
    public void addDoctor(ArrayList<Doctor> doctors) {
        System.out.println("Enter Doctor's ID: ");
        String doctorID = input.nextLine();
        if(!doctorID.matches("D[0-9]+")){
            System.out.println("Invalid Doctor ID format.");
            return;
        }

        // Check if a doctor with the same ID already exists to prevent duplicates
        for (Doctor d : doctors) {
            if (d.getdoctorID().equalsIgnoreCase(doctorID)) {
                System.out.println("Error: Doctor ID already exists.");
                return;
            }
        }

        // Collect all remaining doctor details from the admin
        System.out.println("Enter Name: ");
        String doctorName = input.nextLine();
        System.out.println("Enter Username: ");
        String doctorUsername = input.nextLine();
        System.out.println("Enter Password: ");
        String doctorPassword = input.nextLine();
        System.out.println("Enter Specialization: ");
        String specialization = input.nextLine();
        System.out.println("Enter Department: ");
        String department = input.nextLine();
        System.out.println("Enter Phone Number: ");
        String doctorNum = input.nextLine();
        if(!doctorNum.matches("[0-9]{11}")){
            System.out.println("Phone number must be 11 digits only.");
            return;
        }

        // Create the new Doctor object and add it to the list
        Doctor newDoctor = new Doctor(doctorID, doctorName, doctorUsername, doctorPassword, specialization, department, doctorNum);
        doctors.add(newDoctor);

        // Save the updated doctors list to the file
        FileManager.saveDoctor(doctors);
        System.out.println("Doctor added successfully.\n");
    }

    // Registers a new patient in the system after validating that the ID does not already exist.
    // Prompts the admin for all required patient details, creates the Patient object,
    // adds it to the list, and saves it to the file.
    public void registerPatient(ArrayList<Patient> patients) {
        System.out.println("Enter Patient's ID: ");
        String patientID = input.nextLine();
        if(!patientID.matches("P[0-9]+")){
            System.out.println("Invalid Patient ID format.");
        }

        // Check if a patient with the same ID already exists to prevent duplicates
        for (Patient p : patients) {
            if (p.getPatientID().equalsIgnoreCase(patientID)) {
                System.out.println("Error: Patient ID already exists.");
                return;
            }
        }

        // Collect all remaining patient details from the admin
        System.out.println("Enter name:");
        String patientName = input.nextLine();
        System.out.println("Enter Username: ");
        String patientUsername = input.nextLine();
        System.out.println("Enter Password: ");
        String patientPassword = input.nextLine();
        System.out.println("Enter Age: ");
        int patientAge = input.nextInt();
        input.nextLine(); // Clear the newline left in the buffer after nextInt()
        if(patientAge <= 0){
            System.out.println("Invalid age.");
            return;
        }
        System.out.println("Enter Gender: ");
        String patientGender = input.nextLine();
        System.out.println("Enter Phone Number: ");
        String patientNum = input.nextLine();
        if(!patientNum.matches("[0-9]{11}")){
            System.out.println("Phone number must be 11 digits only.");
            return;
        }


        // Create the new Patient object and add it to the list
        Patient newPatient = new Patient(patientName, patientUsername, patientPassword, patientID, patientAge, patientGender, patientNum);
        patients.add(newPatient);

        // Save the updated patients list to the file
        FileManager.savePatient(patients);
        System.out.println("Patient added successfully.\n");
    }

    // Assigns a patient to a specific doctor by linking them bidirectionally:
    // - The patient's assignedDoctor is set to the found doctor
    // - The doctor's assignedPatients list is updated with the patient
    // Both lists are saved to their respective files after the assignment.
    public void assignPatientToDoctor(ArrayList<Patient> patients, ArrayList<Doctor> doctors) {
        System.out.println("--- Assign Patient to Doctor ---");
        System.out.print("Enter Patient's ID: ");
        String pID = input.nextLine();
        System.out.print("Enter Doctor's ID: ");
        String drID = input.nextLine();

        // Search for the patient and doctor by their IDs
        Patient foundPatient = null;
        Doctor foundDoctor = null;

        for (Patient p : patients) {
            if (p.getPatientID().equalsIgnoreCase(pID)) {
                foundPatient = p;
                break;
            }
        }
        for (Doctor d : doctors) {
            if (d.getdoctorID().equalsIgnoreCase(drID)) {
                foundDoctor = d;
                break;
            }
        }

        // If either ID is not found, abort the assignment
        if (foundPatient == null || foundDoctor == null) {
            System.out.println("Error: Patient or Doctor ID not found!");
            return;
        }

        // Initialize the doctor's patient list if it is somehow null
        if (foundDoctor.assignedPatients == null) {
            foundDoctor.assignedPatients = new ArrayList<>();
        }

        // Set the doctor on the patient side
        foundPatient.setAssignedDoctor(foundDoctor);

        // Add the patient to the doctor's list only if not already there (avoid duplicates)
        if (!foundDoctor.assignedPatients.contains(foundPatient)) {
            foundDoctor.assignedPatients.add(foundPatient);
        }

        // Persist both updated lists to their files
        FileManager.savePatient(patients);
        FileManager.saveDoctor(doctors);
        System.out.println("Patient " + foundPatient.getName() + " is assigned to Dr." + foundDoctor.getName() + " successfully.");
    }

    // Creates a new appointment between a patient and a doctor.
    // Validates that: both IDs exist, the patient is assigned to that doctor,
    // and the doctor is not already booked at that date and time (no double-booking).
    // The appointment is added to the global list and to both the patient's and doctor's local lists.
    public void createAppointment(ArrayList<Patient> patients, ArrayList<Doctor> doctors, ArrayList<Appointment> appointments) {
        System.out.println("--- Create New Appointment ---");
        System.out.print("Enter Patient's ID: ");
        String pID = input.nextLine();
        System.out.print("Enter Doctor's ID: ");
        String drID = input.nextLine();

        // Search for the patient and doctor by their IDs
        Patient foundPatient = null;
        Doctor foundDoctor = null;

        for (Patient p : patients) {
            if (p.getPatientID().equalsIgnoreCase(pID)) {
                foundPatient = p;
                break;
            }
        }
        for (Doctor d : doctors) {
            if (d.getdoctorID().equalsIgnoreCase(drID)) {
                foundDoctor = d;
                break;
            }
        }

        // If either ID is not found, abort
        if (foundPatient == null || foundDoctor == null) {
            System.out.println("Error: IDs not found.");
            return;
        }

        // Validate that the patient is actually assigned to this specific doctor
        if (foundPatient.getAssignedDoctor() == null || !foundPatient.getAssignedDoctor().getdoctorID().equals(drID)) {
            System.out.println("Error: This patient is not assigned to this doctor. Please assign them first.");
            return;
        }

        // Collect appointment date and time from admin
        System.out.print("Enter Date (YYYY/MM/DD): ");
        String date = input.nextLine();
        if(!date.matches("\\d{4}/\\d{2}/\\d{2}")){
            System.out.println("Invalid date format. Use YYYY/MM/DD");
            return;
        }
        System.out.print("Enter Time (HH:MM): ");
        String time = input.nextLine();
        if(!time.matches("\\d{2}:\\d{2}")){
            System.out.println("Invalid time format. Use HH: MM");
            return;
        }

        // Check if the doctor already has an appointment at this exact date and time
        if (Appointment.isDoubleBooked(appointments, drID, date, time)) {
            System.out.println("Error: Doctor already has an appointment at this time!");
            return;
        }

        // Build the new appointment object using setters (which include their own validation)
        Appointment newApp = new Appointment();
        newApp.setAppointmentId("A" + (appointments.size() + 1)); // auto-generate ID based on list size
        newApp.setPatientID(pID);
        newApp.setDoctorID(drID);
        newApp.setAppointmentDate(date);
        newApp.setAppointmentTime(time);
        newApp.setStatus(Appointment.STATUS_CONFIRMED); // new appointments default to Confirmed

        // Add appointment to the global list and both the patient's and doctor's local lists
        appointments.add(newApp);

        if (foundPatient.appointments == null)
            foundPatient.appointments = new ArrayList<>();
        foundPatient.appointments.add(newApp);

        if (foundDoctor.appointments == null)
            foundDoctor.appointments = new ArrayList<>();
        foundDoctor.appointments.add(newApp);

        System.out.println("Appointment created successfully! ID: " + newApp.getAppointmentId());

        // Save all updated data to files
        FileManager.saveAppointment(appointments);
        FileManager.savePatient(patients);
        FileManager.saveDoctor(doctors);
    }

    // Displays all registered doctors and their details
    public void viewDoctors(ArrayList<Doctor> doctors) {
        System.out.println("===ALL DOCTORS===");
        if (doctors.isEmpty()) {
            System.out.println("No Doctors Registered.");
            return;
        }
        for (Doctor d : doctors) {
            System.out.println("Name: " + d.getName() + " | ID: " + d.getdoctorID() + " | Specialization: " + d.getSpecialization() + " | Department: " + d.getDepartment() + " | Phone Number: " + d.getphoneNumber());
        }
        System.out.println();
    }

    // Displays all registered patients and their details, including assigned doctor name if any
    public void viewPatients(ArrayList<Patient> patients) {
        System.out.println("===ALL PATIENTS===");
        if (patients.isEmpty()) {
            System.out.println("No Patients Registered.");
            return;
        }
        for (Patient p : patients) {
            // Show "None" if the patient has no assigned doctor yet
            String assignedDoctor;
            if (p.getAssignedDoctor() == null) {
                assignedDoctor = "None";
            } else {
                assignedDoctor = p.getAssignedDoctor().getName();
            }
            System.out.println("Name: " + p.getName() + " | ID: " + p.getPatientID() + " | Age: " + p.getAge() + " Gender: " + p.getGender() + " | Assigned Doctor: " + assignedDoctor + " | Phone Number: " + p.getphoneNumber());
        }
        System.out.println();
    }

    // Displays all appointments in the system with their full details
    public void viewAppointments(ArrayList<Appointment> appointments) {
        System.out.println("===ALL APPOINTMENTS===");
        if (appointments.isEmpty()) {
            System.out.println("No Appointments Created.");
            return;
        }
        for (Appointment a : appointments) {
            System.out.println("ID: " + a.getAppointmentId() + " | Patient: " + a.getPatientID() + " | Doctor: " + a.getDoctorID() + " | Date: " + a.getAppointmentDate() + " | Time: " + a.getAppointmentTime() + "| Status: " + a.getStatus());
        }
        System.out.println();
    }

    // Searches for a patient by ID and displays their info if found
    public void searchPatient(ArrayList<Patient> patients) {
        System.out.println("Enter Patient ID: ");
        String patientID = input.nextLine();
        for (Patient p : patients) {
            if (p.getPatientID().equalsIgnoreCase(patientID)) {
                System.out.println("---PATIENT INFO---");
                System.out.println("Name: " + p.getName() + "\nAge: " + p.getAge() + "\nGender: " + p.getGender() + "\nPhone Number: " + p.getphoneNumber());
                // Show assigned doctor name or "None" if unassigned
                String assignedDoctor;
                if (p.getAssignedDoctor() == null) {
                    assignedDoctor = "None";
                } else {
                    assignedDoctor = p.getAssignedDoctor().getName();
                }
                System.out.println("Assigned Doctor: " + assignedDoctor);
                return;
            }
        }
        System.out.println("Error: Patient with ID " + patientID + " not found.");
    }

    // Searches for a doctor by ID and displays their info if found
    public void searchDoctor(ArrayList<Doctor> doctors) {
        System.out.println("Enter Doctor ID: ");
        String doctorID = input.nextLine();
        for (Doctor d : doctors) {
            if (d.getdoctorID().equalsIgnoreCase(doctorID)) {
                System.out.println("---DOCTOR INFO---");
                System.out.println("Name: " + d.getName() + "\nSpecialization: " + d.getSpecialization() + "\nDepartment: " + d.getDepartment() + "\nPhone Number: " + d.getphoneNumber());
                return;
            }
        }
        System.out.println("Error: Doctor with ID " + doctorID + " not found.");
    }

    // Generates a summary report for the hospital including:
    // - Total counts of doctors, patients, and appointments
    // - Breakdown of appointments by status (Confirmed, Completed, Cancelled)
    // - Top 3 doctors ranked by number of appointments
    public void generateReports(ArrayList<Patient> patients, ArrayList<Doctor> doctors, ArrayList<Appointment> appointments) {
        System.out.println("***HOSPITAL REPORT***");

        // Print total counts
        System.out.println("Total Number of Doctors: " + doctors.size() +
                            "\nTotal Number of patients: " + patients.size() +
                            "\nTotal Number of Appointments: " +
                            appointments.size());

        // Count appointments by each status
        int confirmed = 0, completed = 0, cancelled = 0;
        for (Appointment a : appointments) {
            if (a.getStatus().equalsIgnoreCase(Appointment.STATUS_CONFIRMED)) {
                confirmed++;
            } else if (a.getStatus().equalsIgnoreCase(Appointment.STATUS_COMPLETED)) {
                completed++;
            } else if (a.getStatus().equalsIgnoreCase(Appointment.STATUS_CANCELLED)) {
                cancelled++;
            }
        }
        System.out.println ("->Confirmed: " + confirmed +
                            "\n->Completed: " + completed +
                            "\n->Cancelled: " + cancelled);

        // Find the top 3 doctors by number of appointments using a manual ranking approach
        System.out.println("---Top 3 doctors by appointments---");
        if (doctors.isEmpty()) {
            System.out.println("No Doctors found.");
        } else {
            Doctor first = null, second = null, third = null;
            for (Doctor d : doctors) {
                // Shift rankings down as we find doctors with more appointments
                if (first == null || d.appointments.size() > first.appointments.size()) {
                    third = second;
                    second = first;
                    first = d;
                } else if (second == null || d.appointments.size() > second.appointments.size()) {
                    third = second;
                    second = d;
                } else if (third == null || d.appointments.size() > third.appointments.size()) {
                    third = d;
                }
            }
            // Print results only if those ranked positions exist
            if (first != null) System.out.println("1.Dr. " + first.getName() + " | Appointments Number: " + first.appointments.size());
            if (second != null) System.out.println("2.Dr. " + second.getName() + " | Appointments Number: " + second.appointments.size());
            if (third != null) System.out.println("3.Dr. " + third.getName() + " | Appointments Number: " + third.appointments.size());
        }
    }

    // Displays the admin menu and routes input to the appropriate method.
    // Overrides the abstract displayOptions() method from User.
    // Loops until the admin chooses to save and logout (option 11).
    @Override
    public void displayOptions(Scanner input) {
        while (true) {
            System.out.println("===ADMIN MENU===");
            System.out.println("1.Add Doctor\n2.Register Patient\n3.Assign Patient to Doctor\n4.Create Appointment\n5.View All Doctors\n6.View All Patients");
            System.out.println("7.View All Appointments\n8.Search Patient by ID\n9.Search Doctor by ID\n10. Generate Reports\n11. Save and Logout");
            System.out.print("Enter your choice: ");

            // Guard against crash if user types a letter instead of a number
            if (!input.hasNextInt()) {
                input.nextLine(); // Discard invalid input and show menu again
                continue;
            }
            int choice = input.nextInt();
            input.nextLine(); // Clear newline left in buffer after nextInt()
            switch (choice) {
                case 1:
                    this.addDoctor(HospitalSystem.getDoctors());
                    break;
                case 2:
                    this.registerPatient(HospitalSystem.getPatients());
                    break;
                case 3:
                    this.assignPatientToDoctor(HospitalSystem.getPatients(), HospitalSystem.getDoctors());
                    break;
                case 4:
                    this.createAppointment(HospitalSystem.getPatients(), HospitalSystem.getDoctors(), HospitalSystem.getAppointments());
                    break;
                case 5:
                    this.viewDoctors(HospitalSystem.getDoctors());
                    break;
                case 6:
                    this.viewPatients(HospitalSystem.getPatients());
                    break;
                case 7:
                    this.viewAppointments(HospitalSystem.getAppointments());
                    break;
                case 8:
                    this.searchPatient(HospitalSystem.getPatients());
                    break;
                case 9:
                    this.searchDoctor(HospitalSystem.getDoctors());
                    break;
                case 10:
                    this.generateReports(HospitalSystem.getPatients(), HospitalSystem.getDoctors(), HospitalSystem.getAppointments());
                    break;
                case 11:
                    // Save all data and exit the menu loop
                    FileManager.saveDoctor(HospitalSystem.getDoctors());
                    FileManager.savePatient(HospitalSystem.getPatients());
                    FileManager.saveAppointment(HospitalSystem.getAppointments());
                    FileManager.saveUser(HospitalSystem.getAdmins());
                    System.out.println("Saved successfully. Logging out...");
                    return;
                default:
                    System.out.println("Invalid Input. Enter a valid  option.");
            }
        }
    }

    // Returns a comma-separated string representation of the admin for file storage
    @Override
    public String toString() {
        return this.getName() + "," + this.getPassword() + "," + this.getphoneNumber() + "," + this.getUserName() + "," + this.getAdminID();
    }
}
