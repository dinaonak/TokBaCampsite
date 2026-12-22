package controller;

import dao.CustomerDA;
import dao.UserDA;
import model.Customer;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling authentication, registration, profile/password updates, and customer management.
 */
@WebServlet(name = "AccountHandler", urlPatterns = {
        "/AccountHandler", "/LoginServlet", "/RegisterServlet",
        "/UpdateProfileServlet", "/PasswordServlet", "/CustomerServlet", "/LogoutServlet"
})
public class AccountHandler extends HttpServlet {
    private final UserDA userDA = new UserDA();
    private final CustomerDA customerDA = new CustomerDA();

    public Customer createAccount(String email, String pass, String name, String phone, String ic) {
        Customer c = new Customer(0, email, pass, name, phone, ic, "");
        return customerDA.save(c) ? c : null;
    }

    public boolean updateAccount(int userID, String email, String name, String phone, String ic) {
        User u = userDA.findByID(userID);
        if (u == null) return false;
        u.setEmail(email);
        u.setFullName(name);
        u.setPhoneNumber(phone);
        u.setIdentityNumber(ic);
        return userDA.update(u);
    }

    public User viewAccount(int userID) {
        return userDA.findByID(userID);
    }

    public boolean deleteAccount(int userID) {
        return customerDA.delete(userID);
    }

