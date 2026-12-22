package model;

import java.io.Serializable;

/**
 * Base entity representing a system user.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int userID;
    private String email;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String identityNumber;
    private String role = "Customer";

    public User() {
    }

    public User(int userID, String email, String password, String fullName, String phoneNumber, String identityNumber) {
        this.userID = userID;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.identityNumber = identityNumber;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int id) {
        this.userID = id;
    }

    /** JSP EL alias */
    public int getUserId() {
        return userID;
    }

    public void setUserId(int id) {
        this.userID = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String pass) {
        this.password = pass;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String name) {
        this.fullName = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phone) {
        this.phoneNumber = phone;
    }

    /** JSP EL alias */
    public String getPhone() {
        return phoneNumber;
    }

    public void setPhone(String phone) {
        this.phoneNumber = phone;
    }

    public String getIdentityNumber() {
        return identityNumber;
    }

    public void setIdentityNumber(String ic) {
        this.identityNumber = ic;
    }

    /** JSP EL alias */
    public String getIdNo() {
        return identityNumber;
    }

    public void setIdNo(String ic) {
        this.identityNumber = ic;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
