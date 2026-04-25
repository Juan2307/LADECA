const Flipbook = (() => {

  const TOTAL = 11;
  let current = 1;
  let goingBack = false;

  function _pages()   { return document.querySelectorAll('.fpage'); }
  function _dots()    { return document.querySelectorAll('.fp-dot'); }

  function _render() {
    _pages().forEach(p => {
      const n = Number.parseInt(p.dataset.page);
      p.classList.remove('active', 'back');
      if (n === current) {
        p.classList.add('active');
        if (goingBack) p.classList.add('back');
      }
    });
    _dots().forEach(d => {
      d.classList.toggle('active', Number.parseInt(d.dataset.dot) === current);
    });
    document.getElementById('fp-counter').textContent = `${current} / ${TOTAL}`;
    document.getElementById('fp-prev').disabled = current === 1;
    document.getElementById('fp-next').disabled = current === TOTAL;
  }

  function next() {
    if (current < TOTAL) { goingBack = false; current++; _render(); }
  }

  function prev() {
    if (current > 1) { goingBack = true; current--; _render(); }
  }

  function goTo(n) {
    goingBack = n < current;
    current = Math.min(Math.max(n, 1), TOTAL);
    _render();
  }

  function init() {
    const dotsEl = document.getElementById('fp-dots');
    if (!dotsEl) return;
    for (let i = 1; i <= TOTAL; i++) {
      const d = document.createElement('span');
      d.className = 'fp-dot' + (i === 1 ? ' active' : '');
      d.dataset.dot = i;
      d.title = `Página ${i}`;
      d.addEventListener('click', () => goTo(i));
      dotsEl.appendChild(d);
    }
    _render();
  }

  document.addEventListener('DOMContentLoaded', init);

  // Navegación con teclado cuando la pestaña está activa
  document.addEventListener('keydown', e => {
    if (!document.getElementById('tab-arquitectura')?.classList.contains('active')) return;
    if (e.key === 'ArrowRight') next();
    if (e.key === 'ArrowLeft')  prev();
  });

  return { next, prev, goTo };
})();