    public User authenticate(String email, String password) {
        return userDA.authenticate(email, password);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/LogoutServlet".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            if ("/RegisterServlet".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/RegisterForm.jsp");
            return;
        }
        if ("/UpdateProfileServlet".equals(path) || "/PasswordServlet".equals(path)) {
            User sessionUser = (User) req.getSession().getAttribute("user");
            if (sessionUser == null) {
                resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            } else {
                resp.sendRedirect(req.getContextPath() + resolveProfileJsp(sessionUser, null, "/PasswordServlet".equals(path)));
            }
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        if ("/CustomerServlet".equals(path) || "manageCustomer".equals(req.getParameter("boundary"))) {
            String action = req.getParameter("action");
            if ("edit".equals(action)) {
                int uid = parseInt(req.getParameter("userId"), 0);
                req.setAttribute("customer", customerDA.findByID(uid));
            }
            String q = req.getParameter("q");
            req.setAttribute("customers", filterCustomers(q));
            req.getRequestDispatcher("/admin/ManageCustomerForm.jsp").forward(req, resp);
            return;
        }
        if ("/RegisterServlet".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/RegisterForm.jsp");
            return;
        }
        if ("/UpdateProfileServlet".equals(path) || "/PasswordServlet".equals(path)) {
            User sessionUser = (User) req.getSession().getAttribute("user");
            if (sessionUser == null) {
                resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            } else {
                resp.sendRedirect(req.getContextPath() + resolveProfileJsp(sessionUser, null, "/PasswordServlet".equals(path)));
            }
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        HttpSession session = req.getSession();

        if ("/LoginServlet".equals(path) || "login".equals(req.getParameter("action"))) {
            String email = trim(req.getParameter("email"));
            String password = req.getParameter("password");
            User user = authenticate(email, password);
            if (user == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/LoginForm.jsp").forward(req, resp);
                return;
            }
            session.setAttribute("user", user);
            String redirectAfterLogin = (String) session.getAttribute("redirectAfterLogin");
            session.removeAttribute("redirectAfterLogin");
            if ("Admin".equalsIgnoreCase(user.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin/AdminDashboard.jsp");
            } else if ("Staff".equalsIgnoreCase(user.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/staff/ReceiveMaintenanceForm.jsp");
            } else if (redirectAfterLogin != null && !redirectAfterLogin.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + redirectAfterLogin);
            } else {
                resp.sendRedirect(req.getContextPath() + "/index.jsp");
            }
            return;
        }

        if ("/RegisterServlet".equals(path) || "register".equals(req.getParameter("action"))) {
            String fullName = trim(req.getParameter("fullName"));
            String phone = trim(req.getParameter("phone"));
            String idNo = trim(req.getParameter("idNo"));
            String email = trim(req.getParameter("email"));
            String password = req.getParameter("password");

            if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password == null || password.length() < 8) {
                req.setAttribute("error", "Please fill in all required fields (password min 8 chars).");
                req.getRequestDispatcher("/RegisterForm.jsp").forward(req, resp);
                return;
            }
            if (userDA.findByEmail(email) != null) {
                req.setAttribute("error", "Email is already registered.");
                req.getRequestDispatcher("/RegisterForm.jsp").forward(req, resp);
                return;
            }
            Customer created = createAccount(email, password, fullName, phone, idNo);
            if (created == null) {
                req.setAttribute("error", "Registration failed. Please check the database connection.");
                req.getRequestDispatcher("/RegisterForm.jsp").forward(req, resp);
                return;
            }
            session.setAttribute("user", created);
            session.setAttribute("flashSuccess", "Account registered successfully! Welcome, " + created.getFullName() + ".");
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }

        if ("/UpdateProfileServlet".equals(path) || "updateProfile".equals(req.getParameter("action"))) {
            User sessionUser = (User) session.getAttribute("user");
            String targetProfileJsp = resolveProfileJsp(sessionUser, req.getParameter("profileContext"), false);
            if (sessionUser == null) {
                req.setAttribute("error", "Unable to update profile. Please sign in first.");
                req.getRequestDispatcher(targetProfileJsp).forward(req, resp);
                return;
            }
            int uid = sessionUser.getUserID();
            String fullName = trim(req.getParameter("fullName"));
            String email = trim(req.getParameter("email"));
            String phone = trim(req.getParameter("phone"));
            String idNo = trim(req.getParameter("idNo"));

            if (fullName.isEmpty() || email.isEmpty()) {
                req.setAttribute("error", "Full name and email are required.");
                req.getRequestDispatcher(targetProfileJsp).forward(req, resp);
                return;
            }
            User existingEmail = userDA.findByEmail(email);
            if (existingEmail != null && existingEmail.getUserID() != uid) {
                req.setAttribute("error", "That email address is already registered to another account.");
                req.getRequestDispatcher(targetProfileJsp).forward(req, resp);
                return;
            }
            if (!updateAccount(uid, email, fullName, phone, idNo)) {
                req.setAttribute("error", "Unable to update profile in database.");
                req.getRequestDispatcher(targetProfileJsp).forward(req, resp);
                return;
            }
            User updated = viewAccount(uid);
            session.setAttribute("user", updated);
            targetProfileJsp = resolveProfileJsp(updated, req.getParameter("profileContext"), false);
            req.setAttribute("success", "Profile updated successfully.");
            req.getRequestDispatcher(targetProfileJsp).forward(req, resp);
            return;
        }

        if ("/PasswordServlet".equals(path) || "changePassword".equals(req.getParameter("action"))) {
            User sessionUser = (User) session.getAttribute("user");
            String targetPwJsp = resolveProfileJsp(sessionUser, req.getParameter("profileContext"), true);
            if (sessionUser == null) {
                req.setAttribute("error", "Please sign in to change your password.");
                req.getRequestDispatcher(targetPwJsp).forward(req, resp);
                return;
            }
            int uid = sessionUser.getUserID();
            String currentPw = req.getParameter("currentPassword");
            String newPw = req.getParameter("newPassword");
            String confirmPw = req.getParameter("confirmPassword");

            User u = viewAccount(uid);
            targetPwJsp = resolveProfileJsp(u != null ? u : sessionUser, req.getParameter("profileContext"), true);
            if (u == null) {
                req.setAttribute("error", "Please sign in to change your password.");
            } else if (currentPw == null || !currentPw.equals(u.getPassword())) {
                req.setAttribute("error", "Current password is incorrect.");
            } else if (newPw == null || newPw.length() < 8 || !newPw.equals(confirmPw)) {
                req.setAttribute("error", "New password must be at least 8 characters and match confirmation.");
            } else {
                u.setPassword(newPw);
                if (userDA.update(u)) {
                    session.setAttribute("user", u);
                    req.setAttribute("success", "Password updated successfully.");
                } else {
                    req.setAttribute("error", "Unable to update password in database.");
                }
            }
            req.getRequestDispatcher(targetPwJsp).forward(req, resp);
            return;
        }

        if ("/CustomerServlet".equals(path)) {
            String action = req.getParameter("action");
            if ("delete".equals(action)) {
                int uid = parseInt(req.getParameter("userId"), 0);
                if (!deleteAccount(uid)) {
                    req.setAttribute("error", "Cannot delete: this customer has existing reservation or inquiry records.");
                } else {
                    req.setAttribute("success", "Customer record deleted.");
                }
            } else if ("add".equals(action)) {
                String fullName = trim(req.getParameter("fullName"));
                String email = trim(req.getParameter("email"));
                String phone = trim(req.getParameter("phone"));
                String idNo = trim(req.getParameter("idNo"));
                if (fullName.isEmpty() || email.isEmpty()) {
                    req.setAttribute("error", "Full name and email are required.");
                } else if (userDA.findByEmail(email) != null) {
                    req.setAttribute("error", "Email already exists.");
                } else {
                    Customer created = createAccount(email, "camper1234", fullName, phone, idNo);
                    if (created == null) {
                        req.setAttribute("error", "Unable to save customer to database.");
                    } else {
                        req.setAttribute("success", "Customer added successfully.");
                    }
                }
            } else if ("update".equals(action)) {
                int uid = parseInt(req.getParameter("userId"), 0);
                String fullName = trim(req.getParameter("fullName"));
                String email = trim(req.getParameter("email"));
                String phone = trim(req.getParameter("phone"));
                String idNo = trim(req.getParameter("idNo"));
                User existingEmail = !email.isEmpty() ? userDA.findByEmail(email) : null;
                if (fullName.isEmpty() || email.isEmpty()) {
                    req.setAttribute("error", "Full name and email are required.");
                    req.setAttribute("customer", customerDA.findByID(uid));
                } else if (existingEmail != null && existingEmail.getUserID() != uid) {
                    req.setAttribute("error", "That email is already registered to another account.");
                    req.setAttribute("customer", customerDA.findByID(uid));
                } else if (updateAccount(uid, email, fullName, phone, idNo)) {
                    req.setAttribute("success", "Customer information updated.");
                } else {
                    req.setAttribute("error", "Unable to update customer.");
                }
            }
            req.setAttribute("customers", filterCustomers(null));
            req.getRequestDispatcher("/admin/ManageCustomerForm.jsp").forward(req, resp);
        }
    }

    public List<Customer> filterCustomers(String q) {
        List<Customer> all = customerDA.findAll();
        if (q == null || q.trim().isEmpty()) return all;
        String low = q.trim().toLowerCase();
        List<Customer> out = new ArrayList<Customer>();
        for (Customer c : all) {
            if ((c.getFullName() != null && c.getFullName().toLowerCase().contains(low))
                    || (c.getEmail() != null && c.getEmail().toLowerCase().contains(low))
                    || (c.getPhoneNumber() != null && c.getPhoneNumber().toLowerCase().contains(low))) {
                out.add(c);
            }
        }
        return out;
    }

    private static String resolveProfileJsp(User user, String context, boolean passwordPage) {
        String role = user != null ? user.getRole() : null;
        if ("Admin".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(context)) {
            return passwordPage ? "/admin/AdminPasswordForm.jsp" : "/admin/AdminProfileForm.jsp";
        }
        if ("Staff".equalsIgnoreCase(role) || "staff".equalsIgnoreCase(context)) {
            return passwordPage ? "/staff/StaffPasswordForm.jsp" : "/staff/StaffProfileForm.jsp";
        }
        return passwordPage ? "/PasswordForm.jsp" : "/ProfileForm.jsp";
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
