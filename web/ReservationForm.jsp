<%-- Boundary: ReservationForm (ReservationHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
  String todayIso = java.time.LocalDate.now().toString();
  String tomorrowIso = java.time.LocalDate.now().plusDays(1).toString();
  if (request.getAttribute("plots") == null) {
    request.setAttribute("plots", new dao.AccommodationDA().findAllAvailable(request.getParameter("checkIn"), request.getParameter("checkOut")));
  }
  if (request.getAttribute("utilities") == null) {
    request.setAttribute("utilities", new dao.UtilityDA().findAllAvailable());
  }
%>
<c:set var="pageTitle" value="Book an Accommodation"/>
<c:set var="active" value="Reservation"/>
<%@ include file="/includes/header.jsp" %>
<style>
  .map-board{position:relative;width:100%;border:1.5px solid #9aa0a6;border-radius:12px;overflow:visible;background:#f5e4c3}
  .map-board img.map-img{display:block;width:100%;height:auto;border-radius:10px;user-select:none;-webkit-user-drag:none}
  .map-pin{position:absolute;transform:translate(-50%,-50%);margin:0;z-index:2}
  .map-pin:hover{z-index:5}
  .map-pin input{display:none}
  .map-pin span{display:inline-flex;align-items:center;justify-content:center;min-width:34px;padding:3px 9px;border-radius:6px;border:1.5px solid #16a34a;background:#fff;color:#166534;font-size:12px;font-weight:800;cursor:pointer;box-shadow:0 2px 5px rgba(0,0,0,.18);white-space:nowrap;transition:transform .12s,background .12s}
  .map-pin span:hover{transform:scale(1.08)}
  .map-pin input:checked+span{background:#d4a017;border-color:#92400e;color:#fff}
  .map-pin input:disabled+span{background:#fee2e2;border-color:#dc2626;color:#b91c1c;cursor:not-allowed}
  .map-pin input:disabled+span::before{content:"× "}
  .plot-popup{
    position:absolute;z-index:30;width:255px;background:#fff;border:1.5px solid #1f6f78;
    border-radius:12px;box-shadow:0 12px 28px rgba(0,0,0,.22);overflow:hidden;
    pointer-events:none;display:none;text-align:left
  }
  .plot-popup.show{display:block}
  .plot-popup img{display:block;width:100%;height:124px;object-fit:cover;background:#eef6f7;border-bottom:1px solid #e5e7eb}
  .plot-popup .pop-body{padding:10px 12px;font-size:12.5px;line-height:1.45}
  .plot-popup .pop-head{display:flex;align-items:center;justify-content:space-between;gap:6px;margin-bottom:6px}
  .plot-popup .pop-title{font-size:14px;font-weight:800;color:#111827}
  .plot-popup .pop-meta{display:grid;grid-template-columns:auto 1fr;gap:3px 10px;color:#374151}
  .plot-popup .pop-meta span{color:#6b7280}
  .plot-popup .pop-meta b{text-align:right;color:#111827}
  .map-legend{display:flex;gap:18px;justify-content:center;align-items:center;margin-top:10px;font-size:13px;color:#6b7280;font-weight:600}
  .map-legend i{display:inline-flex;align-items:center;justify-content:center;width:18px;height:14px;border-radius:4px;vertical-align:middle;margin-right:6px;font-style:normal;font-size:10px;font-weight:800}
  .map-legend .leg-avail{background:#fff;border:1.5px solid #16a34a}
  .map-legend .leg-sel{background:#d4a017;border:1.5px solid #92400e}
  .map-legend .leg-book{background:#fee2e2;border:1.5px solid #dc2626;color:#b91c1c}
</style>
<c:set var="u" value="${sessionScope.user}"/>
<div class="page">
  <h2>Book an Accommodation</h2>
  <p class="muted">Please complete your booking within 10 minutes. <b id="timer">10:00</b></p>
  <form id="reservationForm" action="${ctx}/ReservationServlet" method="post" onsubmit="return validateReservation()">

    <!-- 1. SELECT DATES AND GUESTS -->
    <section class="card">
      <h3>1. SELECT DATES AND GUESTS</h3>
      <div class="grid g2">
        <div><label for="checkIn">Check-In Arrival <span class="req">*</span></label>
          <input type="date" id="checkIn" name="checkIn" min="<%= todayIso %>" value="<c:out value='${param.checkIn}'/>" onchange="onStayDatesChange()"></div>
        <div><label for="checkOut">Check-Out Departure <span class="req">*</span></label>
          <input type="date" id="checkOut" name="checkOut" min="<%= tomorrowIso %>" value="<c:out value='${param.checkOut}'/>" onchange="onStayDatesChange()"></div>
        <div><label for="adults">Adults <span class="req">*</span></label>
         <!-- <input type="number" id="adults" name="adults" min="1" max="20" value="2" onchange="calcTotals()"></div> -->
         <input type="number" id="adults" name="adults" min="1" max="20" value="<c:out value='${empty param.adults ? 2 : param.adults}'/>" onchange="calcTotals()"></div>
        <div><label for="kids">Kids <span class="req">*</span></label>
          <!--<input type="number" id="kids" name="kids" min="0" max="20" value="0" onchange="calcTotals()"></div> -->
          <input type="number" id="kids" name="kids" min="0" max="20" value="<c:out value='${empty param.kids ? 0 : param.kids}'/>" onchange="calcTotals()"></div>
      </div>
    </section>

    <div class="grid g2" style="grid-template-columns:1.35fr 1fr;align-items:start">
      <div>
        <!-- 2. SELECT PLOT ON THE MAP -->
        <section class="card">
          <h3>2. SELECT PLOT ON THE MAP</h3>
          <p class="muted">Hover over any plot or hall box to preview its size, capacity, and illustration. Click a green box to select; red boxes with &times; are already booked.</p>
          <div class="map-board" id="mapBoard">
            <img class="map-img" src="${ctx}/images/campsite-map.jpg" alt="Tok'Ba Campsite Map">
            <c:forEach var="p" items="${plots}">
              <label class="map-pin"
                     style="left:${p.mapXPosition}%;top:${p.mapYPosition}%"
                     data-x="${p.mapXPosition}"
                     data-y="${p.mapYPosition}"
                     data-name="<c:out value='${p.name}'/>"
                     data-type="<c:out value='${p.type}'/>"
                     data-cap="${p.capacity}"
                     data-size="<c:out value='${p.plotSize}'/>"
                     data-price="${p.price}"
                     data-booked="${p.booked}"
                     data-img="${ctx}/${p.illustrationPath}">
                <input type="checkbox" name="plotIds" value="${p.id}"
                      data-name="${p.name}" data-price="${p.price}" data-cap="${p.capacity}"
                      onchange="calcTotals()" ${p.booked ? 'disabled' : ''}>
                <span><c:out value="${p.name}"/></span>
              </label>
            </c:forEach>
            <div class="plot-popup" id="plotPopup" aria-hidden="true">
              <img id="popImg" src="" alt="Plot illustration">
              <div class="pop-body">
                <div class="pop-head">
                  <span class="pop-title" id="popTitle"></span>
                  <span class="badge" id="popStatus"></span>
                </div>
                <div class="pop-meta">
                  <span>Category</span><b id="popType"></b>
                  <span>Capacity</span><b id="popCap"></b>
                  <span id="popSizeLabel">Plot Size</span><b id="popSize"></b>
                  <span>Rate</span><b id="popPrice"></b>
                </div>
              </div>
            </div>
          </div>
          <div class="map-legend">
            <span><i class="leg-avail"></i>Available</span>
            <span><i class="leg-sel"></i>Selected</span>
            <span><i class="leg-book">&times;</i>Booked</span>
          </div>
          <c:if test="${empty plots}">
            <p class="muted" style="margin-top:8px">No plots available. Please try different dates.</p>
          </c:if>
        </section>

        <!-- 3. SELECT ADD-ONS -->
        <section class="card">
          <h3>3. SELECT ADD-ONS</h3>
          <c:forEach var="ut" items="${utilities}">
            <div class="addon-box">
              <div class="addon-head">
                <label>
                  <input type="checkbox" name="utilCheck_${ut.id}" id="utilCheck_${ut.id}" value="true"
                         onchange="toggleAddon(${ut.id})">
                  <span><c:out value="${ut.name}"/></span>
                </label>
                <b>+RM ${ut.fee}</b>
              </div>
              <c:if test="${not empty ut.notes}">
                <p class="hint" style="margin:4px 0 0"><c:out value="${ut.notes}"/></p>
              </c:if>
              <div class="addon-fields" id="addonFields_${ut.id}" style="display:none">
                <label for="utilQty_${ut.id}">Quantity (max ${ut.maxQuantity})</label>
                <select id="utilQty_${ut.id}" name="utilQty_${ut.id}" class="util"
                        data-id="${ut.id}" data-fee="${ut.fee}" onchange="calcTotals()">
                  <c:forEach begin="1" end="${ut.maxQuantity}" var="q">
                    <option value="${q}">${q}</option>
                  </c:forEach>
                </select>
                <div class="grid g2" style="margin-top:6px">
                  <div>
                    <label for="utilStart_${ut.id}">Start date of use</label>
                    <input type="date" id="utilStart_${ut.id}" name="utilStart_${ut.id}" onchange="calcTotals()">
                  </div>
                  <div>
                    <label for="utilEnd_${ut.id}">End date of use</label>
                    <input type="date" id="utilEnd_${ut.id}" name="utilEnd_${ut.id}" onchange="calcTotals()">
                  </div>
                </div>
              </div>
            </div>
          </c:forEach>
          <c:if test="${empty utilities}"><p class="muted">No add-ons available.</p></c:if>
        </section>

        <!-- 4. YOUR DETAILS -->
        <section class="card">
          <h3>4. YOUR DETAILS</h3>
          <div class="grid g2">
            <div><label for="fullName">Full Name <span class="req">*</span></label>
              <input type="text" id="fullName" name="fullName" value="<c:out value='${not empty u.fullName ? u.fullName : param.fullName}'/>" placeholder="e.g. Aina Sofea" ${not empty u and not empty u.fullName ? 'readonly' : ''}></div>
            <div><label for="email">Email Address <span class="req">*</span></label>
              <input type="email" id="email" name="email" value="<c:out value='${not empty u.email ? u.email : param.email}'/>" placeholder="aina@email.com" ${not empty u and not empty u.email ? 'readonly' : ''}></div>
            <div><label for="phone">Contact Phone Number <span class="req">*</span></label>
              <input type="text" id="phone" name="phone" value="<c:out value='${not empty u.phone ? u.phone : param.phone}'/>" placeholder="013-5557788" ${not empty u and not empty u.phone ? 'readonly' : ''}></div>
            <div><label for="idNo">ID/Passport Number <span class="req">*</span></label>
              <input type="text" id="idNo" name="idNo" value="<c:out value='${not empty u.idNo ? u.idNo : param.idNo}'/>" placeholder="990101105555" ${not empty u and not empty u.idNo ? 'readonly' : ''}></div>
            <div><label for="fbAddress">FB Address <span class="req">*</span></label>
              <input type="text" id="fbAddress" name="fbAddress" value="<c:out value='${param.fbAddress}'/>" placeholder="aina.sofea"></div>
            <!--<div><label for="tentType">Type of Tent <span class="req">*</span></label>
              <input type="text" id="tentType" name="tentType" placeholder="Dome"></div>
            <div><label for="numTents">No. of Tents <span class="req">*</span></label>
              <input type="number" id="numTents" name="numTents" min="1" max="10" value="1"></div> -->
            <div><label for="carReg">Car Reg No <span class="req">*</span></label>
              <input type="text" id="carReg" name="carReg" value="<c:out value='${param.carReg}'/>" placeholder="PFF 1234"></div>
          </div>
          <c:choose>
            <c:when test="${not empty u}">
              <p class="hint">Contact details are auto-filled from your profile. <a href="${ctx}/ProfileForm.jsp">Update Profile</a></p>
            </c:when>
            <c:otherwise>
              <p class="hint">You are browsing as a guest. <a href="${ctx}/ReservationServlet?requireLogin=1">Sign in</a> to auto-fill your details and complete your booking.</p>
            </c:otherwise>
          </c:choose>
        </section>
      </div>

      <!-- Booking Summary -->
      <section class="card" style="position:sticky;top:76px">
        <h3>Booking Invoice</h3>
        <div class="summary">
          <p><span>Selected Plots:</span><b id="sumPlots">None</b></p>
          <p><span>Base Price:</span><b id="sumBase">RM 0.00</b></p>
          <p><span>Duration:</span><b id="sumDays">0 Nights</b></p>
          <p><span>Add-ons Price:</span><b id="sumUtil">RM 0.00</b></p>
          <hr>
          <p><span>Total Price:</span><b id="sumTotal">RM 0.00</b></p>
        </div>

        <h4>Payment Options</h4>
        <div class="grid g2">
          <label class="check ticket"><input type="radio" name="paymentTier" value="full" checked onchange="calcTotals()">
            <span><b>Pay Full Amount</b><br><span class="muted">Pay the entire cost now</span></span></label>
          <label class="check ticket"><input type="radio" name="paymentTier" value="deposit" onchange="calcTotals()">
            <span><b>Pay Deposit Only</b><br><span class="muted">Pay 50% now to secure your booking</span></span></label>
        </div>

        <div class="summary">
          <p><span>Amount to Pay Now</span><b id="sumDue">RM 0.00</b></p>
        </div>
        <input type="hidden" name="totalAmount" id="totalAmount">
        <input type="hidden" name="amountDue" id="amountDue">
        <button type="submit" class="btn acc block">Continue</button>
      </section>
    </div>
  </form>
</div>

<div class="modal" id="signInPromptModal">
  <div class="box">
    <h3>Sign In Required</h3>
    <p>Please sign in to your account before proceeding with your booking.</p>
    <div class="btn-row">
      <button type="button" class="btn ghost" onclick="closeModal('signInPromptModal')">Cancel</button>
      <a class="btn acc" href="${ctx}/ReservationServlet?requireLogin=1">Sign In</a>
    </div>
  </div>
</div>
<script>
function nightsBetween(s1, s2) {
  if (!s1 || !s2) return 0;
  var a = new Date(s1), b = new Date(s2);
  var n = Math.round((b - a) / 86400000);
  return isNaN(n) || n < 0 ? 0 : n;
}
function nights() {
  return nightsBetween(document.getElementById('checkIn').value, document.getElementById('checkOut').value);
}
function localToday() {
  var d = new Date();
  var m = String(d.getMonth() + 1).padStart(2, '0');
  var day = String(d.getDate()).padStart(2, '0');
  return d.getFullYear() + '-' + m + '-' + day;
}
function addDays(isoDate, days) {
  var parts = isoDate.split('-');
  var d = new Date(parseInt(parts[0], 10), parseInt(parts[1], 10) - 1, parseInt(parts[2], 10));
  d.setDate(d.getDate() + days);
  var m = String(d.getMonth() + 1).padStart(2, '0');
  var day = String(d.getDate()).padStart(2, '0');
  return d.getFullYear() + '-' + m + '-' + day;
}
function enforceMinDates() {
  var today = localToday();
  var ciEl = document.getElementById('checkIn');
  var coEl = document.getElementById('checkOut');
  if (ciEl) {
    ciEl.min = today;
    if (ciEl.value && ciEl.value < today) {
      ciEl.value = '';
    }
  }
  var minOut = (ciEl && ciEl.value && ciEl.value >= today) ? addDays(ciEl.value, 1) : addDays(today, 1);
  if (coEl) {
    coEl.min = minOut;
    if (coEl.value && coEl.value < minOut) {
      coEl.value = '';
    }
  }
  document.querySelectorAll('.addon-fields input[type=date]').forEach(function (d) {
    d.min = (ciEl && ciEl.value && ciEl.value >= today) ? ciEl.value : today;
    if (coEl && coEl.value) d.max = coEl.value;
    else d.removeAttribute('max');
  });
  if (typeof syncAllDateDisplays === 'function') syncAllDateDisplays();
}
function onStayDatesChange() {
  enforceMinDates();
  var ci = document.getElementById('checkIn').value;
  var co = document.getElementById('checkOut').value;
  calcTotals();
  var today = localToday();
  var q = new URLSearchParams(location.search);
  if (ci >= today && co > ci && (q.get('checkIn') !== ci || q.get('checkOut') !== co)) {
    location.href = '${ctx}/ReservationForm.jsp?checkIn=' + ci + '&checkOut=' + co
      + '&adults=' + document.getElementById('adults').value
      + '&kids=' + document.getElementById('kids').value;
  }
}
function toggleAddon(id) {
  var cb = document.getElementById('utilCheck_' + id);
  var box = document.getElementById('addonFields_' + id);
  box.style.display = cb.checked ? 'block' : 'none';
  if (cb.checked) {
    var ci = document.getElementById('checkIn').value;
    var co = document.getElementById('checkOut').value;
    var s = document.getElementById('utilStart_' + id);
    var e = document.getElementById('utilEnd_' + id);
    if (!s.value && ci) s.value = ci;
    if (!e.value && co) e.value = co;
    if (typeof syncAllDateDisplays === 'function') syncAllDateDisplays();
  }
  calcTotals();
}
function calcTotals() {
  var plots = [...document.querySelectorAll('input[name=plotIds]:checked')];
  var base = plots.reduce((s, p) => s + parseFloat(p.dataset.price), 0);
  var util = 0;
  document.querySelectorAll('.util').forEach(function (sel) {
    var id = sel.dataset.id;
    var cb = document.getElementById('utilCheck_' + id);
    if (cb && cb.checked) {
      var qty = parseInt(sel.value) || 0;
      var fee = parseFloat(sel.dataset.fee) || 0;
      var sVal = document.getElementById('utilStart_' + id).value;
      var eVal = document.getElementById('utilEnd_' + id).value;
      var useDays = nightsBetween(sVal, eVal);
      if (useDays < 1) useDays = 1;
      util += qty * fee * useDays;
    }
  });
  var n = nights(), total = base * n + util;
  var due = document.querySelector('input[name=paymentTier]:checked').value === 'deposit' ? total / 2 : total;
  document.getElementById('sumPlots').textContent = plots.map(p => p.dataset.name).join(', ') || 'None';
  document.getElementById('sumBase').textContent = 'RM ' + base.toFixed(2);
  document.getElementById('sumDays').textContent = n + (n === 1 ? ' Night' : ' Nights');
  document.getElementById('sumUtil').textContent = 'RM ' + util.toFixed(2);
  document.getElementById('sumTotal').textContent = 'RM ' + total.toFixed(2);
  document.getElementById('sumDue').textContent = 'RM ' + due.toFixed(2);
  document.getElementById('totalAmount').value = total.toFixed(2);
  document.getElementById('amountDue').value = due.toFixed(2);
}
var isLoggedIn = ${not empty u};
function validateReservation() {
  if (!isLoggedIn) {
    toast('Please sign in before proceeding with your booking.');
    openModal('signInPromptModal');
    return false;
  }
  var f = id => document.getElementById(id).value.trim();
  if (!f('checkIn') || !f('checkOut')) { toast('Please select check-in and check-out dates.'); return false; }
  if (nights() < 1) { toast('Check-out must be after check-in.'); return false; }
  if (!(parseInt(f('adults')) >= 1)) { toast('At least 1 adult is required.'); return false; }
  if (!document.querySelector('input[name=plotIds]:checked')) { toast('Please select at least one plot on the map.'); return false; }
  var addonErr = false;
  document.querySelectorAll('.util').forEach(function (sel) {
    var id = sel.dataset.id;
    var cb = document.getElementById('utilCheck_' + id);
    if (cb && cb.checked) {
      var sVal = document.getElementById('utilStart_' + id).value;
      var eVal = document.getElementById('utilEnd_' + id).value;
      if (!sVal || !eVal || sVal > eVal) {
        toast('Please select valid Start date and End date of use for selected add-ons.');
        addonErr = true;
      }
    }
  });
  if (addonErr) return false;
  if (!f('fullName') || !f('email') || !f('phone') || !f('idNo') || !f('fbAddress') || !f('carReg')) {
    toast('Please fill in all required details in Section 4.'); return false;
  }
    if (f('checkIn') < localToday()) { toast('Check-in date cannot be in the past.'); return false; }
    var cap = [...document.querySelectorAll('input[name=plotIds]:checked')].reduce((s, p) => s + Number(p.dataset.cap), 0);
    if (Number(f('adults')) + Number(f('kids')) > cap) { toast('Too many guests for the selected plots.'); return false; }
    return true;
}
(function () {
  var left = 600, el = document.getElementById('timer');
  var t = setInterval(function () {
    left--; el.textContent = Math.floor(left / 60) + ':' + String(left % 60).padStart(2, '0');
    if (left <= 0) { clearInterval(t); toast('Booking session expired. Please start again.'); setTimeout(() => location.reload(), 2000); }
  }, 1000);
})();
(function () {
  var popup = document.getElementById('plotPopup');
  var popImg = document.getElementById('popImg');
  var popTitle = document.getElementById('popTitle');
  var popStatus = document.getElementById('popStatus');
  var popType = document.getElementById('popType');
  var popCap = document.getElementById('popCap');
  var popSizeLabel = document.getElementById('popSizeLabel');
  var popSize = document.getElementById('popSize');
  var popPrice = document.getElementById('popPrice');

  function showPlotPopup(pin) {
    var d = pin.dataset;
    var isHall = (d.type || '').toLowerCase() === 'hall';
    var cb = pin.querySelector('input[type=checkbox]');
    var isBooked = d.booked === 'true';
    var isSelected = cb && cb.checked;

    popImg.src = d.img;
    popImg.alt = (isHall ? 'Hall ' : 'Plot ') + d.name + ' illustration';
    popTitle.textContent = isHall ? d.name : ('Plot ' + d.name);
    popType.textContent = d.type;
    popCap.textContent = 'Max ' + d.cap + ' pax';
    popSizeLabel.textContent = isHall ? 'Hall Size' : 'Plot Size';
    popSize.textContent = d.size;
    popPrice.textContent = 'RM ' + parseFloat(d.price || 0).toFixed(2) + ' / night';

    if (isBooked) {
      popStatus.textContent = 'Booked';
      popStatus.className = 'badge rejected';
    } else if (isSelected) {
      popStatus.textContent = 'Selected';
      popStatus.className = 'badge pending';
    } else {
      popStatus.textContent = 'Available';
      popStatus.className = 'badge active';
    }

    var x = parseFloat(d.x || 50);
    var y = parseFloat(d.y || 50);
    var clampedX = Math.min(Math.max(x, 18), 82);
    popup.style.left = clampedX + '%';
    if (y < 48) {
      popup.style.top = (y + 5) + '%';
      popup.style.transform = 'translateX(-50%)';
    } else {
      popup.style.top = (y - 5) + '%';
      popup.style.transform = 'translate(-50%, -100%)';
    }
    popup.classList.add('show');
    popup.setAttribute('aria-hidden', 'false');
  }

  function hidePlotPopup() {
    popup.classList.remove('show');
    popup.setAttribute('aria-hidden', 'true');
  }

  document.querySelectorAll('.map-pin').forEach(function (pin) {
    pin.addEventListener('mouseenter', function () { showPlotPopup(pin); });
    pin.addEventListener('mouseleave', hidePlotPopup);
    pin.addEventListener('change', function () {
      if (popup.classList.contains('show')) showPlotPopup(pin);
    });
  });
})();
enforceMinDates();
calcTotals();
</script>
<%@ include file="/includes/footer.jsp" %>
