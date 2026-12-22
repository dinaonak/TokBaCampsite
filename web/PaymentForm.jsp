<%-- UCD104 Make Payment – Customer Reached after ReservationServlet saves a draft booking and forwards here with:
  booking : bean (bookingId, amountDue, ...) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%-- LOGIN CHECK DISABLED for preview: <c:if test="${empty sessionScope.user}">
        <c:redirect url="/LoginForm.jsp" />
        </c:if> --%>
        <c:set var="pageTitle" value="Payment Receipt" />
        <c:set var="active" value="Reservation" />
        <%@ include file="/includes/header.jsp" %>

          <div class="card narrow" style="max-width:560px">
            <h2>PAYMENT RECEIPT</h2>
            <c:choose>
              <c:when test="${not empty booking}">
                <p class="muted"><b>Bank Transfer Details</b> – Please transfer the exact amount below to our bank
                  account.</p>
                <p class="muted">Booking ID: <b>
                    <c:out value="${booking.bookingId}" />
                  </b></p>

                <!-- Step 1.1–1.4: bank details -->
                <img src="${ctx}/images/qr.png.jpeg" alt="Payment QR Code"
                  style="display:block;width:130px;margin:14px auto">
                <div class="summary">
                  <p><span>Bank Partner</span><b>MAYBANK</b></p>
                  <p><span>Account Name</span><b id="accName">FNI GLOBAL EMPIRE</b></p>
                  <p><span>Account No</span><b id="accNo">562076518418</b></p>
                  <p><span>Fee</span><b id="targetValue">RM
                      <c:out value="${booking.amountDue}" />
                    </b></p>
                </div>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="copyAcc()">Copy Details</button>
                  <a class="btn ghost" href="${ctx}/DownloadSummaryServlet?bookingId=${booking.bookingId}">Download
                    Reservation Summary</a>
                </div>

                <!-- Step 1.5–1.9: upload slip -->
                <form id="paymentForm" action="${ctx}/PaymentServlet" method="post" enctype="multipart/form-data"
                  onsubmit="return validatePayment()">
                  <input type="hidden" name="bookingId" value="${booking.bookingId}">
                  <label>Upload Payment Receipt <span class="req">*</span></label>
                  <label class="file-drop" for="receipt">
                    <span id="receiptName">Upload Receipt</span>
                    <input type="file" id="receipt" name="receipt" accept=".jpg,.jpeg,.png,.pdf"
                      onchange="showFileName(this,'receiptName')">
                  </label>
                  <p class="hint">You can upload JPEG, PNG, or PDF files under 5MB.</p>
                  <button type="submit" class="btn acc block">Submit</button>
                </form>
              </c:when>
              <c:otherwise>
                <p class="muted">Booking record not found. Please start a reservation or select a booking from your
                  history.</p>
                <div class="btn-row">
                  <a class="btn acc" href="${ctx}/ReservationForm.jsp">Make a Reservation</a>
                  <a class="btn ghost" href="${ctx}/ViewHistoryForm.jsp">My Bookings</a>
                </div>
              </c:otherwise>
            </c:choose>
          </div>

          <!-- Step 1.21: Terms and conditions (text from index.html #modalTermsConditionsWrapper) -->
          <div class="modal" id="termsModal">
            <div class="box wide">
              <h3>Terms &amp; Conditions</h3>
              <p><b>Tok'Ba Campsite Ulu Tamu, Batang Kali, Selangor</b></p>
              <p class="muted"><em>"Nature truly is a wonderful sanctuary where we can find healing and
                  rejuvenation."</em></p>
              <h4>KOMPONEN</h4>
              <ul>
                <li>Pilihan 1 - Menawarkan perkhidmatan tapak perkhemahan</li>
                <li>Keluasan: +- 20 Tapak dalam satu masa</li>
              </ul>
              <h4>HARGA KHEMAH (Standard Size - 1 Tapak / 1 Tent)</h4>
              <ul>
                <li>RM 65 (2 Hari 1 Malam)</li>
                <li>RM 130 (3 Hari 2 Malam)</li>
                <li>Deposit Sampah: RM 10/tent</li>
                <li>1 Tent, 1 Car (Add-on RM 5 for another car)</li>
              </ul>
              <h4>HARGA MINI DEWAN (Bermalam / Picnic)</h4>
              <ul>
                <li>RM 90</li>
                <li>RM 90 (Untuk 3 kereta) (Picnic)</li>
                <li>Deposit Sampah: RM 10/tent</li>
              </ul>
              <p><b>Services Note:</b> Fi kelestarian dikenakan pada setiap pengunjung dengan kadar RM 3 per malam bagi
                setiap booking yang dibuat. Sekian untuk makluman.</p>
              <h4>FACILITIES</h4>
              <ul>
                <li>Sungai mesra kanak-kanak</li>
                <li>Tandas bersih dan disediakan mengikut tempat</li>
                <li>Surau &amp; Singki</li>
                <li>Jalan bertar dan mudah access</li>
                <li>Bekalan air dari Syabas</li>
                <li>Elektrik 24 hour - (Kegunaan basic camping shj seperti cas handphone and kipas. Perlu bawa extension
                  20 meter ke atas)</li>
                <li>Liputan rangkaian internet (Celcom, Maxis, Digi, Unifi)</li>
              </ul>
              <h4>WAKTU (Check-in / Check-out)</h4>
              <p>Check in : <b>9:00 AM</b><br>Check out : <b>3:00 PM</b><br><span class="muted">Late check out will be
                  charged.</span></p>
              <div class="btn-row">
                <button type="button" class="btn ghost" onclick="closeModal('termsModal')">Cancel</button>
                <button type="button" class="btn acc" onclick="agreeAndCheckout()">I Agree &amp; Checkout</button>
              </div>
            </div>
          </div>
          <!-- Step 1.22–1.23: Booking completed (shown when servlet sets success=bookingCompleted) -->
          <div class="modal ${param.status == 'completed' ? 'open' : ''}" id="doneModal">
            <div class="box" style="text-align:center">
              <div class="alert ok">Booking Completed!</div>
              <p>Your reservation has been successfully secured and submitted.</p>
              <a class="btn block" href="${ctx}/ViewHistoryForm.jsp">View History</a>
            </div>
          </div>

          <div id="bk" hidden data-id="${booking.bookingId}" data-in="${booking.checkIn}" data-out="${booking.checkOut}"
            data-plots="<c:out value='${booking.plots}'/>"></div>

          <script>
            var agreed = false;

            function copyAcc() {
              var bkEl = document.getElementById('bk');
              var b = bkEl ? bkEl.dataset : {};
              var accNameEl = document.getElementById('accName');
              var accNoEl = document.getElementById('accNo');
              var targetEl = document.getElementById('targetValue');
              var t = 'Booking ID: ' + (b.id || '-') +
                '\nCheck-In: ' + (b.in ? formatDateDMY(b.in) : '-') +
                '\nCheck-Out: ' + (b.out ? formatDateDMY(b.out) : '-') +
                '\nPlots: ' + (b.plots || '-') +
                '\nBank: MAYBANK' +
                '\nAccount Name: ' + (accNameEl ? accNameEl.textContent : 'FNI GLOBAL EMPIRE') +
                '\nAccount No: ' + (accNoEl ? accNoEl.textContent : '562076518418') +
                '\nAmount: ' + (targetEl ? targetEl.textContent : 'RM 0.00');
              if (navigator.clipboard && window.isSecureContext) {
                navigator.clipboard.writeText(t).then(function () {
                  toast('Booking details copied.', 'ok');
                }).catch(function () {
                  fallbackCopy(t);
                });
              } else {
                fallbackCopy(t);
              }
            }

            function fallbackCopy(text) {
              var ta = document.createElement('textarea');
              ta.value = text;
              ta.setAttribute('readonly', '');
              ta.style.position = 'fixed';
              ta.style.left = '-9999px';
              ta.style.top = '0';
              document.body.appendChild(ta);
              ta.focus();
              ta.select();
              ta.setSelectionRange(0, ta.value.length);
              var ok = false;
              try { ok = document.execCommand('copy'); } catch (e) { }
              document.body.removeChild(ta);
              if (ok) {
                toast('Booking details copied.', 'ok');
              } else {
                toast('Unable to copy automatically. Please copy Account No: 562076518418', 'err');
              }
            }

            function validatePayment() {
              var f = document.getElementById('receipt').files[0];
              if (!f) { toast('Please upload your payment receipt before submitting.'); return false; }  // E2
              if (f.size > 5 * 1024 * 1024) { toast('File must be under 5MB.'); return false; }
              if (!/\.(jpe?g|png|pdf)$/i.test(f.name)) { toast('Only JPEG, PNG or PDF files are allowed.'); return false; }
              if (!agreed) { openModal('termsModal'); return false; }
              return true;
            }
            function agreeAndCheckout() {
              agreed = true;
              closeModal('termsModal');
              document.getElementById('paymentForm').submit();
            }
          </script>
          <%@ include file="/includes/footer.jsp" %>