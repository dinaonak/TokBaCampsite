package controller;

import dao.AnnouncementDA;
import model.Announcement;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Controller handling announcement publishing, editing, deletion, and customer viewing.
 */
@WebServlet(name = "AnnouncementHandler", urlPatterns = {"/AnnouncementHandler", "/AnnouncementServlet", "/AdminAnnouncementServlet"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class AnnouncementHandler extends HttpServlet {
    private final AnnouncementDA announcementDA = new AnnouncementDA();

    public Announcement publishAnnouncement(String title, String content, String type, String image) {
        Announcement a = new Announcement(0, title, content, type, LocalDate.now().toString(), image, "Active");
        return announcementDA.saveAnnouncement(a) ? a : null;
    }

    public Announcement viewAnnouncement(int announcementID) {
        return announcementDA.findByID(announcementID);
    }

    public boolean deleteAnnouncement(int announcementID) {
        return announcementDA.deleteAnnouncement(announcementID);
    }

    /** Loads the announcement list (filtered) plus the dropdown values for the manage page. */
    private void loadManageData(HttpServletRequest req, String q, String type, String status) {
        req.setAttribute("announcements", announcementDA.search(q, type, status));
        req.setAttribute("types", announcementDA.findDistinctTypes());
        req.setAttribute("statuses", announcementDA.findDistinctStatuses());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String action = req.getParameter("action");
        int id = parseInt(req.getParameter("id"), 0);

        if ("/AdminAnnouncementServlet".equals(path)) {
            if ("edit".equals(action) && id > 0) {
                req.setAttribute("announcement", viewAnnouncement(id));
                req.getRequestDispatcher("/admin/AnnouncementForm.jsp").forward(req, resp);
                return;
            }
            if ("view".equals(action) && id > 0) {
                req.setAttribute("viewAnnouncement", viewAnnouncement(id));
                loadManageData(req,
                        req.getParameter("q"),
                        req.getParameter("type"),
                        req.getParameter("status"));
                req.getRequestDispatcher("/admin/ManageAnnouncementForm.jsp").forward(req, resp);
                return;
            }
            if ("manage".equals(action)) {
                loadManageData(req,
                        req.getParameter("q"),
                        req.getParameter("type"),
                        req.getParameter("status"));
                req.getRequestDispatcher("/admin/ManageAnnouncementForm.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("announcements", announcementDA.findLatest());
            req.getRequestDispatcher("/admin/AnnouncementForm.jsp").forward(req, resp);
            return;
        }

        if (id > 0) {
            req.setAttribute("announcement", viewAnnouncement(id));
        } else {
            req.setAttribute("announcements", announcementDA.findByType(req.getParameter("type")));
        }
        req.getRequestDispatcher("/ViewAnnouncementForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            if (deleteAnnouncement(id)) {
                req.setAttribute("success", "Announcement deleted.");
            } else {
                req.setAttribute("error", "Unable to delete announcement.");
            }
            // Keep the filters the admin had applied before deleting
            loadManageData(req,
                    req.getParameter("q"),
                    req.getParameter("filterType"),
                    req.getParameter("filterStatus"));
            req.getRequestDispatcher("/admin/ManageAnnouncementForm.jsp").forward(req, resp);
            return;
        }

        String title = req.getParameter("title");
        String type = req.getParameter("type");
        String content = req.getParameter("content");
        if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
            req.setAttribute("error", "Please fill out title and content for the announcement.");
            if ("update".equals(action)) {
                req.setAttribute("announcement", viewAnnouncement(parseInt(req.getParameter("id"), 0)));
            }
            req.getRequestDispatcher("/admin/AnnouncementForm.jsp").forward(req, resp);
            return;
        }
        String uploaded = null;
        try {
            Part part = req.getPart("attachment");
            uploaded = UploadServlet.savePart(part);
        } catch (Exception ignored) {
        }

        if ("update".equals(action)) {
            int id = parseInt(req.getParameter("id"), 0);
            String status = req.getParameter("status");
            Announcement a = viewAnnouncement(id);
            if (a != null) {
                a.setTitleHeader(title.trim());
                a.setAnnouncementType(type);
                a.setContent(content.trim());
                if ("Active".equalsIgnoreCase(status) || "Inactive".equalsIgnoreCase(status)) {
                    a.setStatus(status);
                }
                if (uploaded != null) a.setImageAttachment(uploaded);
                if (announcementDA.updateAnnouncement(a)) {
                    req.setAttribute("success", "Announcement updated successfully!");
                } else {
                    req.setAttribute("error", "Announcement update failed. Please check the database connection.");
                }
            } else {
                req.setAttribute("error", "Announcement not found.");
            }
        } else {
            if (publishAnnouncement(title.trim(), content.trim(), type, uploaded != null ? uploaded : "") != null) {
                req.setAttribute("success", "Announcement published successfully!");
            } else {
                req.setAttribute("error", "Announcement could not be saved. Please check the database connection.");
            }
        }
        loadManageData(req, null, null, null);
        req.getRequestDispatcher("/admin/ManageAnnouncementForm.jsp").forward(req, resp);
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}