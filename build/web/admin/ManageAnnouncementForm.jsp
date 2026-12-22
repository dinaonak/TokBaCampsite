<%-- Boundary: ManageAnnouncement (AnnouncementHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
          <c:set var="pageTitle" value="Manage Announcements" />
          <c:set var="active" value="Announcements" />
          <%@ include file="/includes/adminHeader.jsp" %>

            <h1>Manage Announcements</h1>

            <section class="card">
              <form class="toolbar" action="${ctx}/AdminAnnouncementServlet" method="get">
                <input type="hidden" name="action" value="manage">

                <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>"
                  placeholder="Search by ID, title or content..." oninput="filterTable(this,'annTable')">

                <select name="type" onchange="this.form.submit()" style="max-width:200px">
                  <option value="">All Types</option>
                  <c:forEach var="t" items="${types}">
                    <option value="<c:out value='${t}'/>" ${param.type==t ? 'selected' : '' }>
                      <c:out value="${t}" />
                    </option>
                  </c:forEach>
                </select>

                <select name="status" onchange="this.form.submit()" style="max-width:160px">
                  <option value="">All Statuses</option>
                  <c:forEach var="s" items="${statuses}">
                    <option value="<c:out value='${s}'/>" ${param.status==s ? 'selected' : '' }>
                      <c:out value="${s}" />
                    </option>
                  </c:forEach>
                </select>

                <a class="btn acc" href="${ctx}/admin/AnnouncementForm.jsp" style="white-space:nowrap">+ New
                  Announcement</a>
              </form>

              <p class="muted" style="margin:-2px 0 10px">Click an announcement ID to view its full details and
                attachment.</p>
              <div class="table-wrap">
                <table id="annTable">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Date</th>
                      <th>Title</th>
                      <th>Type</th>
                      <th>Attachment</th>
                      <th>Status</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="a" items="${announcements}">
                      <tr>
                        <td>
                          <a href="${ctx}/AdminAnnouncementServlet?action=view&amp;id=${a.id}&amp;q=${fn:escapeXml(param.q)}&amp;type=${fn:escapeXml(param.type)}&amp;status=${fn:escapeXml(param.status)}"
                            style="font-weight:700">#${a.id}</a>
                        </td>
                        <td style="white-space:nowrap">${dt:fmt(a.date)}</td>
                        <td>
                          <c:out value="${a.title}" />
                        </td>
                        <td><span class="badge pending">
                            <c:out value="${a.type}" />
                          </span></td>
                        <td>
                          <c:choose>
                            <c:when test="${not empty a.attachment}">
                              <a href="${ctx}/uploads/${a.attachment}" target="_blank">View file</a>
                            </c:when>
                            <c:otherwise><span class="muted">None</span></c:otherwise>
                          </c:choose>
                        </td>
                        <td><span class="badge ${a.status == 'Active' ? 'active' : 'pending'}">
                            <c:out value="${a.status}" />
                          </span></td>
                        <td style="white-space:nowrap">
                          <a class="btn ghost sm"
                            href="${ctx}/AdminAnnouncementServlet?action=edit&amp;id=${a.id}">Edit</a>
                          <form action="${ctx}/AdminAnnouncementServlet" method="post" style="display:inline"
                            onsubmit="return confirm('Delete this announcement?')">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${a.id}">
                            <input type="hidden" name="q" value="<c:out value='${param.q}'/>">
                            <input type="hidden" name="filterType" value="<c:out value='${param.type}'/>">
                            <input type="hidden" name="filterStatus" value="<c:out value='${param.status}'/>">
                            <button class="btn danger sm">Delete</button>
                          </form>
                        </td>
                      </tr>
                    </c:forEach>
                    <c:if test="${empty announcements}">
                      <tr>
                        <td colspan="7" class="muted">No announcements found.</td>
                      </tr>
                    </c:if>
                  </tbody>
                </table>
              </div>
            </section>

            <!-- Announcement Detail Modal (opened when admin clicks ID) -->
            <c:if test="${not empty viewAnnouncement}">
              <c:set var="va" value="${viewAnnouncement}" />
              <div class="modal open" id="annDetailModal">
                <div class="box wide">
                  <div class="toolbar" style="margin-bottom:10px">
                    <div class="grow">
                      <span class="badge pending">
                        <c:out value="${va.type}" />
                      </span>
                      <span class="badge ${va.status == 'Active' ? 'active' : 'pending'}" style="margin-left:4px">
                        <c:out value="${va.status}" />
                      </span>
                      <h2 style="margin-top:8px">#${va.id} &middot;
                        <c:out value="${va.title}" />
                      </h2>
                    </div>
                    <a class="btn ghost sm"
                      href="${ctx}/AdminAnnouncementServlet?action=manage&amp;q=${fn:escapeXml(param.q)}&amp;type=${fn:escapeXml(param.type)}&amp;status=${fn:escapeXml(param.status)}">&times;
                      Close</a>
                  </div>
                  <div class="summary" style="margin-bottom:12px">
                    <p><span>Announcement ID</span><b>#${va.id}</b></p>
                    <p><span>Published Date</span><b>${dt:fmt(va.date)}</b></p>
                    <p><span>Type</span><b>
                        <c:out value="${va.type}" />
                      </b></p>
                    <p><span>Status</span><b>
                        <c:out value="${va.status}" />
                      </b></p>
                  </div>
                  <h4 style="margin:8px 0 4px">Content</h4>
                  <p
                    style="white-space:pre-line;background:#f8fafb;border:1px solid var(--line);border-radius:10px;padding:12px;margin:0 0 12px">
                    <c:out value="${va.content}" />
                  </p>
                  <c:if test="${not empty va.attachment}">
                    <h4 style="margin:8px 0 6px">Attachment</h4>
                    <c:set var="attLow" value="${fn:toLowerCase(va.attachment)}" />
                    <c:if
                      test="${fn:endsWith(attLow, '.png') or fn:endsWith(attLow, '.jpg') or fn:endsWith(attLow, '.jpeg') or fn:endsWith(attLow, '.gif') or fn:endsWith(attLow, '.webp')}">
                      <img src="${ctx}/uploads/${va.attachment}" alt="Announcement attachment"
                        style="display:block;max-width:100%;max-height:280px;object-fit:contain;border:1px solid var(--line);border-radius:10px;margin-bottom:8px;background:#f8fafb">
                    </c:if>
                    <p style="margin:0"><a class="btn ghost sm" href="${ctx}/uploads/${va.attachment}"
                        target="_blank">Open Attachment in New Tab</a></p>
                  </c:if>
                  <div class="btn-row">
                    <a class="btn ghost"
                      href="${ctx}/AdminAnnouncementServlet?action=manage&amp;q=${fn:escapeXml(param.q)}&amp;type=${fn:escapeXml(param.type)}&amp;status=${fn:escapeXml(param.status)}">Close</a>
                    <a class="btn acc" href="${ctx}/AdminAnnouncementServlet?action=edit&amp;id=${va.id}">Edit
                      Announcement</a>
                  </div>
                </div>
              </div>
            </c:if>
            <%@ include file="/includes/adminFooter.jsp" %>