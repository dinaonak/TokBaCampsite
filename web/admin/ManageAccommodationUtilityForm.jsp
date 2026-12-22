<%-- Boundary: AccommodationForm (AccommodationUtilityHandler) --%>
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <% if (request.getAttribute("allAccommodations")==null) { request.setAttribute("allAccommodations", new
          dao.AccommodationDA().findAll()); } if (request.getAttribute("accommodations")==null) {
          request.setAttribute("accommodations", request.getAttribute("allAccommodations")); } if
          (request.getAttribute("utilities")==null) { request.setAttribute("utilities", new dao.UtilityDA().findAll());
          } %>
          <c:set var="pageTitle" value="Accommodations & Utilities" />
          <c:set var="active" value="Accommodations" />
          <%@ include file="/includes/adminHeader.jsp" %>
            <c:set var="a" value="${accommodation}" />
            <style>
              .admin-map-wrap {
                position: relative;
                width: 100%;
                border: 1.5px solid #9aa0a6;
                border-radius: 10px;
                overflow: hidden;
                cursor: crosshair;
                background: #f5e4c3;
                margin-top: 6px
              }

              .admin-map-wrap img {
                display: block;
                width: 100%;
                height: auto;
                user-select: none;
                -webkit-user-drag: none
              }

              .admin-map-existing {
                position: absolute;
                transform: translate(-50%, -50%);
                padding: 2px 8px;
                border-radius: 5px;
                background: #9ca3af;
                border: 1px solid #6b7280;
                color: #fff;
                font-size: 11px;
                font-weight: 700;
                pointer-events: none;
                white-space: nowrap;
                opacity: .92
              }

              .admin-map-target {
                position: absolute;
                transform: translate(-50%, -50%);
                padding: 3px 9px;
                border-radius: 999px;
                background: #111827;
                border: 2px solid #fff;
                color: #fff;
                font-size: 11px;
                font-weight: 800;
                pointer-events: none;
                white-space: nowrap;
                box-shadow: 0 2px 8px rgba(0, 0, 0, .35)
              }
            </style>

            <h1>Manage Accommodations &amp; Utilities</h1>

            <section class="card">
              <form class="toolbar" method="get" action="${ctx}/AccommodationServlet">
                <input type="search" class="grow" name="q" value="<c:out value='${param.q}'/>" placeholder="Search..."
                  oninput="filterTable(this,'accTable');filterTable(this,'utilTable')">
                <select name="type" onchange="this.form.submit()" style="max-width:190px">
                  <option value="">All Types</option>
                  <option value="Plot" ${param.type=='Plot' ? 'selected' : '' }>Plot</option>
                  <option value="Hall" ${param.type=='Hall' ? 'selected' : '' }>Hall</option>
                  <option value="Utility" ${param.type=='Utility' ? 'selected' : '' }>Utilities</option>
                </select>
                <button type="button" class="btn acc" onclick="openAddAcc()">+ Add Accommodation</button>
                <a class="btn acc" href="${ctx}/admin/UtilityForm.jsp">+ Add Utility</a>
              </form>

              <c:if test="${param.type != 'Utility'}">
                <p class="hint" style="margin:0 0 10px">Click an ID to view full accommodation details and illustration.
                </p>
                <div class="table-wrap">
                  <table id="accTable">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Type</th>
                        <th>Size</th>
                        <th>Pax</th>
                        <th>Price</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="acc" items="${accommodations}">
                        <tr>
                          <td>
                            <a href="javascript:void(0)" style="font-weight:700" data-id="${acc.id}"
                              data-code="ACC-<fmt:formatNumber value='${acc.id}' pattern='000'/>"
                              data-name="<c:out value='${acc.name}'/>" data-type="<c:out value='${acc.type}'/>"
                              data-size="<c:out value='${acc.plotSize}'/>" data-cap="${acc.capacity}"
                              data-price="<fmt:formatNumber value='${acc.price}' minFractionDigits='2' maxFractionDigits='2'/>"
                              data-status="<c:out value='${acc.status}'/>" data-mapx="${acc.mapXPosition}"
                              data-mapy="${acc.mapYPosition}" data-img="${ctx}/${acc.illustrationPath}"
                              onclick="openAccDetail(this)">ACC-
                              <fmt:formatNumber value="${acc.id}" pattern="000" />
                            </a>
                          </td>
                          <td>
                            <c:out value="${acc.name}" />
                          </td>
                          <td>
                            <c:out value="${acc.type}" />
                          </td>
                          <td>
                            <c:out value="${acc.plotSize}" />
                          </td>
                          <td>${acc.capacity}</td>
                          <td>RM
                            <fmt:formatNumber value="${acc.price}" minFractionDigits="2" maxFractionDigits="2" />
                          </td>
                          <td><span class="badge ${acc.status == 'Active' ? 'active' : 'pending'}">${acc.status}</span>
                          </td>
                          <td>
                            <a class="btn ghost sm" href="${ctx}/AccommodationServlet?action=edit&id=${acc.id}">Edit</a>
                            <form action="${ctx}/AccommodationServlet" method="post" style="display:inline"
                              onsubmit="return confirmSubmit(this,'confirmDelete')">
                              <input type="hidden" name="action" value="delete"><input type="hidden" name="id"
                                value="${acc.id}">
                              <button class="btn danger sm">Delete</button>
                            </form>
                          </td>
                        </tr>
                      </c:forEach>
                      <c:if test="${empty accommodations}">
                        <tr>
                          <td colspan="8" class="muted">No accommodations found.</td>
                        </tr>
                      </c:if>
                    </tbody>
                  </table>
                </div>
              </c:if>
            </section>

            <c:if test="${empty param.type || param.type == 'Utility'}">
              <section class="card">
                <div class="toolbar" style="margin-bottom:4px">
                </div>
                <p class="hint" style="margin:0 0 10px">Click an ID to view full utility details.</p>
                <div class="table-wrap">
                  <table id="utilTable">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Fee</th>
                        <th>Notes</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="ut" items="${utilities}">
                        <tr>
                          <td>
                            <a href="javascript:void(0)" style="font-weight:700" data-id="${ut.id}"
                              data-code="UTL-<fmt:formatNumber value='${ut.id}' pattern='000'/>"
                              data-name="<c:out value='${ut.name}'/>"
                              data-fee="<fmt:formatNumber value='${ut.fee}' minFractionDigits='2' maxFractionDigits='2'/>"
                              data-maxqty="${ut.maxQuantity}" data-notes="<c:out value='${ut.notes}'/>"
                              data-status="${ut.active ? 'Active' : 'Inactive'}" onclick="openUtilDetail(this)">UTL-
                              <fmt:formatNumber value="${ut.id}" pattern="000" />
                            </a>
                          </td>
                          <td>
                            <c:out value="${ut.name}" />
                          </td>
                          <td>RM
                            <fmt:formatNumber value="${ut.fee}" minFractionDigits="2" maxFractionDigits="2" />
                          </td>
                          <td>
                            <c:out value="${ut.notes}" />
                          </td>
                          <td><span class="badge ${ut.active ? 'active' : 'pending'}">${ut.active ? 'Active' :
                              'Inactive'}</span></td>
                          <td>
                            <a class="btn ghost sm" href="${ctx}/UtilityServlet?action=edit&id=${ut.id}">Edit</a>
                            <form action="${ctx}/UtilityServlet" method="post" style="display:inline"
                              onsubmit="return confirmSubmit(this,'confirmDelete')">
                              <input type="hidden" name="action" value="delete"><input type="hidden" name="id"
                                value="${ut.id}">
                              <button class="btn danger sm">Delete</button>
                            </form>
                          </td>
                        </tr>
                      </c:forEach>
                      <c:if test="${empty utilities}">
                        <tr>
                          <td colspan="6" class="muted">No utilities found.</td>
                        </tr>
                      </c:if>
                    </tbody>
                  </table>
                </div>
              </section>
            </c:if>

            <!-- Add / Edit Accommodation Modal with Interactive Map Placement -->
            <div class="modal ${not empty a ? 'open' : ''}" id="accModal">
              <div class="box wide">
                <h2 id="accModalTitle">${empty a ? 'Add Accommodation' : 'Edit Accommodation'}</h2>
                <form id="accForm" action="${ctx}/AccommodationServlet" method="post" enctype="multipart/form-data"
                  onsubmit="return validateAcc()">
                  <input type="hidden" name="action" id="accAction" value="${empty a ? 'add' : 'update'}">
                  <input type="hidden" name="id" id="accId" value="${empty a ? 0 : a.id}">
                  <input type="hidden" name="mapX" id="mapX" value="${empty a ? '' : a.mapXPosition}">
                  <input type="hidden" name="mapY" id="mapY" value="${empty a ? '' : a.mapYPosition}">

                  <label for="accName">Name <span class="req">*</span></label>
                  <input type="text" id="accName" name="name" value="<c:out value='${a.name}'/>"
                    placeholder="e.g. Plot 21" oninput="updatePosLabel()">

                  <div class="grid g2">
                    <div>
                      <label for="accType">Type <span class="req">*</span></label>
                      <select id="accType" name="type" onchange="syncCategorySize()">
                        <c:forTokens items="Plot,Hall" delims="," var="t">
                          <option ${a.type==t ? 'selected' : '' }>${t}</option>
                        </c:forTokens>
                      </select>
                    </div>
                    <div>
                      <label for="accSize">Standard Size (by category)</label>
                      <input type="text" id="accSize" value="<c:out value='${empty a ? " 20 ft × 20 ft (37.2 m²)" :
                        a.plotSize}' />" readonly style="background:#f4f5f6">
                    </div>
                  </div>

                  <label>Map Position <span class="req">*</span></label>
                  <p class="hint" id="mapHint" style="margin:0">
                    ${empty a ? 'Click on the map to place this accommodation. Existing ones are gray.' : 'Click on the
                    map to move this accommodation. Existing ones are gray.'}
                  </p>
                  <div class="admin-map-wrap" id="adminMap" onclick="placeOnMap(event)">
                    <img src="${ctx}/images/campsite-map.jpg" alt="Campsite Map">
                    <c:forEach var="ex" items="${allAccommodations}">
                      <c:if test="${empty a || ex.id != a.id}">
                        <span class="admin-map-existing" style="left:${ex.mapXPosition}%;top:${ex.mapYPosition}%">
                          <c:out value="${ex.name}" />
                        </span>
                      </c:if>
                    </c:forEach>
                    <span class="admin-map-target" id="targetPin"
                      style="left:${empty a ? 50 : a.mapXPosition}%;top:${empty a ? 50 : a.mapYPosition}%;display:${empty a ? 'none' : 'inline-block'}">
                      ${empty a ? '+ NEW' : a.name}
                    </span>
                  </div>
                  <p class="hint" id="posSelected">
                    <c:choose>
                      <c:when test="${not empty a}">Position selected:
                        <c:out value="${a.name}" /> (${a.mapXPosition}%, ${a.mapYPosition}%)
                      </c:when>
                      <c:otherwise>Position selected: None (click on map)</c:otherwise>
                    </c:choose>
                  </p>

                  <div class="grid g2">
                    <div><label for="accCapacity">Capacity (pax) <span class="req">*</span></label>
                      <input type="number" id="accCapacity" name="capacity" min="1" value="${empty a ? 4 : a.capacity}">
                    </div>
                    <div><label for="accPrice">Price per night (RM) <span class="req">*</span></label>
                      <input type="number" id="accPrice" name="price" min="0" step="0.01"
                        value="${empty a ? '65.00' : a.price}">
                    </div>
                  </div>

                  <label for="accStatus">Status</label>
                  <select id="accStatus" name="status">
                    <c:forTokens items="Active,Inactive" delims="," var="s">
                      <option ${a.status==s ? 'selected' : '' }>${s}</option>
                    </c:forTokens>
                  </select>

                  <label>Illustration Image Attachment (Optional)</label>
                  <label class="file-drop" for="accAttachment" style="padding:14px">
                    <span id="accAttName">${empty a.imageAttachment ? 'Click to attach custom plot/hall illustration (or
                      use default)' : a.imageAttachment}</span>
                    <input type="file" id="accAttachment" name="attachment" accept="image/*"
                      onchange="showFileName(this,'accAttName')">
                  </label>

                  <div class="btn-row">
                    <a class="btn ghost" href="${ctx}/admin/ManageAccommodationUtilityForm.jsp"
                      onclick="closeAccModal(event)">Cancel</a>
                    <button type="submit" class="btn">Save</button>
                  </div>
                </form>
              </div>
            </div>

            <div class="modal" id="accDetailModal">
              <div class="box wide">
                <div class="toolbar" style="margin-bottom:10px">
                  <h2 class="grow" id="detAccTitle">Accommodation Details</h2>
                  <button type="button" class="btn ghost sm" onclick="closeModal('accDetailModal')">&times;
                    Close</button>
                </div>
                <img id="detAccImg" src="" alt="Accommodation illustration"
                  style="display:block;width:100%;max-height:240px;object-fit:cover;border-radius:10px;border:1px solid var(--line);background:#eef6f7;margin-bottom:12px">
                <div class="summary">
                  <p><span>ID</span><b id="detAccCode"></b></p>
                  <p><span>Name</span><b id="detAccName"></b></p>
                  <p><span>Type</span><b id="detAccType"></b></p>
                  <p><span>Standard Size</span><b id="detAccSize"></b></p>
                  <p><span>Capacity</span><b id="detAccCap"></b></p>
                  <p><span>Price per Night</span><b id="detAccPrice"></b></p>
                  <p><span>Map Position</span><b id="detAccPos"></b></p>
                  <p><span>Status</span><b id="detAccStatus"></b></p>
                </div>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="closeModal('accDetailModal')">Close</button>
                  <a class="btn acc" id="detAccEdit" href="#">Edit Accommodation</a>
                </div>
              </div>
            </div>

            <div class="modal" id="utilDetailModal">
              <div class="box">
                <div class="toolbar" style="margin-bottom:10px">
                  <h2 class="grow" id="detUtilTitle">Utility Details</h2>
                  <button type="button" class="btn ghost sm" onclick="closeModal('utilDetailModal')">&times;
                    Close</button>
                </div>
                <div class="summary">
                  <p><span>ID</span><b id="detUtilCode"></b></p>
                  <p><span>Name</span><b id="detUtilName"></b></p>
                  <p><span>Fee</span><b id="detUtilFee"></b></p>
                  <p><span>Max Quantity</span><b id="detUtilMaxQty"></b></p>
                  <p><span>Notes</span><b id="detUtilNotes" style="text-align:right;max-width:60%"></b></p>
                  <p><span>Status</span><b id="detUtilStatus"></b></p>
                </div>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="closeModal('utilDetailModal')">Close</button>
                  <a class="btn acc" id="detUtilEdit" href="#">Edit Utility</a>
                </div>
              </div>
            </div>

            <div class="modal" id="confirmDelete">
              <div class="box">
                <h3>Confirm</h3>
                <p>Are you sure you want to delete this record?</p>
                <div class="btn-row">
                  <button type="button" class="btn ghost" onclick="closeModal('confirmDelete')">Cancel</button>
                  <button type="button" class="btn danger" onclick="doConfirmedSubmit('confirmDelete')">Yes,
                    Delete</button>
                </div>
              </div>
            </div>

            <script>
              function openAccDetail(el) {
                var d = el.dataset;
                document.getElementById('detAccTitle').textContent = d.code + ' \u00b7 ' + d.name;
                document.getElementById('detAccImg').src = d.img;
                document.getElementById('detAccCode').textContent = d.code;
                document.getElementById('detAccName').textContent = d.name;
                document.getElementById('detAccType').textContent = d.type;
                document.getElementById('detAccSize').textContent = d.size;
                document.getElementById('detAccCap').textContent = d.cap + ' pax';
                document.getElementById('detAccPrice').textContent = 'RM ' + d.price;
                document.getElementById('detAccPos').textContent = '(' + d.mapx + '%, ' + d.mapy + '%)';
                var st = document.getElementById('detAccStatus');
                st.innerHTML = '<span class="badge ' + (d.status === 'Active' ? 'active' : 'pending') + '">' + d.status + '</span>';
                document.getElementById('detAccEdit').href = '${ctx}/AccommodationServlet?action=edit&id=' + d.id;
                openModal('accDetailModal');
              }
              function openUtilDetail(el) {
                var d = el.dataset;
                document.getElementById('detUtilTitle').textContent = d.code + ' \u00b7 ' + d.name;
                document.getElementById('detUtilCode').textContent = d.code;
                document.getElementById('detUtilName').textContent = d.name;
                document.getElementById('detUtilFee').textContent = 'RM ' + d.fee;
                document.getElementById('detUtilMaxQty').textContent = d.maxqty || '-';
                document.getElementById('detUtilNotes').textContent = d.notes || 'None';
                var st = document.getElementById('detUtilStatus');
                st.innerHTML = '<span class="badge ' + (d.status === 'Active' ? 'active' : 'pending') + '">' + d.status + '</span>';
                document.getElementById('detUtilEdit').href = '${ctx}/UtilityServlet?action=edit&id=' + d.id;
                openModal('utilDetailModal');
              }
              var isEditing = ${ not empty a };
              function openAddAcc() {
                isEditing = false;
                document.getElementById('accModalTitle').textContent = 'Add Accommodation';
                document.getElementById('accAction').value = 'add';
                document.getElementById('accId').value = '0';
                document.getElementById('accName').value = '';
                document.getElementById('accType').value = 'Plot';
                syncCategorySize();
                document.getElementById('accAttName').textContent = 'Click to attach custom plot/hall illustration (or use default)';
                document.getElementById('accCapacity').value = '4';
                document.getElementById('accPrice').value = '65.00';
                document.getElementById('accStatus').value = 'Active';
                document.getElementById('mapX').value = '';
                document.getElementById('mapY').value = '';
                document.getElementById('mapHint').textContent = 'Click on the map to place this accommodation. Existing ones are gray.';
                var pin = document.getElementById('targetPin');
                pin.style.display = 'none';
                pin.textContent = '+ NEW';
                document.getElementById('posSelected').textContent = 'Position selected: None (click on map)';
                openModal('accModal');
              }
              function syncCategorySize() {
                var t = document.getElementById('accType').value;
                document.getElementById('accSize').value = (t === 'Hall')
                  ? '40 ft \u00d7 60 ft (223.0 m\u00b2)'
                  : '20 ft \u00d7 20 ft (37.2 m\u00b2)';
              }
              function closeAccModal(e) {
                if (!isEditing) {
                  e.preventDefault();
                  closeModal('accModal');
                }
              }
              function placeOnMap(e) {
                var box = document.getElementById('adminMap').getBoundingClientRect();
                var x = Math.max(3, Math.min(97, ((e.clientX - box.left) / box.width) * 100));
                var y = Math.max(5, Math.min(95, ((e.clientY - box.top) / box.height) * 100));
                x = Math.round(x * 10) / 10;
                y = Math.round(y * 10) / 10;
                document.getElementById('mapX').value = x;
                document.getElementById('mapY').value = y;
                var pin = document.getElementById('targetPin');
                pin.style.left = x + '%';
                pin.style.top = y + '%';
                pin.style.display = 'inline-block';
                updatePosLabel();
              }
              function updatePosLabel() {
                var x = document.getElementById('mapX').value;
                var y = document.getElementById('mapY').value;
                var name = document.getElementById('accName').value.trim();
                var pin = document.getElementById('targetPin');
                pin.textContent = isEditing && name ? name : '+ NEW';
                if (x && y) {
                  document.getElementById('posSelected').textContent = 'Position selected: ' + (name || 'New Plot') + ' (' + x + '%, ' + y + '%)';
                }
              }
              function validateAcc() {
                var n = document.getElementById('accName').value.trim(),
                  c = parseInt(document.getElementById('accCapacity').value),
                  p = parseFloat(document.getElementById('accPrice').value),
                  mx = document.getElementById('mapX').value,
                  my = document.getElementById('mapY').value;
                if (!n || !(c > 0) || !(p > 0) || !mx || !my) {
                  toast('Please enter Name, click a Map Position, Capacity (>0), and Price (>0).'); return false;
                }
                return true;
              }
            </script>
            <%@ include file="/includes/adminFooter.jsp" %>