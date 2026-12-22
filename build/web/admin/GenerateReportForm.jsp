<%-- UCD119 Generate Report – Admin (step A1 1.1–1.2) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <c:set var="pageTitle" value="Generate Reports" />
      <c:set var="active" value="Generate Reports" />
      <%@ include file="/includes/adminHeader.jsp" %>

        <h1>Generate Reports</h1>

        <section class="card">
          <h3>Reports</h3>
          <p class="muted" style="margin-bottom:16px">Select a report category and date range to generate a structured
            analytics summary and downloadable PDF report.</p>
          <form action="${ctx}/ReportServlet" method="post" onsubmit="return validateReport()">
            <div class="grid g3">
              <div>
                <label for="reportType">Report Type <span class="req">*</span></label>
                <select id="reportType" name="reportType">
                  <option value="reservation">Reservations</option>
                  <option value="payment">Payments</option>
                  <option value="dispute">Reviews &amp; Complaints</option>
                </select>
              </div>
              <div>
                <label for="startDate">Start Date <span class="req">*</span></label>
                <input type="date" id="startDate" name="startDate">
              </div>
              <div>
                <label for="endDate">End Date <span class="req">*</span></label>
                <input type="date" id="endDate" name="endDate">
              </div>
            </div>

            <div class="toolbar" style="margin-top:16px;margin-bottom:0">
              <div class="grow" style="display:flex;gap:8px;flex-wrap:wrap;align-items:center">
                <span class="muted">Quick range:</span>
                <button type="button" class="btn ghost sm" onclick="setPreset('month')">This Month</button>
                <button type="button" class="btn ghost sm" onclick="setPreset('30days')">Last 30 Days</button>
                <button type="button" class="btn ghost sm" onclick="setPreset('year')">This Year</button>
              </div>
              <button type="submit" class="btn acc">Generate Report</button>
            </div>
          </form>
        </section>

        <script>
          function fmtDate(d) {
            return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
          }
          function setPreset(kind) {
            var now = new Date(), s = new Date(now), e = new Date(now);
            if (kind === 'month') {
              s = new Date(now.getFullYear(), now.getMonth(), 1);
            } else if (kind === '30days') {
              s.setDate(now.getDate() - 30);
            } else if (kind === 'year') {
              s = new Date(now.getFullYear(), 0, 1);
            }
            document.getElementById('startDate').value = fmtDate(s);
            document.getElementById('endDate').value = fmtDate(e);
            if (typeof syncAllDateDisplays === 'function') syncAllDateDisplays();
          }
          function validateReport() {
            var s = document.getElementById('startDate').value, e = document.getElementById('endDate').value;
            if (!s || !e) { toast('Please select a start and end date.'); return false; }
            if (s > e) { toast('Chronological range processing block. Start indices cannot exceed boundary caps.'); return false; } // E1
            return true;
          }
        </script>
        <%@ include file="/includes/adminFooter.jsp" %>