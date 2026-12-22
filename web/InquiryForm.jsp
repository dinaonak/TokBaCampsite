<%-- Boundary: InquiryForm (InquiryHandler) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Support"/>
<c:set var="active" value="Home"/>
<c:set var="hideChat" value="true"/>
<%@ include file="/includes/header.jsp" %>

<div class="page">
  <div class="grid" style="grid-template-columns:minmax(220px,300px) 1fr">
    <aside class="card">
      <h3>My Support Tickets</h3>
      <a class="btn acc block" href="${ctx}/InquiryForm.jsp?new=1" style="margin:0 0 12px">+ New Support Ticket</a>
      <c:forEach var="t" items="${myTickets}">
        <a class="ticket ${t.ticketId == ticket.ticketId ? 'on' : ''}" href="${ctx}/InquiryServlet?ticketId=${t.ticketId}">
          <b>#${t.ticketId}</b> · <span class="badge ${t.status == 'Open' ? 'pending' : 'resolved'}">${t.status}</span><br>
          <span class="muted"><c:out value="${t.preview}"/></span>
        </a>
      </c:forEach>
      <c:if test="${empty myTickets}"><p class="muted">No tickets yet.</p></c:if>
    </aside>

    <section class="card">
      <h3>Live Chat</h3>
      <div class="chat" id="chat">
        <div class="msg them">Hi! I'm the Tok'Ba assistant. Pick a question below or type your own.</div>
        <c:forEach var="m" items="${ticket.messages}">
          <div class="msg ${m.sender == 'Customer' ? 'me' : 'them'}">
            <c:if test="${m.sender == 'Admin'}"><b>Admin:</b> </c:if><c:out value="${m.text}"/>
          </div>
        </c:forEach>
      </div>

      <div class="chips">
        <button type="button" onclick="ask('What are the prices?')">? What are the prices?</button>
        <button type="button" onclick="ask('Are pets allowed?')">? Are pets allowed?</button>
        <button type="button" onclick="ask('Is parking provided?')">? Is parking provided?</button>
      </div>

      <form id="chatForm" action="${ctx}/InquiryServlet" method="post" class="toolbar" onsubmit="return sendMsg()">
        <input type="hidden" name="ticketId" value="${ticket.ticketId}">
        <input type="hidden" name="escalate" id="escalate" value="false">
        <input type="text" class="grow" id="message" name="message" placeholder="Type your message..." autocomplete="off">
        <button type="submit" class="btn">Send</button>
      </form>
    </section>
  </div>
</div>

<script>
var FAQ = [
  { k: ['price', 'cost', 'rate'], a: 'Tent plots are RM65 (2 days 1 night) or RM130 (3 days 2 nights) per tent. Mini Dewan is RM90. A RM10/tent rubbish deposit and RM3/night sustainability fee apply.' },
  { k: ['pet', 'dog', 'cat'],     a: 'Yes, Tok\'Ba Campsite is pet-friendly and eco-aware. Please keep pets under control and clean up after them.' },
  { k: ['park', 'car'],           a: 'Yes, free parking is provided. 1 tent includes 1 car; another car is an RM5 add-on. Please enter your car reg no when booking.' },
  { k: ['check-in', 'checkin', 'check in'], a: 'Check-in is at 9:00 AM and check-out is at 3:00 PM. Late check-out will be charged.' }
];
function bubble(text, who) {
  var c = document.getElementById('chat'), d = document.createElement('div');
  d.className = 'msg ' + who; d.textContent = text; c.appendChild(d); c.scrollTop = c.scrollHeight;
}
function ask(q) { document.getElementById('message').value = q; sendMsg(); }
function sendMsg() {
  var input = document.getElementById('message'), q = input.value.trim();
  if (!q) return false;
  bubble(q, 'me');
  var low = q.toLowerCase(), hit = FAQ.find(f => f.k.some(k => low.indexOf(k) > -1));
  if (hit) { bubble(hit.a, 'them'); input.value = ''; return false; }
  bubble("I'm not sure about that. Your question has been sent to our admin team.", 'them');
  document.getElementById('escalate').value = 'true';
  toast('Admin has been notified of your message.', 'ok');
  setTimeout(function () { document.getElementById('chatForm').submit(); }, 800);
  return false;
}
</script>
<%@ include file="/includes/footer.jsp" %>
