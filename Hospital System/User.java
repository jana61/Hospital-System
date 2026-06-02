import java.util.Scanner;

// Abstract base class representing a general user in the hospital system.
// ALL user types (admins, doctor, patient) inherit from this class(shared fields and behavior are defined here and reused by all subclasses)
public abstract class User {
    // Protected fields allow subclasses to access them directly without getters
    protected String userName;      // used for login authentication
    private String password;        // kept private --> only accessible through getters/ setters (encapsulation)
    protected String phoneNumber;
    protected String name;
    protected boolean isLoggedOut;  // tracks whether the user has logged out of the system

    // Default constructor --> allows creating a User object without arguments
    public User() {}

    // Parameterized constructor --> initializes all user fields using setter methods
    // This ensures any validation inside setters is applied during construction
    public User(String name, String password, String phoneNumber, String username) {
        setName(name);
        setPassword(password);
        setphoneNumber(phoneNumber);
        setUserName(username);
        isLoggedOut = true;     // User starts as logged out by default
    }

    // Setters and getters for each of the User's attributes
    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return this.password;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return this.userName;
    }

    public void setphoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getphoneNumber() {
        return phoneNumber;
    }

    public void setLoggedout(boolean isLoggedOut) {
        this.isLoggedOut = isLoggedOut;
    }

    // Abstract method that every subclass MUST implement
    // Each user type (Admin, Doctor, Patient) has its own menu,
    // so the behavior is defined differently in each subclass (polymorphism)
    public abstract void displayOptions(Scanner input);
}
