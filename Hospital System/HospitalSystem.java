import java.util.ArrayList;
import java.util.Scanner;

//core system class that manages hospital's data and main menu loop
public class HospitalSystem {
    //static lists of all entities which are shared accross all instances and accessible by other classes via getters
    private static ArrayList<Patient> patients = new ArrayList<>();
    private static ArrayList<Doctor> doctors = new ArrayList<>();
    private static ArrayList<Admin> admins = new ArrayList<>();
    private static ArrayList<Appointment> appointments = new ArrayList<>();

    private Scanner input = new Scanner(System.in);

    //constructor that loads all the data from files when system starts
    //if no admin exists, a default admin account is created and saved
    public HospitalSystem() {
        loadAllData();
        if (admins.isEmpty()) {
            admins.add(new Admin("John Kamal", "123", "0123456789", "admin", "A1"));
            FileManager.saveUser(admins);
        }
    }
    
    //loads all data from files  and rebuilds object relationships in memory
    private void loadAllData() {
        try {
            patients = FileManager.loadPatient();
            doctors = FileManager.loadDoctors();
            admins = FileManager.loadAdmins();
            appointments = FileManager.loadAppointment();
            
            //replace the null values from FileManager with empty lists to avoid any null exception
            if (patients == null)
                patients = new ArrayList<>();
            if (doctors == null)
                doctors = new ArrayList<>();
            if (admins == null)
                admins = new ArrayList<>();
            if (appointments == null)
                appointments = new ArrayList<>();

            //link each appointment to its Doctor and Patient objects using matching IDs
            for (Appointment app : appointments) {
                for (Doctor d : doctors) {
                    if (app.getDoctorID().equalsIgnoreCase(d.getdoctorID())) {
                        d.appointments.add(app);
                    }
                }
                for (Patient p : patients) {
                    if (app.getPatientID().equalsIgnoreCase(p.getPatientID())) {
                        p.appointments.add(app);
                    }
                }
            }
            
            //replace temporary Doctor objects with the actual Doctor object from the loaded list
            for (Patient p : patients) {
                if (p.getAssignedDoctor() != null) {
                    String drID = p.getAssignedDoctor().getdoctorID();
                    //ensure the Doctor's assignedPatients list include this patient
                    for (Doctor d : doctors) {
                        if (d.getdoctorID().equalsIgnoreCase(drID)) {
                            p.setAssignedDoctor(d);
                            if (d.assignedPatients == null)
                                d.assignedPatients = new ArrayList<>();
                            if (!d.assignedPatients.contains(p)) {
                                d.assignedPatients.add(p);
                            }
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            System.out.println("Note: Starting with empty data or error occurred: " + e.getMessage());
        }
    }
    
    //static getters to allow other classes to access the shared data lists
    public static ArrayList<Doctor> getDoctors() {
        return doctors;
    }
    public static ArrayList<Patient> getPatients() {
        return patients;
    }
    public static ArrayList<Admin> getAdmins() {
        return admins;
    }
    public static ArrayList<Appointment> getAppointments() {
        return appointments;
    }
    
    //Main loop displayes the role selection menu and handles login
    //displays each user type displayOptions() method after login
    //runs until user chooses to exit the system
    public void start() {
        while (true) {
            System.out.println("\n=== Welcome to Alexandria Hospital System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. Doctor Login");
            System.out.println("3. Patient Login");
            System.out.println("4. Exit System");
            System.out.print("Select your role: ");
        
            int role = 0;
            if (input.hasNextInt()){
                role = input.nextInt();
                input.nextLine();
            } else{
                input.nextLine();
                continue;
            }
            
            //if user chooses to exit then shut down the system
            if (role == 4) {
                System.out.println("System shutting down... Goodbye!");
                break;
            }
            if(role < 1 || role > 3){
                System.out.println("Invalid choice. Please enter a valid one.");
                continue;
            }

            System.out.print("Username: ");
            String user = input.nextLine();
            System.out.print("Password: ");
            String pass = input.nextLine();

            switch (role) {
                case 1:
                    //attempt admin login, if successful then display admin menu
                    Admin a = loginAdmin(user, pass);
                    if (a != null) {
                        System.out.println("Welcome Admin: " + a.getName());
                        a.displayOptions(input);
                    }
                    else {
                        System.out.println("Invalid Admin Credentials!");
                    }
                    break;

                case 2:
                   //attempt doctor login, if successful then display doctor menu
                    Doctor d = loginDoctor(user, pass);
                    if (d != null) {
                        System.out.println("Welcome Dr. " + d.getName());
                        d.displayOptions(input);
                    }
                    else {
                        System.out.println("Doctor account not found!");
                    }
                    break;

                case 3:
                   //attempt patient login, if successful then display patient menu
                    Patient p = loginPatient(user, pass);
                    if (p != null) {
                        System.out.println("Welcome Patient: " + p.getName());
                        p.displayOptions(input);
                    }
                    else {
                        System.out.println("Patient account not found!");
                    }
                    break;
                
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    //search patients list for valid login info
    public Patient loginPatient(String userName, String password) {
        if (patients == null) {
            //throw a runtime exception if patient list is empty
            throw new RuntimeException("Error:No patients at the moment");
        }
        for (Patient user : patients) {
            if (userName.equalsIgnoreCase(user.userName) && password.equals(user.getPassword())) {
                return user;
            }
        }
        return null; //no match found
    }
    
    //search doctors list for valid login info
    public Doctor loginDoctor(String userName, String password) {
        if (doctors == null) {
            //throw a runtime exception if doctor list is empty
            throw new RuntimeException("Error:No doctors at the moment");
        }
        for (Doctor user : doctors) {
            if (userName.equalsIgnoreCase(user.userName) && password.equals(user.getPassword())) {
                return user;
            }
        }
        return null; //no match found
    }
    
    //search admins list for valid login info
    //private method because adminlogin is called internally from start method()
    private Admin loginAdmin(String user, String pass) {
        for (Admin a : admins) {
            if (a.getUserName().equalsIgnoreCase(user) && a.getPassword().equals(pass)) {
                return a;
            }
        }
        return null; //no match found
    }
}

