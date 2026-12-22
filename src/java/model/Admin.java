package model;

/**
 * Admin entity extending User.
 */
public class Admin extends User {
    private static final long serialVersionUID = 1L;

    private int adminLevel;

    public Admin() {
        setRole("Admin");
        this.adminLevel = 1;
    }

    public Admin(int userID, String email, String password, String fullName, String phoneNumber, String identityNumber, int adminLevel) {
        super(userID, email, password, fullName, phoneNumber, identityNumber);
        this.adminLevel = adminLevel;
        setRole("Admin");
    }

    public int getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(int lvl) {
        this.adminLevel = lvl;
    }
}
