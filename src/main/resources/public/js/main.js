/* ==========================================================================
   CornPlan Core JS — Lucide Init, Confirmation Dialogs, Auth Helpers
   ========================================================================== */

(function () {
  function initIcons() {
    if (window.lucide && typeof window.lucide.createIcons === 'function') {
      window.lucide.createIcons();
    }
  }

  function initConfirmForms() {
    const confirmModalEl = document.getElementById('cpConfirmModal');
    const confirmMsgEl = document.getElementById('cpConfirmMessage');
    const confirmBtnEl = document.getElementById('cpConfirmAcceptBtn');
    let pendingForm = null;

    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
      form.addEventListener('submit', function (e) {
        const message = form.getAttribute('data-confirm') || 'Apakah Anda yakin ingin melanjutkan tindakan ini?';
        if (confirmModalEl && window.bootstrap && window.bootstrap.Modal) {
          e.preventDefault();
          pendingForm = form;
          if (confirmMsgEl) {
            confirmMsgEl.textContent = message;
          }
          const modal = window.bootstrap.Modal.getOrCreateInstance(confirmModalEl);
          modal.show();
        } else if (!window.confirm(message)) {
          e.preventDefault();
        }
      });
    });

    if (confirmBtnEl) {
      confirmBtnEl.addEventListener('click', function () {
        if (pendingForm) {
          const formToSubmit = pendingForm;
          pendingForm = null;
          formToSubmit.submit();
        }
      });
    }
  }

  function initPasswordToggle() {
    const passwordInput = document.getElementById('password');
    const toggleButton = document.getElementById('togglePassword');
    if (!passwordInput || !toggleButton) return;

    toggleButton.addEventListener('click', function () {
      const isHidden = passwordInput.type === 'password';
      passwordInput.type = isHidden ? 'text' : 'password';
      const iconName = isHidden ? 'eye-off' : 'eye';
      toggleButton.innerHTML = '<i data-lucide="' + iconName + '"></i>';
      initIcons();
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    initIcons();
    initConfirmForms();
    initPasswordToggle();
  });

  window.CornPlan = window.CornPlan || {};
  window.CornPlan.initIcons = initIcons;
})();
