/* ==========================================================================
   CornPlan Products Page JS — Search & Category Filter
   ========================================================================== */

(function () {
  document.addEventListener('DOMContentLoaded', function () {
    const searchInput = document.getElementById('productSearchInput');
    const categorySelect = document.getElementById('productCategoryFilter');
    const rows = document.querySelectorAll('#productsTableBody tr[data-name]');
    const emptyFilterRow = document.getElementById('productsEmptyFilterRow');

    if (!searchInput || !categorySelect || rows.length === 0) return;

    function applyFilter() {
      const query = (searchInput.value || '').trim().toLowerCase();
      const cat = (categorySelect.value || '').trim().toLowerCase();
      let visibleCount = 0;

      rows.forEach(function (row) {
        const name = (row.getAttribute('data-name') || '').toLowerCase();
        const rowCat = (row.getAttribute('data-category') || '').toLowerCase();
        const matchesQuery = !query || name.indexOf(query) !== -1;
        const matchesCat = !cat || rowCat === cat;
        const visible = matchesQuery && matchesCat;
        row.style.display = visible ? '' : 'none';
        if (visible) visibleCount += 1;
      });

      if (emptyFilterRow) {
        emptyFilterRow.style.display = visibleCount === 0 ? '' : 'none';
      }
    }

    searchInput.addEventListener('input', applyFilter);
    categorySelect.addEventListener('change', applyFilter);
  });
})();
