/* Torn-paper edges for the collage pieces, and VS Code style save-file blocks.
   The "random" tears use a fixed seed per piece, so every run (and the PDF) looks the same. */

function seededRandom(seed) {
  let t = seed >>> 0;
  return function () {
    t += 0x6D2B79F5;
    let r = Math.imul(t ^ (t >>> 15), 1 | t);
    r ^= r + Math.imul(r ^ (r >>> 7), 61 | r);
    return ((r ^ (r >>> 14)) >>> 0) / 4294967296;
  };
}

/* A polygon that follows the box edges with small random bites taken out (a torn edge). */
function tornClipPath(w, h, amp, step, seed, edges) {
  const rand = seededRandom(seed);
  const pts = [];
  const jag = (on) => (on ? rand() * amp : 0);
  const top = edges.includes("t"), right = edges.includes("r"),
        bottom = edges.includes("b"), left = edges.includes("l");
  for (let x = 0; x < w; x += step * (0.6 + rand() * 0.8)) pts.push([x, jag(top)]);
  for (let y = 0; y < h; y += step * (0.6 + rand() * 0.8)) pts.push([w - jag(right), y]);
  for (let x = w; x > 0; x -= step * (0.6 + rand() * 0.8)) pts.push([x, h - jag(bottom)]);
  for (let y = h; y > 0; y -= step * (0.6 + rand() * 0.8)) pts.push([jag(left), y]);
  return "polygon(" + pts.map(p => p[0].toFixed(1) + "px " + p[1].toFixed(1) + "px").join(",") + ")";
}

function tearAll() {
  document.querySelectorAll("[data-torn]").forEach((el, i) => {
    const w = el.offsetWidth, h = el.offsetHeight;
    if (!w || !h) return;
    const amp = parseFloat(el.dataset.amp || "9");
    const step = parseFloat(el.dataset.step || "14");
    const seed = parseInt(el.dataset.seed || String(17 + i * 31), 10);
    const edges = el.dataset.torn || "trbl";
    el.style.clipPath = tornClipPath(w, h, amp, step, seed, edges);
  });
}

/* Save-file lines: line numbers, record type in purple, | in gray, numbers in green. */
function colorSaveFiles() {
  document.querySelectorAll("pre.savefile").forEach(pre => {
    const start = parseInt(pre.dataset.start || "1", 10);
    const lines = pre.textContent.replace(/^\n+|\n+$/g, "").split("\n");
    const esc = s => s.replace(/&/g, "&amp;").replace(/</g, "&lt;");
    const rows = lines.map((line, i) => {
      const parts = line.split("|").map((part, j) => {
        if (j === 0) return '<span class="sf-key">' + esc(part) + "</span>";
        if (/^\d+$/.test(part)) return '<span class="sf-num">' + part + "</span>";
        return esc(part);
      });
      return '<tr><td class="hljs-ln-numbers">' + (start + i) + '</td><td class="hljs-ln-code">' +
             parts.join('<span class="sf-bar">|</span>') + "</td></tr>";
    });
    pre.innerHTML = '<code class="hljs"><table class="hljs-ln"><tbody>' + rows.join("") + "</tbody></table></code>";
    pre.classList.add("vscode");
  });
}
