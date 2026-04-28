/**
 * app.js — Interactive Floor Plan Canvas
 * Residential Construction Calculator — UNICEUB
 *
 * Graph model:
 *   Pillars → Vertices (V)
 *   Walls   → Edges (A)
 *
 * Interaction:
 *   - Click on empty canvas  → place pillar
 *   - Click + drag pillar    → draw wall to another pillar
 *   - Ctrl+Z                 → undo last action
 */

(function () {
  'use strict';

  // ═══════════════════════════════════════════ CONSTANTS ═══
  const PILLAR_RADIUS   = 10;
  const SNAP_RADIUS     = 18;   // px — how close the mouse must be to snap to a pillar
  const PILLAR_COLOR    = '#f5a623';
  const PILLAR_GLOW     = 'rgba(245,166,35,0.35)';
  const WALL_COLOR      = '#38b6ff';
  const WALL_HOVER      = '#ffffff';
  const PREVIEW_COLOR   = 'rgba(56,182,255,0.45)';
  const GRID_MINOR      = 20;   // px between minor grid lines
  const GRID_MAJOR      = 100;  // px between major grid lines
  const API_ENDPOINT    = '/api/v1/calculations/calculate';

  // ═══════════════════════════════════════════ STATE ═══════
  /** @type {{ id: number, x: number, y: number, label: string }[]} */
  const pillars = [];

  /** @type {{ startId: number, endId: number }[]} */
  const walls   = [];

  let nextPillarId    = 1;
  let dragging        = false;
  let dragStartPillar = null;   // pillar being dragged from
  let mouseX          = 0;
  let mouseY          = 0;
  let hoveredPillar   = null;

  // ═══════════════════════════════════════════ DOM REFS ════
  const canvas       = document.getElementById('floorPlanCanvas');
  const ctx          = canvas.getContext('2d');
  const statPillars  = document.getElementById('statPillars');
  const statWalls    = document.getElementById('statWalls');
  const toolStatus   = document.getElementById('toolStatus');
  const cursorPos    = document.getElementById('cursorPos');
  const canvasHint   = document.getElementById('canvasHint');
  const btnCalculate = document.getElementById('btnCalculate');
  const btnClear     = document.getElementById('btnClear');
  const toast        = document.getElementById('toast');

  // ═══════════════════════════════════════════ CANVAS INIT ═
  function resizeCanvas() {
    const rect = canvas.parentElement.getBoundingClientRect();
    canvas.width  = rect.width;
    canvas.height = rect.height;
    render();
  }

  window.addEventListener('resize', resizeCanvas);
  resizeCanvas();

  // ═══════════════════════════════════════════ RENDERING ═══

  function render() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    drawGrid();
    drawWalls();
    drawDragPreview();
    drawPillars();
  }

  /** Blueprint-style grid. */
  function drawGrid() {
    const w = canvas.width;
    const h = canvas.height;

    // Minor lines
    ctx.strokeStyle = 'rgba(56,182,255,0.05)';
    ctx.lineWidth = 0.5;
    for (let x = 0; x < w; x += GRID_MINOR) {
      ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke();
    }
    for (let y = 0; y < h; y += GRID_MINOR) {
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke();
    }

    // Major lines
    ctx.strokeStyle = 'rgba(56,182,255,0.10)';
    ctx.lineWidth = 1;
    for (let x = 0; x < w; x += GRID_MAJOR) {
      ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke();
    }
    for (let y = 0; y < h; y += GRID_MAJOR) {
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke();
    }
  }

  /** Draw all walls (edges). */
  function drawWalls() {
    walls.forEach(({ startId, endId }) => {
      const a = getPillarById(startId);
      const b = getPillarById(endId);
      if (!a || !b) return;

      const isHovered = (hoveredPillar?.id === startId || hoveredPillar?.id === endId);

      ctx.beginPath();
      ctx.moveTo(a.x, a.y);
      ctx.lineTo(b.x, b.y);
      ctx.strokeStyle = isHovered ? WALL_HOVER : WALL_COLOR;
      ctx.lineWidth   = isHovered ? 3 : 2;
      ctx.shadowBlur  = isHovered ? 14 : 6;
      ctx.shadowColor = WALL_COLOR;
      ctx.stroke();
      ctx.shadowBlur  = 0;

      // Length label
      const mx = (a.x + b.x) / 2;
      const my = (a.y + b.y) / 2;
      const px   = parseFloat(document.getElementById('scale').value) || 0.05;
      const dist = euclidean(a, b) * px;
      ctx.fillStyle    = '#a0cde8';
      ctx.font         = '11px Share Tech Mono, monospace';
      ctx.textAlign    = 'center';
      ctx.textBaseline = 'bottom';
      ctx.fillText(`${dist.toFixed(2)} m`, mx, my - 6);
    });
  }

  /** Draw the live drag preview line. */
  function drawDragPreview() {
    if (!dragging || !dragStartPillar) return;

    ctx.beginPath();
    ctx.moveTo(dragStartPillar.x, dragStartPillar.y);
    ctx.lineTo(mouseX, mouseY);
    ctx.setLineDash([8, 6]);
    ctx.strokeStyle = PREVIEW_COLOR;
    ctx.lineWidth   = 2;
    ctx.stroke();
    ctx.setLineDash([]);
  }

  /** Draw all pillars (vertices). */
  function drawPillars() {
    pillars.forEach(p => {
      const isHovered  = hoveredPillar?.id === p.id;
      const isDragStart = dragStartPillar?.id === p.id;

      // Glow ring
      ctx.beginPath();
      ctx.arc(p.x, p.y, PILLAR_RADIUS + (isHovered ? 7 : 4), 0, Math.PI * 2);
      ctx.fillStyle = isDragStart
        ? 'rgba(56,182,255,0.25)'
        : PILLAR_GLOW;
      ctx.fill();

      // Core circle
      ctx.beginPath();
      ctx.arc(p.x, p.y, PILLAR_RADIUS, 0, Math.PI * 2);
      ctx.fillStyle   = isDragStart ? WALL_COLOR : PILLAR_COLOR;
      ctx.shadowBlur  = isHovered ? 18 : 8;
      ctx.shadowColor = isDragStart ? WALL_COLOR : PILLAR_COLOR;
      ctx.fill();
      ctx.shadowBlur  = 0;

      // Crosshair inside
      ctx.strokeStyle = 'rgba(4,16,30,0.7)';
      ctx.lineWidth   = 1.5;
      ctx.beginPath();
      ctx.moveTo(p.x - 5, p.y); ctx.lineTo(p.x + 5, p.y);
      ctx.moveTo(p.x, p.y - 5); ctx.lineTo(p.x, p.y + 5);
      ctx.stroke();

      // Label
      ctx.fillStyle    = isHovered ? '#fff' : '#e8c97a';
      ctx.font         = '11px Share Tech Mono, monospace';
      ctx.textAlign    = 'center';
      ctx.textBaseline = 'bottom';
      ctx.fillText(p.label, p.x, p.y - PILLAR_RADIUS - 4);
    });
  }

  // ═══════════════════════════════════════════ EVENTS ══════

  canvas.addEventListener('mousemove', e => {
    const rect = canvas.getBoundingClientRect();
    mouseX = e.clientX - rect.left;
    mouseY = e.clientY - rect.top;

    const scale = parseFloat(document.getElementById('scale').value) || 0.05;
    cursorPos.textContent = `x: ${(mouseX * scale).toFixed(2)} m · y: ${(mouseY * scale).toFixed(2)} m`;

    hoveredPillar = findNearestPillar(mouseX, mouseY, SNAP_RADIUS);

    // Change cursor when hovering a pillar
    canvas.style.cursor = hoveredPillar ? 'grab' : 'crosshair';

    render();
  });

  canvas.addEventListener('mousedown', e => {
    if (e.button !== 0) return;
    const rect = canvas.getBoundingClientRect();
    const cx = e.clientX - rect.left;
    const cy = e.clientY - rect.top;

    const snapped = findNearestPillar(cx, cy, SNAP_RADIUS);

    if (snapped) {
      // Begin wall drag from existing pillar
      dragging        = true;
      dragStartPillar = snapped;
      canvas.style.cursor = 'grabbing';
      toolStatus.textContent = `Modo: Desenhando parede de ${snapped.label}`;
    } else {
      // Place new pillar
      placePillar(cx, cy);
    }
  });

  canvas.addEventListener('mouseup', e => {
    if (!dragging) return;

    const rect = canvas.getBoundingClientRect();
    const cx = e.clientX - rect.left;
    const cy = e.clientY - rect.top;

    const target = findNearestPillar(cx, cy, SNAP_RADIUS);

    if (target && target.id !== dragStartPillar.id) {
      // Check for duplicate wall
      const duplicate = walls.some(w =>
        (w.startId === dragStartPillar.id && w.endId === target.id) ||
        (w.startId === target.id          && w.endId === dragStartPillar.id)
      );

      if (!duplicate) {
        walls.push({ startId: dragStartPillar.id, endId: target.id });
        showToast(`Parede criada: ${dragStartPillar.label} → ${target.label}`, 'success');
        updateHint();
      } else {
        showToast('Parede já existe entre esses pilares.', 'error');
      }
    }

    dragging        = false;
    dragStartPillar = null;
    canvas.style.cursor = 'crosshair';
    toolStatus.textContent = 'Modo: Inserir Pilar';
    updateStats();
    render();
  });

  canvas.addEventListener('mouseleave', () => {
    if (dragging) {
      dragging        = false;
      dragStartPillar = null;
    }
    hoveredPillar = null;
    render();
  });

  // Keyboard: Ctrl+Z undo
  document.addEventListener('keydown', e => {
    if ((e.ctrlKey || e.metaKey) && e.key === 'z') {
      e.preventDefault();
      undoLast();
    }
  });

  btnClear.addEventListener('click', () => {
    if (pillars.length === 0 && walls.length === 0) return;
    if (!confirm('Deseja limpar todo o projeto?')) return;
    pillars.length = 0;
    walls.length   = 0;
    nextPillarId   = 1;
    updateStats();
    updateHint();
    render();
    showToast('Projeto limpo.', 'error');
  });

  btnCalculate.addEventListener('click', submitToAPI);

  // ═══════════════════════════════════════════ ACTIONS ═════

  function placePillar(x, y) {
    const label = `P${nextPillarId}`;
    pillars.push({ id: nextPillarId, x, y, label });
    nextPillarId++;
    updateStats();
    updateHint();
    render();
  }

  function undoLast() {
    if (walls.length > 0) {
      const removed = walls.pop();
      const a = getPillarById(removed.startId);
      const b = getPillarById(removed.endId);
      showToast(`Parede ${a?.label} → ${b?.label} removida.`, 'error');
    } else if (pillars.length > 0) {
      const p = pillars.pop();
      nextPillarId = p.id;
      showToast(`Pilar ${p.label} removido.`, 'error');
    }
    updateStats();
    render();
  }

  // ═══════════════════════════════════════════ API CALL ════

  async function submitToAPI() {
    if (pillars.length < 2) {
      showToast('Adicione pelo menos 2 pilares.'); return;
    }
    if (walls.length < 1) {
      showToast('Conecte ao menos 2 pilares para criar uma parede.'); return;
    }

    const wallHeight    = parseFloat(document.getElementById('wallHeight').value);
    const wallThickness = parseFloat(document.getElementById('wallThickness').value);
    const vigaHeight    = parseFloat(document.getElementById('vigaHeight').value);
    const vigaWidth     = parseFloat(document.getElementById('vigaWidth').value);
    const brickLength   = parseFloat(document.getElementById('brickLength').value);
    const brickHeight   = parseFloat(document.getElementById('brickHeight').value);
    const scale         = parseFloat(document.getElementById('scale').value);

    if ([wallHeight, wallThickness, vigaHeight, vigaWidth, brickLength, brickHeight, scale]
        .some(v => isNaN(v) || v <= 0)) {
      showToast('Preencha todos os parâmetros com valores positivos.'); return;
    }

    const payload = {
      pillars: pillars.map(p => ({
        tempId: p.id,
        x:      p.x,
        y:      p.y,
        label:  p.label
      })),
      walls: walls.map(w => ({
        startPillarTempId: w.startId,
        endPillarTempId:   w.endId,
        height:            wallHeight,
        thickness:         wallThickness
      })),
      vigaHeight,
      vigaWidth,
      brickLength,
      brickHeight,
      scaleMetresPerPixel: scale
    };

    btnCalculate.disabled = true;
    btnCalculate.textContent = '⏳ Calculando…';

    try {
      const res = await fetch(API_ENDPOINT, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify(payload)
      });

      if (!res.ok) {
        const err = await res.json();
        throw new Error(err.message || `HTTP ${res.status}`);
      }

      const data = await res.json();

      // Store result for results.html
      sessionStorage.setItem('calcResult', JSON.stringify(data));
      window.location.href = '/results.html';

    } catch (err) {
      showToast(`Erro: ${err.message}`, 'error');
      btnCalculate.disabled = false;
      btnCalculate.textContent = '⚙️ Calcular Materiais';
    }
  }

  // ═══════════════════════════════════════════ HELPERS ═════

  function getPillarById(id) {
    return pillars.find(p => p.id === id) || null;
  }

  function findNearestPillar(x, y, threshold) {
    let best = null;
    let bestDist = threshold;
    pillars.forEach(p => {
      const d = euclidean({ x, y }, p);
      if (d < bestDist) { bestDist = d; best = p; }
    });
    return best;
  }

  function euclidean(a, b) {
    return Math.sqrt((b.x - a.x) ** 2 + (b.y - a.y) ** 2);
  }

  function updateStats() {
    statPillars.textContent = pillars.length;
    statWalls.textContent   = walls.length;
  }

  function updateHint() {
    if (pillars.length === 0) {
      canvasHint.textContent = 'Clique para adicionar o primeiro pilar';
      canvasHint.style.opacity = '1';
    } else if (pillars.length === 1) {
      canvasHint.textContent = 'Adicione mais pilares e arraste entre eles para criar paredes';
      canvasHint.style.opacity = '1';
    } else if (walls.length === 0) {
      canvasHint.textContent = 'Arraste de um pilar para outro para criar uma parede';
      canvasHint.style.opacity = '1';
    } else {
      canvasHint.style.opacity = '0';
    }
  }

  let toastTimer = null;
  function showToast(msg, type = 'error') {
    toast.textContent = msg;
    toast.className   = `toast show${type === 'success' ? ' success' : ''}`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { toast.className = 'toast'; }, 3200);
  }

})();
