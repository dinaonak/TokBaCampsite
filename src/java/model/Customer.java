package model;

/**
 * Customer entity extending User.
 */
public class Customer extends User {
    private static final long serialVersionUID = 1L;

    private String address;

    public Customer() {
        setRole("Customer");
    }

    public Customer(int userID, String email, String password, String fullName, String phoneNumber, String identityNumber, String address) {
        super(userID, email, password, fullName, phoneNumber, identityNumber);
        this.address = address;
        setRole("Customer");
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String addr) {
        this.address = addr;
    }
}
