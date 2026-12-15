/* ==========================================================================
   CornPlan Simulation Wizard & Report JS
   ========================================================================== */

(function () {
  function formatRupiah(amount) {
    const rounded = Math.round(amount);
    return 'Rp ' + rounded.toLocaleString('id-ID');
  }

  function initStep2LiveTotals() {
    const qtyInputs = document.querySelectorAll('.item-qty-input');
    const grandTotalEl = document.getElementById('step2GrandTotal');
    const selectedCountEl = document.getElementById('step2SelectedCount');

    if (qtyInputs.length === 0) return;

    function recalculate() {
      let grandTotal = 0;
      let selectedCount = 0;

      qtyInputs.forEach(function (input) {
        const rawQty = parseFloat(input.value);
        const qty = Number.isFinite(rawQty) && rawQty > 0 ? Math.floor(rawQty) : 0;
        const price = parseFloat(input.getAttribute('data-price')) || 0;
        const subtotal = qty * price;

        grandTotal += subtotal;
        if (qty > 0) selectedCount += 1;

        const row = input.closest('tr');
        const cell = row ? row.querySelector('.item-subtotal-cell') : null;
        if (cell) {
          cell.textContent = formatRupiah(subtotal);
        }
      });

      if (grandTotalEl) {
        grandTotalEl.textContent = formatRupiah(grandTotal);
      }
      if (selectedCountEl) {
        selectedCountEl.textContent = String(selectedCount);
      }
    }

    qtyInputs.forEach(function (input) {
      input.addEventListener('input', recalculate);
      input.addEventListener('change', recalculate);
    });

    recalculate();
  }

  document.addEventListener('DOMContentLoaded', function () {
    initStep2LiveTotals();
  });
})();
