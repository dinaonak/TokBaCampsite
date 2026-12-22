package controller;

import dao.FAQDA;
import dao.InquiryDA;
import model.FAQ;
import model.Inquiry;
import model.Response;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller handling customer support inquiries, FAQ matching, and admin ticket replies.
 */
@WebServlet(name = "InquiryHandler", urlPatterns = {"/InquiryHandler", "/InquiryServlet", "/AdminChatServlet"})
public class InquiryHandler extends HttpServlet {
    private final InquiryDA inquiryDA = new InquiryDA();
    private final FAQDA faqDA = new FAQDA();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Inquiry submitInquiry(int custID, String custName, String type, String msg, String priority) {
        Inquiry inq = new Inquiry();
        inq.setCustomerID(custID);
        inq.setCustomerName(custName);
        inq.setInquiryType(type);
        inq.setInquiryMessage(msg);
        inq.setPriorityCategory(priority);
        inq.setInquiryDate(LocalDateTime.now().format(FMT));
        inq.setInquiryStatus("Open");
        if (!inquiryDA.saveInquiry(inq)) return null;

        Response initial = new Response(0, inq.getInquiryID(), "Customer", msg, inq.getInquiryDate());
        inquiryDA.saveResponse(initial);
        return inq;
    }

    public Inquiry viewInquiry(int inquiryID) {
        return inquiryDA.findInquiryByID(inquiryID);
    }

    public boolean respondToInquiry(int inquiryID, String responseMsg, String sender) {
        if (responseMsg == null || responseMsg.trim().isEmpty()) return false;
        Response resp = new Response(0, inquiryID, sender, responseMsg.trim(), LocalDateTime.now().format(FMT));
        return inquiryDA.saveResponse(resp);
    }

    public FAQ matchFAQ(String keyword) {
        List<FAQ> matches = faqDA.searchFAQ(keyword);
        return matches.isEmpty() ? null : matches.get(0);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        int ticketId = parseInt(req.getParameter("ticketId"), 0);

        if ("/AdminChatServlet".equals(path)) {
            String q = req.getParameter("q");
            List<Inquiry> tickets = filterInquiries(q);
            req.setAttribute("tickets", tickets);
            if (ticketId > 0) {
                req.setAttribute("ticket", viewInquiry(ticketId));
            }
            req.getRequestDispatcher("/admin/ManageInquiryForm.jsp").forward(req, resp);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user != null) {
            int custId = user.getUserID();
            List<Inquiry> myTickets = inquiryDA.findByCustomerID(custId);
            req.setAttribute("myTickets", myTickets);
            if (ticketId > 0) {
                Inquiry t = viewInquiry(ticketId);
                if (t != null && t.getCustomerID() == custId) {
                    req.setAttribute("ticket", t);
                }
            } else if (!"1".equals(req.getParameter("new")) && !myTickets.isEmpty()) {
                req.setAttribute("ticket", myTickets.get(0));
            }
        } else {
            req.setAttribute("myTickets", java.util.Collections.emptyList());
        }
        req.getRequestDispatcher("/InquiryForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/AdminChatServlet".equals(path)) {
            String action = req.getParameter("action");
            int ticketId = parseInt(req.getParameter("ticketId"), 0);
            if ("close".equals(action)) {
                if (inquiryDA.updateStatus(ticketId, "Resolved")) {
                    req.setAttribute("success", "Ticket marked as resolved.");
                } else {
                    req.setAttribute("error", "Unable to update ticket status.");
                }
            } else if ("delete".equals(action)) {
                if (inquiryDA.deleteInquiry(ticketId)) {
                    req.setAttribute("success", "Chat deleted.");
                    ticketId = 0;
                } else {
                    req.setAttribute("error", "Unable to delete chat.");
                }
            } else if ("reply".equals(action)) {
                String reply = req.getParameter("reply");
                if (respondToInquiry(ticketId, reply, "Admin")) {
                    req.setAttribute("success", "Reply sent.");
                } else {
                    req.setAttribute("error", "Unable to send reply.");
                }
            }
            req.setAttribute("tickets", filterInquiries(null));
            req.setAttribute("ticket", ticketId > 0 ? viewInquiry(ticketId) : null);
            req.getRequestDispatcher("/admin/ManageInquiryForm.jsp").forward(req, resp);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            req.getSession().setAttribute("flashError", "Please sign in to send a support message.");
            req.getSession().setAttribute("redirectAfterLogin", "/InquiryForm.jsp");
            resp.sendRedirect(req.getContextPath() + "/LoginForm.jsp");
            return;
        }
        int custId = user.getUserID();
        String custName = user.getFullName() != null ? user.getFullName() : "Camper";
        int ticketId = parseInt(req.getParameter("ticketId"), 0);
        String msg = req.getParameter("message");

        if (msg != null && !msg.trim().isEmpty()) {
            Inquiry existing = ticketId > 0 ? viewInquiry(ticketId) : null;
            if (existing == null || existing.getCustomerID() != custId) {
                Inquiry created = submitInquiry(custId, custName, "General", msg.trim(), "Normal");
                if (created != null) {
                    ticketId = created.getInquiryID();
                }
            } else {
                respondToInquiry(ticketId, msg.trim(), "Customer");
            }
            if (ticketId > 0) {
                FAQ faq = matchFAQ(msg);
                if (faq != null && !"true".equals(req.getParameter("escalate"))) {
                    respondToInquiry(ticketId, faq.getSimulatedAnswerText(), "Admin");
                }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/InquiryServlet?ticketId=" + ticketId);
    }

    private List<Inquiry> filterInquiries(String q) {
        List<Inquiry> all = inquiryDA.findAll();
        if (q == null || q.trim().isEmpty()) return all;
        String low = q.trim().toLowerCase();
        List<Inquiry> out = new ArrayList<Inquiry>();
        for (Inquiry t : all) {
            if ((t.getCustomerName() != null && t.getCustomerName().toLowerCase().contains(low))
                    || (t.getInquiryMessage() != null && t.getInquiryMessage().toLowerCase().contains(low))
                    || String.valueOf(t.getInquiryID()).contains(low)) {
                out.add(t);
            }
        }
        return out;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
