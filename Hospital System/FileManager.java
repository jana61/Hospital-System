import java.io.*;
import java.util.ArrayList;
//utility class to handle all file operations in hospital system
public class FileManager {

    //save the list of doctors to text file
    //overwrites the file each time according to the current state of the list
    public static void saveDoctor(ArrayList<Doctor> doctors) {
        File file = new File("doctors.txt");

        try {
            //create the file if it doesn't already exists
            if (!file.exists()) {
                file.createNewFile();
            }

            //BufferedWriter provides effecient writing of characters
            //try with resources ensure the writer is closed automatically
            try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
                for (Doctor d : doctors) {
                    w.write(d.toString()); //each doctor is written as a csv line using toString()
                    w.newLine(); //separate with a new line
                }
            }
        }
        catch (IOException ex) {
            System.out.println("Error while handling the file: " + ex.getMessage());
        }
    }
    
    //save the list of admins to a text file
    //follows the same logic pattern as saveDoctor() method
    public static void saveUser(ArrayList<Admin> admins) {
        File file = new File("user.txt");
        
        try {
            if (!file.exists()) {
                file.createNewFile();
            }

            try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
                for (Admin a : admins) {
                    w.write(a.toString());
                    w.newLine();
                }
                System.out.println("User saved successfully");
            }
        }
        catch (IOException ex) {
            System.out.println("Error while handling the file: " + ex.getMessage());
        }
    }
    
    //save the list of patients to a text file
    //follows the same logic pattern as saveDoctor() and saveAdmin() methods
    public static void savePatient(ArrayList<Patient> patients) {
        File file = new File("patients.txt");
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
                for (Patient p : patients) {
                    w.write(p.toString());
                    w.newLine();
                }
            }
        } catch (IOException ex) {
            System.out.println("Error while handling the file: " + ex.getMessage());
        }
    }
    
    //save list of appointments to a text file
    //follows the same logic pattern as the other save methods
    public static void saveAppointment(ArrayList<Appointment> appointments) {
        File file = new File("appointments.txt");
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
                for (Appointment a : appointments) {
                    w.write(a.toString());
                    w.newLine();
                }
            }
        } catch (IOException ex) {
            System.out.println("Error while handling the file: " + ex.getMessage());
        }
    }
    
    //reads "doctors.txt" and make an arraylist of Doctor objects
    //expects each line to have atleast 7 comma-separated fields
    public static ArrayList<Doctor> loadDoctors() {
        File file = new File("doctors.txt");

        //if the file doesn't exist, it creates a new one.
        if (!file.exists()) {
            System.out.println("File not found and created new file");
            try {
                file.createNewFile();
            }
            catch (IOException e) {
                System.out.println("Error while creating file: " + e.getMessage());
            }
        }

        ArrayList<Doctor> doctorsList = new ArrayList<Doctor>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; //skip blank lines to avoid errors
                }
                String[] data = line.split(",");
                //only create an object if the line has the expected number of fields
                if (data.length >= 7) {
                    Doctor d = new Doctor(data[0], data[1], data[2], data[3], data[4], data[5], data[6]);
                    doctorsList.add(d);
                }
            }

            System.out.println("Doctors loaded successfully " + doctorsList.size());
            return doctorsList;
        }
        catch (IOException e) {
            System.out.println("Error while handling the file: " + e.getMessage());
        }
        return null;
    }
    
    //reads "patients.txt" and make an arraylist of Patient objects
    //handles 8th field which is the assigned doctor's ID
    public static ArrayList<Patient> loadPatient() {
        File file = new File("patients.txt");

        if (!file.exists()) {
            System.out.println("File not found and created new file");
            try {
                file.createNewFile();
            }
            catch (IOException e) {
                System.out.println("Error while creating file: " + e.getMessage());
            }
            return null;
        }

        ArrayList<Patient> patientsList = new ArrayList<Patient>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");
                if (data.length >= 7) {
                    Patient p = new Patient(data[0], data[1], data[2], data[3],
                    Integer.parseInt(data[4]), data[5], data[6]);
                    //if ana assigned doctor ID exists, a temporary Doctor object is created using just the ID
                    //The real Doctor object is linked in the HospitalSystem during data loading
                    if(data.length >= 8 && !data[7].equals("none")){
                        p.setAssignedDoctor(new Doctor(data[7], "", "", "", "", "", ""));
                    }
                    patientsList.add(p);
                }
            }

            System.out.println("Patients loaded successfully " + patientsList.size());
            return patientsList;
        }
        catch (IOException e) {
            System.out.println("Error while handling the file: " + e.getMessage());
        }
        return null;
    }
    
    //reads "appointments.txt" and make an arrylist of Appointment objects
    //expects each line to have atleast 6 comma-separated fields
    public static ArrayList<Appointment> loadAppointment() {
        File file = new File("appointments.txt");

        if (!file.exists()) {
            System.out.println("File not found and created new file");
            try {
                file.createNewFile();
            }
            catch (IOException e) {
                System.out.println("Error while creating file: " + e.getMessage());
            }
            return null;
        }

        ArrayList<Appointment> AppointmentList = new ArrayList<Appointment>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");
                if (data.length >= 6) {
                    Appointment a = new Appointment(data[0], data[1], data[2], data[3], data[4], data[5]);
                    AppointmentList.add(a);
                }
            }

            System.out.println("Appointments loaded successfully " + AppointmentList.size());
            return AppointmentList;
        }
        catch (IOException e) {
            System.out.println("Error while handling the file: " + e.getMessage());
        }
        return null;
    }
        //reads "user.txt" and make an arraylist of Admin objects
        //expects each line to have atleast 5 comma-separated fields
        //uses a general exception catch to handle any formatting issues
        public static ArrayList<Admin> loadAdmins() {
        File file = new File("user.txt");

        if (!file.exists()) {
            System.out.println("File not found and created new file");
            try {
                file.createNewFile();
            }
            catch (IOException e) {
                System.out.println("Error while creating file: " + e.getMessage());
            }
            return null;
        }

        ArrayList<Admin> adminsList = new ArrayList<Admin>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");
                if (data.length >= 5) {
                    Admin admin = new Admin(data[0], data[1], data[2], data[3], data[4]);
                    adminsList.add(admin);
                }
            }
            System.out.println("Admins loaded successfully " + adminsList.size());
            return adminsList;
        }
        catch (Exception e) {
            System.out.println("Error while loading admins: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
