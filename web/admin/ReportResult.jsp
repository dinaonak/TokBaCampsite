<%-- UCD119 Report Result – Admin (A1 1.3–1.6) Request attributes: reportType, startDate, endDate, total, confirmed,
  confirmedPaidCount, pending, rejected, revenue, amountCollected, outstandingBalance, pendingValue, avgBookingValue,
  confirmationRate, totalGuests, totalNights, fullPaymentCount, depositPaymentCount, plotStats, rows, disputeRows,
  highUrgency, mediumUrgency, lowUrgency, resolutionRate, categoryBreakdown, zoneBreakdown --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
          <c:set var="pageTitle" value="Report Result" />
          <c:set var="active" value="Generate Reports" />
          <%@ include file="/includes/adminHeader.jsp" %>
            <c:set var="max" value="${total > 0 ? total : 1}" />
            <c:set var="isDispute" value="${reportType == 'dispute'}" />
            <c:set var="reportLabel"
              value="${reportType == 'payment' ? 'Payments Report' : (isDispute ? 'Complaints & Disputes Report' : 'Reservations Report')}" />
            <c:set var="periodText" value="${dt:fmt(startDate)} to ${dt:fmt(endDate)}" />

            <style>
              .report-doc-header {
                display: flex;
                justify-content: space-between;
                align-items: flex-start;
                gap: 16px;
                flex-wrap: wrap;
                background: #fff;
                border: 1px solid var(--line);
                border-top: 4px solid var(--acc);
                border-radius: 12px;
                padding: 18px 22px;
                margin-bottom: 16px
              }

              .report-doc-header .org {
                font-size: 12px;
                font-weight: 800;
                letter-spacing: .08em;
                color: var(--acc);
                text-transform: uppercase
              }

              .report-doc-header h1 {
                margin: 4px 0 2px;
                font-size: 24px
              }

              .report-meta {
                display: grid;
                grid-template-columns: auto auto;
                gap: 4px 16px;
                font-size: 13px;
                background: #f7f9f9;
                border: 1px solid var(--line);
                border-radius: 8px;
                padding: 10px 14px
              }

              .report-meta span {
                color: var(--mut)
              }

              .report-meta b {
                text-align: right
              }

              .report-print-footer {
                display: none
              }

              .num {
                text-align: right;
                white-space: nowrap
              }

              .stat small {
                display: block;
                font-size: 12px;
                color: var(--mut);
                margin-top: 2px
              }

              .stat.highlight {
                background: #edf7f8;
                border-color: #9fd0d5
              }

              .stat.highlight b {
                color: var(--acc2)
              }

              .bars div.bar-ok {
                background: #2f855a
              }

              .bars div.bar-warn {
                background: #d69e2e
              }

              .bars div.bar-err {
                background: #c53030
              }

              .info-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
                gap: 10px
              }

              .info-item {
                background: #f8fafb;
                border: 1px solid var(--line);
                border-radius: 10px;
                padding: 10px 12px
              }

              .info-item span {
                display: block;
                font-size: 12px;
                color: var(--mut)
              }

              .info-item b {
                font-size: 17px;
                color: var(--ink)
              }

              .rev-note {
                font-size: 12px;
                color: var(--mut);
                margin-top: 8px
              }

              #reportTable th {
                background: #f1f5f6;
                border-top: 1px solid var(--line);
                border-bottom: 2px solid #cbd5e1
              }

              #reportTable tbody tr:nth-child(even) {
                background: #fafcfc
              }

              #reportTable tfoot td {
                font-weight: 700;
                background: #f1f5f6;
                border-top: 2px solid #cbd5e1
              }

              @media print {
                @page {
                  size: A4 landscape;
                  margin: 12mm
                }

                body {
                  background: #fff !important;
                  color: #111 !important;
                  font-size: 11px !important;
                  -webkit-print-color-adjust: exact;
                  print-color-adjust: exact
                }

                .sidebar,
                .no-print,
                #toast-box {
                  display: none !important
                }

                .admin-wrap {
                  display: block !important
                }

                .admin-main {
                  padding: 0 !important;
                  margin: 0 !important;
                  width: 100% !important
                }

                .report-doc-header {
                  border-radius: 6px;
                  padding: 12px 16px;
                  margin-bottom: 10px;
                  break-inside: avoid
                }

                .card {
                  border: 1px solid #d1d5db !important;
                  border-radius: 6px !important;
                  padding: 12px 14px !important;
                  margin-bottom: 10px !important;
                  box-shadow: none !important
                }

                .print-keep {
                  break-inside: avoid;
                  page-break-inside: avoid
                }

                .grid.g3,
                .grid.g4 {
                  display: grid !important;
                  gap: 8px !important;
                  margin: 0 0 10px !important
                }

                .grid.g3 {
                  grid-template-columns: repeat(3, 1fr) !important
                }

                .grid.g4 {
                  grid-template-columns: repeat(4, 1fr) !important
                }

                .stat {
                  padding: 8px 10px !important;
                  border-radius: 6px !important;
                  background: #f7f9f9 !important
                }

                .stat b {
                  font-size: 18px !important
                }

                .bars {
                  height: 110px !important;
                  margin-top: 16px !important
                }

                .table-wrap {
                  overflow: visible !important
                }

                table {
                  font-size: 10px !important;
                  border: 1px solid #cbd5e1 !important
                }

                th,
                td {
                  border: 1px solid #e2e8f0 !important;
                  padding: 5px 6px !important
                }

                thead {
                  display: table-header-group
                }

                tfoot {
                  display: table-row-group
                }

                tr {
                  break-inside: avoid;
                  page-break-inside: avoid
                }

                .report-print-footer {
                  display: flex;
                  justify-content: space-between;
                  margin-top: 12px;
                  padding-top: 6px;
                  border-top: 1px solid #cbd5e1;
                  font-size: 10px;
                  color: #6b7280
                }
              }
            </style>

            <div class="toolbar no-print" style="margin-bottom:12px">
              <a class="btn ghost sm" href="${ctx}/admin/GenerateReportForm.jsp">&larr; New Report</a>
              <div class="grow"></div>
              <button type="button" class="btn acc" onclick="downloadPdf()">Download / Print PDF</button>
            </div>

            <div class="report-doc-header">
              <div>
                <div class="org">Tok'Ba Campsite &middot; Management Analytics</div>
                <h1>
                  <c:out value="${reportLabel}" />
                </h1>
                <p class="muted" style="margin:0">Official administrative summary generated from Tok'Ba Campsite
                  records.</p>
              </div>
              <div class="report-meta">
                <span>Reporting Period</span><b>${periodText}</b>
                <span>Total Records</span><b>${empty total ? 0 : total}</b>
                <span>Generated On</span><b id="genTimestamp"></b>
              </div>
            </div>

            <c:choose>
              <c:when test="${isDispute}">
                <div class="grid g4 print-keep" style="margin:0 0 16px">
                  <div class="stat"><span class="muted">Total Complaints</span><b>${empty total ? 0 :
                      total}</b><small>In selected period</small></div>
                  <div class="stat highlight"><span class="muted">Resolved</span><b>${empty confirmed ? 0 :
                      confirmed}</b><small>Resolution rate: ${empty resolutionRate ? '0.0' : resolutionRate}%</small>
                  </div>
                  <div class="stat"><span class="muted">Pending</span><b>${empty pending ? 0 :
                      pending}</b><small>Awaiting action</small></div>
                  <div class="stat"><span class="muted">High Urgency</span><b>${empty highUrgency ? 0 :
                      highUrgency}</b><small>Medium: ${empty mediumUrgency ? 0 : mediumUrgency} &middot; Low: ${empty
                      lowUrgency ? 0 : lowUrgency}</small></div>
                </div>

                <div class="grid g2 print-keep" style="margin-bottom:16px">
                  <section class="card" style="margin:0">
                    <h3>Complaints by Status</h3>
                    <div class="bars" style="margin-top:20px">
                      <div style="height:100%"><span>${empty total ? 0 : total}</span></div>
                      <div class="bar-ok" style="height:${confirmed / max * 100}%"><span>${empty confirmed ? 0 :
                          confirmed}</span></div>
                      <div class="bar-warn" style="height:${pending / max * 100}%"><span>${empty pending ? 0 :
                          pending}</span></div>
                    </div>
                    <div class="bar-labels"><span>Total</span><span>Resolved</span><span>Pending</span></div>
                  </section>
                  <section class="card" style="margin:0">
                    <h3>Breakdown by Category &amp; Zone</h3>
                    <div class="table-wrap">
                      <table>
                        <thead>
                          <tr>
                            <th>Category</th>
                            <th class="num">Cases</th>
                          </tr>
                        </thead>
                        <tbody>
                          <c:forEach var="entry" items="${categoryBreakdown}">
                            <tr>
                              <td>
                                <c:out value="${entry.key}" />
                              </td>
                              <td class="num">${entry.value}</td>
                            </tr>
                          </c:forEach>
                          <c:if test="${empty categoryBreakdown}">
                            <tr>
                              <td colspan="2" class="muted">No category data.</td>
                            </tr>
                          </c:if>
                        </tbody>
                      </table>
                    </div>
                    <div class="table-wrap" style="margin-top:10px">
                      <table>
                        <thead>
                          <tr>
                            <th>Location Zone</th>
                            <th class="num">Cases</th>
                          </tr>
                        </thead>
                        <tbody>
                          <c:forEach var="entry" items="${zoneBreakdown}">
                            <tr>
                              <td>
                                <c:out value="${entry.key}" />
                              </td>
                              <td class="num">${entry.value}</td>
                            </tr>
                          </c:forEach>
                          <c:if test="${empty zoneBreakdown}">
                            <tr>
                              <td colspan="2" class="muted">No zone data.</td>
                            </tr>
                          </c:if>
                        </tbody>
                      </table>
                    </div>
                  </section>
                </div>
              </c:when>

              <c:otherwise>
                <div class="grid g4 print-keep" style="margin:0 0 16px">
                  <div class="stat"><span class="muted">Total Records</span><b>${empty total ? 0 :
                      total}</b><small>Confirmation rate: ${empty confirmationRate ? '0.0' : confirmationRate}%</small>
                  </div>
                  <div class="stat"><span class="muted">Confirmed Bookings</span><b>${empty confirmed ? 0 :
                      confirmed}</b><small>Confirmed &amp; Paid: ${empty confirmedPaidCount ? 0 :
                      confirmedPaidCount}</small></div>
                  <div class="stat"><span class="muted">Pending / Rejected</span><b>${empty pending ? 0 : pending} /
                      ${empty rejected ? 0 : rejected}</b><small>Pending value: RM ${empty pendingValue ? '0.00' :
                      pendingValue}</small></div>
                  <div class="stat highlight"><span class="muted">Confirmed Revenue</span><b>RM ${empty revenue ? '0.00'
                      : revenue}</b><small>Confirmed reservation &amp; payment only</small></div>
                </div>

                <section class="card print-keep">
                  <h3>Financial &amp; Operational Summary</h3>
                  <div class="info-grid" style="margin-top:10px">
                    <div class="info-item"><span>Amount Collected (Paid)</span><b>RM ${empty amountCollected ? '0.00' :
                        amountCollected}</b></div>
                    <div class="info-item"><span>Outstanding Balance</span><b>RM ${empty outstandingBalance ? '0.00' :
                        outstandingBalance}</b></div>
                    <div class="info-item"><span>Avg. Confirmed Booking</span><b>RM ${empty avgBookingValue ? '0.00' :
                        avgBookingValue}</b></div>
                    <div class="info-item"><span>Total Guests (Confirmed)</span><b>${empty totalGuests ? 0 :
                        totalGuests} pax</b></div>
                    <div class="info-item"><span>Total Nights (Confirmed)</span><b>${empty totalNights ? 0 :
                        totalNights} night(s)</b></div>
                    <div class="info-item"><span>Payment Tier (Confirmed)</span><b>${empty fullPaymentCount ? 0 :
                        fullPaymentCount} Full / ${empty depositPaymentCount ? 0 : depositPaymentCount} Deposit</b>
                    </div>
                  </div>
                  <p class="rev-note">* Revenue, collected amount, and averages strictly include bookings where
                    <b>both</b> Reservation Status is <b>Confirmed</b> and Payment Status is <b>Confirmed / Paid</b>.
                  </p>
                </section>

                <div class="grid g2 print-keep" style="margin-bottom:16px">
                  <section class="card" style="margin:0">
                    <h3>Bookings by Status</h3>
                    <div class="bars" style="margin-top:20px">
                      <div style="height:100%"><span>${empty total ? 0 : total}</span></div>
                      <div class="bar-ok" style="height:${confirmed / max * 100}%"><span>${empty confirmed ? 0 :
                          confirmed}</span></div>
                      <div class="bar-warn" style="height:${pending / max * 100}%"><span>${empty pending ? 0 :
                          pending}</span></div>
                      <div class="bar-err" style="height:${rejected / max * 100}%"><span>${empty rejected ? 0 :
                          rejected}</span></div>
                    </div>
                    <div class="bar-labels">
                      <span>Total</span><span>Confirmed</span><span>Pending</span><span>Rejected</span></div>
                  </section>

                  <section class="card" style="margin:0">
                    <h3>Accommodation / Plot Performance</h3>
                    <div class="table-wrap">
                      <table>
                        <thead>
                          <tr>
                            <th>Plot / Hall</th>
                            <th class="num">Bookings</th>
                            <th class="num">Confirmed Revenue (RM)</th>
                          </tr>
                        </thead>
                        <tbody>
                          <c:forEach var="entry" items="${plotStats}">
                            <tr>
                              <td>
                                <c:out value="${entry.key}" />
                              </td>
                              <td class="num">
                                <fmt:formatNumber value="${entry.value[0]}" maxFractionDigits="0" />
                              </td>
                              <td class="num">
                                <fmt:formatNumber value="${entry.value[1]}" minFractionDigits="2"
                                  maxFractionDigits="2" />
                              </td>
                            </tr>
                          </c:forEach>
                          <c:if test="${empty plotStats}">
                            <tr>
                              <td colspan="3" class="muted">No plot bookings in this date range.</td>
                            </tr>
                          </c:if>
                        </tbody>
                      </table>
                    </div>
                  </section>
                </div>
              </c:otherwise>
            </c:choose>

            <section class="card">
              <h3>Detailed Records</h3>
              <div class="table-wrap">
                <c:choose>
                  <c:when test="${isDispute}">
                    <table id="reportTable">
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Category</th>
                          <th>Zone</th>
                          <th>Incident Date</th>
                          <th>Urgency</th>
                          <th>Status</th>
                          <th>Description</th>
                          <th>Admin Response</th>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="cp" items="${disputeRows}">
                          <tr>
                            <td>#${cp.id}</td>
                            <td>
                              <c:out value="${cp.category}" />
                            </td>
                            <td>
                              <c:out value="${cp.zone}" />
                            </td>
                            <td style="white-space:nowrap">${dt:fmt(cp.date)}</td>
                            <td><span class="badge ${cp.urgency.toLowerCase()}">${cp.urgency}</span></td>
                            <td><span class="badge ${cp.status.toLowerCase()}">${cp.status}</span></td>
                            <td>
                              <c:out value="${cp.description}" />
                            </td>
                            <td>
                              <c:out value="${empty cp.response ? '-' : cp.response}" />
                            </td>
                          </tr>
                        </c:forEach>
                        <c:if test="${empty disputeRows}">
                          <tr>
                            <td colspan="8" class="muted">No complaints in this date range.</td>
                          </tr>
                        </c:if>
                      </tbody>
                      <tfoot>
                        <tr>
                          <td colspan="5">Summary (${empty total ? 0 : total} complaint record(s) &middot; ${empty
                            resolutionRate ? '0.0' : resolutionRate}% resolved)</td>
                          <td colspan="3" class="num">Resolved: ${empty confirmed ? 0 : confirmed} &middot; Pending:
                            ${empty pending ? 0 : pending}</td>
                        </tr>
                      </tfoot>
                    </table>
                  </c:when>
                  <c:otherwise>
                    <table id="reportTable">
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Customer</th>
                          <th>Plots</th>
                          <th>Check-In</th>
                          <th>Check-Out</th>
                          <th class="num">Nights</th>
                          <th class="num">Pax</th>
                          <th>Payment</th>
                          <th>Booking Status</th>
                          <th class="num">Total (RM)</th>
                          <th class="num">Paid (RM)</th>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="r" items="${rows}">
                          <tr>
                            <td>#${r.bookingId}</td>
                            <td>
                              <b>
                                <c:out value="${r.customerName}" />
                              </b>
                              <c:if test="${not empty r.phone}"><br><span class="muted">
                                  <c:out value="${r.phone}" />
                                </span></c:if>
                            </td>
                            <td>
                              <c:out value="${r.plots}" />
                            </td>
                            <td style="white-space:nowrap">${dt:fmt(r.checkIn)}</td>
                            <td style="white-space:nowrap">${dt:fmt(r.checkOut)}</td>
                            <td class="num">${r.days}</td>
                            <td class="num">${r.totalPax}</td>
                            <td>
                              ${r.paymentTier == 'deposit' ? 'Deposit' : 'Full'}<br>
                              <span
                                class="badge ${r.paymentStatus.toLowerCase() == 'paid' || r.paymentStatus.toLowerCase() == 'confirmed' ? 'confirmed' : (r.paymentStatus.toLowerCase() == 'rejected' ? 'rejected' : 'pending')}">${r.paymentStatus}</span>
                            </td>
                            <td><span class="badge ${r.status.toLowerCase()}">${r.status}</span></td>
                            <td class="num">
                              <fmt:formatNumber value="${r.pricingTotal}" minFractionDigits="2" maxFractionDigits="2" />
                            </td>
                            <td class="num">
                              <fmt:formatNumber value="${r.amountPaidNumeric}" minFractionDigits="2"
                                maxFractionDigits="2" />
                            </td>
                          </tr>
                        </c:forEach>
                        <c:if test="${empty rows}">
                          <tr>
                            <td colspan="11" class="muted">No data in this date range.</td>
                          </tr>
                        </c:if>
                      </tbody>
                      <tfoot>
                        <tr>
                          <td colspan="9">Total Confirmed Revenue (${empty confirmedPaidCount ? 0 : confirmedPaidCount}
                            confirmed &amp; paid / ${empty total ? 0 : total} total record(s))</td>
                          <td class="num">RM ${empty revenue ? '0.00' : revenue}</td>
                          <td class="num">RM ${empty amountCollected ? '0.00' : amountCollected}</td>
                        </tr>
                      </tfoot>
                    </table>
                  </c:otherwise>
                </c:choose>
              </div>
              <div class="btn-row no-print">
                <a class="btn ghost" href="${ctx}/admin/GenerateReportForm.jsp">&larr; New Report</a>
                <button type="button" class="btn acc" onclick="downloadPdf()">Download PDF</button>
              </div>
            </section>

            <div class="report-print-footer">
              <span>Tok'Ba Campsite Management System</span>
              <span>Period: ${periodText}</span>
            </div>
            <script>
              (function () {
                var d = new Date();
                var dd = String(d.getDate()).padStart(2, '0');
                var mm = String(d.getMonth() + 1).padStart(2, '0');
                var yyyy = d.getFullYear();
                var el = document.getElementById('genTimestamp');
                if (el) el.textContent = dd + '-' + mm + '-' + yyyy + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
              })();
              function downloadPdf() {
                window.print();
              }
            </script>
            <%@ include file="/includes/adminFooter.jsp" %>