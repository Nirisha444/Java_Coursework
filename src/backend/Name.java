package backend;

/**
 * The Name class stores the first and last name of a competitor.
 * Provides methods to get full name and initials.
 * 
 * Author: Nirisha
 * Version: 1.0
 */
public class Name {
    private String firstName;
    private String lastName;

    /**
     * Constructs a Name object with first and last name.
     *
     * @param firstName first name of the competitor
     * @param lastName last name of the competitor
     */
    public Name(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters and setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    /**
     * Returns the initials of the competitor.
     *
     * @return initials as a String
     */
    public String getInitials() {
        return "" + firstName.charAt(0) + lastName.charAt(0);
    }

    /**
     * Returns the full name of the competitor.
     *
     * @return full name as "First Last"
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
