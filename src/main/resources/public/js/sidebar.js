/* ==========================================================================
   CornPlan Sidebar Controller — Collapse/Expand + Mobile Drawer + Persistence
   ========================================================================== */

(function () {
  const STORAGE_KEY = 'cornplan_sidebar_collapsed';
  const MOBILE_BREAKPOINT = 992;

  document.addEventListener('DOMContentLoaded', function () {
    const sidebar = document.getElementById('sidebar');
    const toggleBtn = document.getElementById('sidebarToggle');
    const backdrop = document.getElementById('sidebarBackdrop');

    if (!sidebar || !toggleBtn) return;

    function isMobile() {
      return window.innerWidth < MOBILE_BREAKPOINT;
    }

    function updateToggleIcon() {
      const collapsed = isMobile()
        ? !sidebar.classList.contains('mobile-open')
        : sidebar.classList.contains('collapsed');
      const iconName = collapsed ? 'panel-left-open' : 'panel-left-close';
      toggleBtn.innerHTML = '<i data-lucide="' + iconName + '"></i>';
      if (window.CornPlan && typeof window.CornPlan.initIcons === 'function') {
        window.CornPlan.initIcons();
      }
    }

    function closeMobileDrawer() {
      sidebar.classList.remove('mobile-open');
      if (backdrop) {
        backdrop.classList.remove('show');
      }
      updateToggleIcon();
    }

    // Restore saved desktop preference
    if (localStorage.getItem(STORAGE_KEY) === 'true') {
      sidebar.classList.add('collapsed');
    }
    updateToggleIcon();

    toggleBtn.addEventListener('click', function () {
      if (isMobile()) {
        const willOpen = !sidebar.classList.contains('mobile-open');
        sidebar.classList.toggle('mobile-open', willOpen);
        if (backdrop) {
          backdrop.classList.toggle('show', willOpen);
        }
      } else {
        sidebar.classList.toggle('collapsed');
        localStorage.setItem(STORAGE_KEY, String(sidebar.classList.contains('collapsed')));
      }
      updateToggleIcon();
    });

    if (backdrop) {
      backdrop.addEventListener('click', closeMobileDrawer);
    }

    window.addEventListener('resize', function () {
      if (!isMobile() && sidebar.classList.contains('mobile-open')) {
        closeMobileDrawer();
      } else {
        updateToggleIcon();
      }
    });
  });
})();
