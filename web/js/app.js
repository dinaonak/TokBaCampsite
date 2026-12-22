/* Tok'Ba Campsite – shared client-side helpers */

/* Toast messages (bottom-right) */
function toast(msg, type) {
  var box = document.getElementById('toast-box');
  if (!box) { box = document.createElement('div'); box.id = 'toast-box'; document.body.appendChild(box); }
  var t = document.createElement('div');
  t.className = 'toast ' + (type || 'err');
  t.textContent = msg;
  box.appendChild(t);
  setTimeout(function () { t.remove(); }, 4000);
}

/* Modals */
function openModal(id)  { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }

/* Show/hide password */
function togglePw(id) {
  var f = document.getElementById(id);
  f.type = f.type === 'password' ? 'text' : 'password';
}

/* Confirm before submitting a form: <form onsubmit="return confirmSubmit(this,'confirmModal')"> */
var pendingForm = null;
function confirmSubmit(form, modalId) {
  if (form.dataset.confirmed === '1') return true;
  pendingForm = form;
  openModal(modalId);
  return false;
}
function doConfirmedSubmit(modalId) {
  closeModal(modalId);
  if (pendingForm) { pendingForm.dataset.confirmed = '1'; pendingForm.submit(); }
}

/* Validators (messages match the storyboard) */
var V = {
  email:   function (v) { return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v); },
  phone:   function (v) { return /^[0-9+\-\s]{7,20}$/.test(v); },
  idNo:    function (v) { return /^[A-Za-z0-9\-]+$/.test(v); },
  notEmpty:function (v) { return v !== null && String(v).trim() !== ''; }
};

/* Format yyyy-MM-dd (or timestamp) to dd-MM-yyyy for display */
function formatDateDMY(raw) {
  if (!raw) return '';
  var s = String(raw).trim();
  if (/^\d{4}-\d{2}-\d{2}/.test(s)) {
    var parts = s.substring(0, 10).split('-');
    var dmy = parts[2] + '-' + parts[1] + '-' + parts[0];
    if (s.length >= 16 && (s.charAt(10) === ' ' || s.charAt(10) === 'T')) {
      return dmy + ' ' + s.substring(11, 16);
    }
    return dmy;
  }
  return s;
}

/* Show file name in dashed upload boxes and highlight container */
function showFileName(input, labelId) {
  var l = document.getElementById(labelId);
  var drop = input.closest ? input.closest('.file-drop') : null;
  if (input.files && input.files.length) {
    if (l) l.textContent = input.files[0].name + ' attached';
    if (drop) drop.classList.add('has-file');
  } else {
    if (drop) drop.classList.remove('has-file');
  }
}

/* Simple client-side table filter: <input oninput="filterTable(this,'tblId')"> */
/*function filterTable(input, tableId) {
  var q = input.value.toLowerCase();
  document.querySelectorAll('#' + tableId + ' tbody tr').forEach(function (r) {
    r.style.display = r.textContent.toLowerCase().indexOf(q) > -1 ? '' : 'none';
  });
}*/

function filterTable(input, tableId) {
  var q = input.value.toLowerCase(), shown = 0;
  var body = document.querySelector('#' + tableId + ' tbody');
  if (!body) return;
  var old = body.querySelector('.no-result');
  if (old) old.remove();
  body.querySelectorAll('tr').forEach(function (r) {
    var match = r.textContent.toLowerCase().indexOf(q) > -1;
    r.style.display = match ? '' : 'none';
    if (match) shown++;
  });
  if (!shown) body.insertAdjacentHTML('beforeend', '<tr class="no-result"><td colspan="10" class="muted">No results found.</td></tr>');
}

/* Sync a single date input's visible dd-mm-yyyy overlay */
function syncDateDisplay(input) {
  if (!input || !input._dmyDisplay) return;
  input._dmyDisplay.value = input.value ? formatDateDMY(input.value) : '';
}

function syncAllDateDisplays() {
  document.querySelectorAll('input[type=date].date-dmy-native').forEach(syncDateDisplay);
}

/* Enhance all <input type="date"> so the interface always displays dd-mm-yyyy
   regardless of browser/OS locale, while keeping native calendar & min/max intact */
function initDatePickers() {
  document.querySelectorAll('input[type=date]').forEach(function (input) {
    if (input.dataset.dmyInit === '1') { syncDateDisplay(input); return; }
    input.dataset.dmyInit = '1';

    var wrap = document.createElement('div');
    wrap.className = 'date-dmy-wrap';
    if (input.style && input.style.maxWidth) {
      wrap.style.maxWidth = input.style.maxWidth;
      input.style.maxWidth = '';
    }

    var display = document.createElement('input');
    display.type = 'text';
    display.className = 'date-dmy-display';
    display.placeholder = 'dd-mm-yyyy';
    display.readOnly = true;
    display.tabIndex = -1;
    display.setAttribute('aria-hidden', 'true');
    display.value = input.value ? formatDateDMY(input.value) : '';

    var icon = document.createElement('span');
    icon.className = 'date-dmy-icon';
    icon.setAttribute('aria-hidden', 'true');
    icon.innerHTML = '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect><line x1="16" y1="2" x2="16" y2="6"></line><line x1="8" y1="2" x2="8" y2="6"></line><line x1="3" y1="10" x2="21" y2="10"></line></svg>';

    input.parentNode.insertBefore(wrap, input);
    wrap.appendChild(display);
    wrap.appendChild(icon);
    wrap.appendChild(input);
    input.classList.add('date-dmy-native');
    input._dmyDisplay = display;

    input.addEventListener('change', function () { syncDateDisplay(input); });
    input.addEventListener('input', function () { syncDateDisplay(input); });
    input.addEventListener('click', function () {
      if (typeof input.showPicker === 'function') {
        try { input.showPicker(); } catch (e) {}
      }
    });
  });
}

/* Auto-hide server alerts after 5s, init dd-mm-yyyy date pickers, and bind drag-over highlight */
document.addEventListener('DOMContentLoaded', function () {
  initDatePickers();
  document.querySelectorAll('.toast').forEach(function (t) { setTimeout(function () { t.remove(); }, 5000); });
  document.querySelectorAll('.file-drop').forEach(function (box) {
    box.addEventListener('dragover', function (e) { e.preventDefault(); box.classList.add('dragover'); });
    box.addEventListener('dragleave', function () { box.classList.remove('dragover'); });
    box.addEventListener('drop', function (e) {
      e.preventDefault();
      box.classList.remove('dragover');
      var input = box.querySelector('input[type=file]');
      if (input && e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files.length) {
        input.files = e.dataTransfer.files;
        input.dispatchEvent(new Event('change'));
      }
    });
  });
});