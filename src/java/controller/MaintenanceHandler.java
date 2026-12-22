package controller;

import dao.MaintenanceDA;
import model.MaintenanceTask;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling admin maintenance scheduling and staff status updates.
 */
@WebServlet(name = "MaintenanceHandler", urlPatterns = {"/MaintenanceHandler", "/MaintenanceServlet", "/StaffMaintenanceServlet"})
public class MaintenanceHandler extends HttpServlet {
    private final MaintenanceDA maintenanceDA = new MaintenanceDA();

    public MaintenanceTask scheduleTask(String target, String category, String priority, String date, String desc) {
        MaintenanceTask t = new MaintenanceTask();
        t.setTargetType(target);
        t.setCategory(category);
        t.setPriorityLevel(priority);
        t.setTargetScheduledDate(date);
        t.setTaskDescription(desc);
        t.setExecutionStatus("Pending");
        t.addHistory(LocalDate.now().toString(), "Pending", "Admin", "Task scheduled.");
        return maintenanceDA.saveTask(t) ? t : null;
    }

    public boolean updateTaskStatus(int maintenanceID, String status, String staffName, String remarks) {
        MaintenanceTask t = maintenanceDA.findByID(maintenanceID);
        if (t == null) return false;
        t.setExecutionStatus(status);
        t.addHistory(LocalDate.now().toString(), status, staffName, remarks);
        return maintenanceDA.updateTask(t);
    }

    public MaintenanceTask viewTask(int maintenanceID) {
        return maintenanceDA.findByID(maintenanceID);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String action = req.getParameter("action");
        int id = parseInt(req.getParameter("id"), 0);

        if ("/StaffMaintenanceServlet".equals(path)) {
            if ("view".equals(action) && id > 0) {
                req.setAttribute("task", viewTask(id));
                req.getRequestDispatcher("/staff/UpdateMaintenanceForm.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("reminders", filterTasks(req.getParameter("q"), req.getParameter("priority"), req.getParameter("category"), req.getParameter("status")));
            req.getRequestDispatcher("/staff/ReceiveMaintenanceForm.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action) && id > 0) {
            req.setAttribute("task", viewTask(id));
        }
        req.setAttribute("tasks", filterTasks(req.getParameter("q"), req.getParameter("priority"), req.getParameter("category"), req.getParameter("status")));
        req.getRequestDispatcher("/admin/MaintenanceForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        String action = req.getParameter("action");

        if ("/StaffMaintenanceServlet".equals(path)) {
            int id = parseInt(req.getParameter("id"), 0);
            String status = req.getParameter("status");
            String remarks = req.getParameter("remarks");
            User user = (User) req.getSession().getAttribute("user");
            String staffName = user != null ? user.getFullName() : "Staff";
            if (updateTaskStatus(id, status, staffName, remarks)) {
                req.setAttribute("success", "Maintenance status updated successfully.");
            } else {
                req.setAttribute("error", "Maintenance task not found.");
            }
            if ("list".equals(req.getParameter("returnTo"))) {
                req.setAttribute("reminders", filterTasks(req.getParameter("filterQ"), req.getParameter("filterPriority"),
                        req.getParameter("filterCategory"), req.getParameter("filterStatus")));
                req.getRequestDispatcher("/staff/ReceiveMaintenanceForm.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("task", viewTask(id));
            req.getRequestDispatcher("/staff/UpdateMaintenanceForm.jsp").forward(req, resp);
            return;
        }

        if ("delete".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (maintenanceDA.deleteTask(id)) {
                req.setAttribute("success", "Maintenance task record deleted.");
            } else {
                req.setAttribute("error", "Unable to delete maintenance task.");
            }
        } else if ("update".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            String desc = req.getParameter("description");
            String targetDate = req.getParameter("targetDate");
            MaintenanceTask t = viewTask(id);
            if (desc == null || desc.trim().isEmpty() || targetDate == null || targetDate.trim().isEmpty()) {
                req.setAttribute("error", "Target date and description are required.");
                req.setAttribute("task", t);
            } else if (t != null) {
                t.setCategory(req.getParameter("category"));
                t.setPriorityLevel(req.getParameter("priority"));
                t.setTargetScheduledDate(targetDate.trim());
                t.setTaskDescription(desc.trim());
                if (maintenanceDA.updateTask(t)) {
                    req.setAttribute("success", "Maintenance task updated successfully.");
                } else {
                    req.setAttribute("error", "Unable to update maintenance task in database.");
                }
            } else {
                req.setAttribute("error", "Maintenance task not found.");
            }
        } else {
            String desc = req.getParameter("description");
            String targetDate = req.getParameter("targetDate");
            if (desc == null || desc.trim().isEmpty() || targetDate == null || targetDate.trim().isEmpty()) {
                req.setAttribute("error", "Target date and description are required.");
            } else {
                MaintenanceTask created = scheduleTask("General", req.getParameter("category"), req.getParameter("priority"),
                        targetDate.trim(), desc.trim());
                if (created != null) {
                    req.setAttribute("success", "Maintenance task scheduled successfully.");
                } else {
                    req.setAttribute("error", "Unable to schedule maintenance task in database.");
                }
            }
        }
        req.setAttribute("tasks", maintenanceDA.findAll());
        req.getRequestDispatcher("/admin/MaintenanceForm.jsp").forward(req, resp);
    }

    public List<MaintenanceTask> filterTasks(String q, String priority, String category, String status) {
        List<MaintenanceTask> out = new ArrayList<MaintenanceTask>();
        String lowQ = q != null ? q.trim().toLowerCase() : "";
        for (MaintenanceTask t : maintenanceDA.findAll()) {
            if (priority != null && !priority.isEmpty() && !priority.equalsIgnoreCase(t.getPriorityLevel())) continue;
            if (category != null && !category.isEmpty() && !category.equalsIgnoreCase(t.getCategory())) continue;
            if (status != null && !status.isEmpty() && !status.equalsIgnoreCase(t.getExecutionStatus())) continue;
            if (!lowQ.isEmpty()) {
                boolean match = (t.getTaskDescription() != null && t.getTaskDescription().toLowerCase().contains(lowQ))
                        || (t.getCategory() != null && t.getCategory().toLowerCase().contains(lowQ))
                        || (t.getTargetType() != null && t.getTargetType().toLowerCase().contains(lowQ))
                        || (t.getExecutionStatus() != null && t.getExecutionStatus().toLowerCase().contains(lowQ))
                        || String.valueOf(t.getMaintenanceID()).contains(lowQ);
                if (!match) continue;
            }
            out.add(t);
        }
        return out;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
