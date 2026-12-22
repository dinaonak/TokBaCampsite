<footer class="foot">&copy; 2026 Tok' Ba Campsite Platform Management Core System Framework Modules.</footer>

<%-- Floating chat button (UCD109 Submit Inquiry) - customer pages only --%>
<c:if test="${empty hideChat}">
  <a href="${pageContext.request.contextPath}/InquiryForm.jsp" class="btn acc"
     style="position:fixed;left:18px;bottom:18px;border-radius:30px;z-index:50;">&#127911; Support
  </a>
</c:if>

</body>
</html>
