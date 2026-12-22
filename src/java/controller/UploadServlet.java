package controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.file.Files;
import java.util.UUID;

/**
 * Shared file upload storage and serving endpoint (/uploads/*).
 */
@WebServlet(name = "UploadServlet", urlPatterns = {"/uploads/*"})
public class UploadServlet extends HttpServlet {
    private static final File UPLOAD_DIR = new File(System.getProperty("java.io.tmpdir"), "tokba_uploads");

    public static File getUploadDir() {
        if (!UPLOAD_DIR.exists()) {
            UPLOAD_DIR.mkdirs();
        }
        return UPLOAD_DIR;
    }

    public static String savePart(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) return null;
        String submitted = extractFileName(part);
        if (submitted == null || submitted.trim().isEmpty()) return null;
        String cleanName = new File(submitted).getName().replaceAll("[^A-Za-z0-9._-]", "_");
        String unique = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 6) + "_" + cleanName;
        File target = new File(getUploadDir(), unique);
        try (InputStream in = part.getInputStream(); OutputStream out = new FileOutputStream(target)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
        return unique;
    }

    public static byte[] readBytes(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) return new byte[0];
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream in = part.getInputStream()) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) {
                baos.write(buf, 0, len);
            }
        }
        return baos.toByteArray();
    }

    private static String extractFileName(Part part) {
        String disp = part.getHeader("content-disposition");
        if (disp == null) return null;
        for (String token : disp.split(";")) {
            token = token.trim();
            if (token.startsWith("filename=")) {
                return token.substring(9).replace("\"", "");
            }
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || path.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String rawName = path.substring(1);
        try {
            rawName = java.net.URLDecoder.decode(rawName, "UTF-8");
        } catch (Exception ignored) {
        }
        String fileName = new File(rawName).getName();
        File file = new File(getUploadDir(), fileName);
        if (!file.exists()) {
            // Fallback: check under deployed webapp /uploads folder if legacy file exists there
            String realUploads = getServletContext().getRealPath("/uploads");
            if (realUploads != null) {
                File legacy = new File(realUploads, fileName);
                if (legacy.exists()) file = legacy;
            }
        }
        if (!file.exists() || !file.isFile()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Uploaded file not found: " + fileName);
            return;
        }
        String mime = resolveMimeType(fileName);
        resp.setContentType(mime);
        resp.setHeader("Content-Disposition", "inline; filename=\"" + fileName.replace("\"", "") + "\"");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Cache-Control", "private, max-age=3600");
        resp.setContentLengthLong(file.length());
        Files.copy(file.toPath(), resp.getOutputStream());
    }

    private String resolveMimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        String mime = getServletContext().getMimeType(fileName);
        return mime != null ? mime : "application/octet-stream";
    }
}
