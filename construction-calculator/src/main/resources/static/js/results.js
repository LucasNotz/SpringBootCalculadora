/**
 * results.js — Results Page Logic
 * Residential Construction Calculator — UNICEUB
 *
 * Reads the CalculationResponse JSON stored in sessionStorage by app.js
 * and populates the results page with all computed material quantities.
 */

(function () {
  'use strict';

  const loadingState  = document.getElementById('loadingState');
  const resultsContent = document.getElementById('resultsContent');

  // ── Read data from sessionStorage ──────────────────────────────────
  const raw = sessionStorage.getItem('calcResult');

  if (!raw) {
    loadingState.innerHTML = `
      <p style="color:#ff4e4e; font-family: 'Share Tech Mono', monospace; font-size:14px;">
        ⚠️ Nenhum dado encontrado.<br/>
        <a href="/" style="color:#38b6ff; margin-top:12px; display:inline-block;">
          ← Voltar ao projeto
        </a>
      </p>`;
    return;
  }

  /** @type {CalculationResponse} */
  const data = JSON.parse(raw);

  // Small artificial delay to show loading animation
  setTimeout(() => renderResults(data), 600);

  // ── Render ──────────────────────────────────────────────────────────
  function renderResults(d) {
    // KPI hero values
    document.getElementById('kpiConcrete').textContent = fmt(d.totalConcreteVolume, 4);
    document.getElementById('kpiBricks').textContent   = d.totalBricks.toLocaleString('pt-BR');
    document.getElementById('kpiArea').textContent     = fmt(d.totalWallArea, 2);
    document.getElementById('kpiLength').textContent   = fmt(d.totalWallLength, 2);

    // Parameters
    document.getElementById('paramPillars').textContent   = `${d.totalPillars} vértices`;
    document.getElementById('paramWalls').textContent     = `${d.totalWalls} arestas`;
    document.getElementById('paramVigaH').textContent     = `${d.vigaHeight} m`;
    document.getElementById('paramVigaW').textContent     = `${d.vigaWidth} m`;
    document.getElementById('paramBrick').textContent     = `${d.brickLength} m × ${d.brickHeight} m`;
    document.getElementById('paramBrickArea').textContent = `${fmt(d.brickSurfaceArea, 4)} m²`;

    // Per-wall table
    const tbody = document.getElementById('wallTableBody');
    tbody.innerHTML = '';

    if (d.wallDetails && d.wallDetails.length > 0) {
      d.wallDetails.forEach((w, i) => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td>${i + 1}</td>
          <td>${esc(w.startLabel)} → ${esc(w.endLabel)}</td>
          <td>${fmt(w.length, 3)}</td>
          <td>${fmt(w.height, 2)}</td>
          <td>${fmt(w.thickness, 3)}</td>
          <td>${fmt(w.surfaceArea, 4)}</td>
          <td>${fmt(w.concreteVolume, 4)}</td>
          <td>${w.bricksForWall.toLocaleString('pt-BR')}</td>
        `;
        tbody.appendChild(tr);
      });
    } else {
      tbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:var(--text-faint)">Sem dados</td></tr>';
    }

    // Show results, hide loading
    loadingState.style.display  = 'none';
    resultsContent.style.display = 'block';
  }

  // ── Helpers ─────────────────────────────────────────────────────────

  /** Formats a number to fixed decimal places with Brazilian locale. */
  function fmt(num, decimals) {
    return Number(num).toLocaleString('pt-BR', {
      minimumFractionDigits: decimals,
      maximumFractionDigits: decimals
    });
  }

  /** Escapes HTML to prevent XSS from label strings. */
  function esc(str) {
    const d = document.createElement('div');
    d.textContent = str;
    return d.innerHTML;
  }

})();
