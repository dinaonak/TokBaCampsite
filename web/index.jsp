<%-- Home page (UCD101 step 1.1 / UCD108 A1 1.1) – content matches index.html #cust-home
     Request attribute: latestAnnouncements (id, type, title, date)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="dt" uri="/WEB-INF/dateutil.tld" %>
<c:set var="pageTitle" value="Home"/>
<c:set var="active" value="Home"/>
<%@ include file="/includes/header.jsp" %>
<div class="page">
  <section class="hero">
    <p class="muted" style="color:#fbbf24;font-weight:800;letter-spacing:.2em">📍 ULU TAMU, BATANG KALI, SELANGOR</p>
    <h1>STUNNING<br>NATURE ESCAPE</h1>
    <p>Where the rainforest meets the river experience true wilderness at Tok'Ba Campsite.</p>
    <a class="btn acc" href="${ctx}/ReservationForm.jsp">Book Your Stay</a>
    <a class="btn acc" href="${ctx}/ViewAnnouncementForm.jsp">Announcement</a>
    <p style="margin-top:14px"><b>Check-In</b> 9:00 AM &nbsp;&middot;&nbsp; <b>Check-Out</b> 3:00 PM</p>
  </section>

  <section class="card toolbar">
    <div class="grow">
      <h3>Ready for an adventure?</h3>
      <p class="muted">Book your spot at Tok'Ba Campsite today riverside, natural, unforgettable.</p>
    </div>
    <a class="btn acc" href="${ctx}/ReservationForm.jsp">Book Now &rarr;</a>
  </section>

  <section class="card">
    <p class="muted">🌊 Riverside &nbsp;&middot;&nbsp; ⚡ 24hr Electricity &nbsp;&middot;&nbsp; 🕌 Prayer Room &nbsp;&middot;&nbsp; 🔥 BBQ Pit &nbsp;&middot;&nbsp; 🚗 Free Parking &nbsp;&middot;&nbsp; 🚻 Clean Facilities</p>
  </section>

  <section class="card">
    <div class="toolbar"><h2 class="grow">Explore the Experience</h2>
      <a class="btn ghost sm" href="${ctx}/ReservationForm.jsp">View Plots &rarr;</a></div>
    <div class="grid g4">
      <a class="ticket" href="${ctx}/ReservationForm.jsp"><span class="muted">Plot Area</span><h3>Riverside</h3></a>
      <a class="ticket" href="${ctx}/ReservationForm.jsp"><span class="muted">Night Stay</span><h3>Stargazing</h3></a>
      <a class="ticket" href="${ctx}/ReservationForm.jsp"><span class="muted">Morning</span><h3>Sunrise View</h3></a>
      <a class="ticket" href="${ctx}/ReservationForm.jsp"><span class="muted">Recreation</span><h3>BBQ &amp; Dining</h3></a>
    </div>
  </section>

  <section class="card">
    <p class="muted">Our Story</p>
    <h2>About Tok'Ba Campsite</h2>
    <div class="grid g2">
      <div>
        <p>Tok'Ba Campsite is a serene riverside retreat tucked away in Kampung Orang Asli Chinggung Behrang Ulu, Tanjung Malim, Perak—about 1.5 hours from Kuala Lumpur. Nestled in a lush jungle, this semi-wild site offers peaceful seclusion, clean natural streams, and a true off-grid vibe—with all the comforts needed for a relaxing stay.</p>
        <h3>Quick Facts</h3>
        <ul>
          <li>Environment: Forest &amp; River</li>
          <li>Ground: Dirt</li>
        </ul>
        <p class="muted">Mobile Coverage</p>
        <p><span class="badge pending">Celcom</span> <span class="badge pending">Digi</span> <span class="badge pending">Maxis</span> <span class="badge pending">uMobile</span> <span class="badge pending">YES Mobile</span></p>
      </div>
      <div>
        <h3>❤ Why Campers Love Us</h3>
        <ul>
          <li><b>Pristine Jungle River:</b> Set directly beside a clear, cold stream that flows past your tent—perfect for morning dips and soothing nights with the sound of flowing water and insects.</li>
          <li><b>Peaceful &amp; Private:</b> Surrounded by dense greenery, the campsite feels secluded yet safe—ideal for family getaways, reflective retreats, and nature bonding.</li>
          <li><b>Responsive Owner Support:</b> Friendly management offering 4×4 transfers, plus small touches like life-jackets, charcoal, and even roadside durian!</li>
        </ul>
        <div class="grid g2">
          <div><h3>Facilities</h3>
            <ul><li>Tent Plots with Water Access</li><li>Clean Toilets &amp; Showers</li><li>Power Banks &amp; Generator sessions</li><li>Pet-Friendly &amp; Eco-Aware</li></ul></div>
          <div><h3>Activities</h3>
            <ul><li>River Swimming &amp; Wading</li><li>Picnic &amp; BBQ Nights</li><li>Jungle Walks &amp; Wildlife Spotting</li><li>Stargazing &amp; Night Sounds</li></ul></div>
        </div>
      </div>
    </div>
  </section>

  <section class="card">
    <div class="toolbar">
      <div class="grow"><p class="muted">Live Updates</p><h2>Announcements</h2></div>
      <a class="btn ghost sm" href="${ctx}/ViewAnnouncementForm.jsp">View all &rarr;</a>
    </div>
    <div class="grid g3">
      <c:forEach var="a" items="${latestAnnouncements}" end="1">
        <a class="ticket" href="${ctx}/ViewAnnouncementForm.jsp?id=${a.id}">
          <span class="badge pending"><c:out value="${a.type}"/></span>
          <h3><c:out value="${a.title}"/></h3>
          <span class="muted"><c:out value="${dt:fmt(a.date)}"/></span>
        </a>
      </c:forEach>
      <c:if test="${empty latestAnnouncements}"><p class="muted">No announcements yet.</p></c:if>
    </div>
  </section>
</div>
<%@ include file="/includes/footer.jsp" %>
