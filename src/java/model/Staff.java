package model;

/**
 * Staff entity extending User.
 */
public class Staff extends User {
    private static final long serialVersionUID = 1L;

    private String position;

    public Staff() {
        setRole("Staff");
    }

    public Staff(int userID, String email, String password, String fullName, String phoneNumber, String identityNumber, String position) {
        super(userID, email, password, fullName, phoneNumber, identityNumber);
        this.position = position;
        setRole("Staff");
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String pos) {
        this.position = pos;
    }
}
