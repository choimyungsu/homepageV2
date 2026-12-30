/* =====================================================================
   Public site interactions — hero particle field (3D-ish canvas),
   mouse-reactive depth, tilt cards, scroll reveal, header, nav toggle.
   All effects degrade gracefully and respect data-effect flags.
   ===================================================================== */
(function () {
  'use strict';

  var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* ---------------------------------------------------- dark / light theme */
  (function () {
    var root = document.documentElement;
    var toggle = document.getElementById('themeToggle');

    function apply(theme) {
      if (theme === 'dark') root.setAttribute('data-theme', 'dark');
      else root.removeAttribute('data-theme');
      if (toggle) {
        toggle.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
        toggle.setAttribute('title', theme === 'dark' ? '라이트 모드로 전환' : '다크 모드로 전환');
      }
    }
    function current() {
      return root.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    }
    apply(current());
    if (toggle) {
      toggle.addEventListener('click', function () {
        var next = current() === 'dark' ? 'light' : 'dark';
        apply(next);
        try { localStorage.setItem('theme', next); } catch (e) {}
      });
    }
    // follow OS preference changes only when the user has not chosen explicitly
    if (window.matchMedia) {
      var mq = window.matchMedia('(prefers-color-scheme: dark)');
      var onChange = function (e) {
        var saved = null;
        try { saved = localStorage.getItem('theme'); } catch (err) {}
        if (!saved) apply(e.matches ? 'dark' : 'light');
      };
      if (mq.addEventListener) mq.addEventListener('change', onChange);
      else if (mq.addListener) mq.addListener(onChange);
    }
  })();

  /* ---------------------------------------------------- header state */
  var header = document.getElementById('siteHeader');
  if (header) {
    var onScroll = function () {
      if (window.scrollY > 24) header.classList.add('scrolled');
      else header.classList.remove('scrolled');
    };
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
  }

  /* ---------------------------------------------------- mobile nav */
  var navToggle = document.getElementById('navToggle');
  var siteNav = document.getElementById('siteNav');
  if (navToggle && siteNav) {
    navToggle.addEventListener('click', function () {
      siteNav.classList.toggle('open');
      navToggle.setAttribute('aria-expanded', siteNav.classList.contains('open') ? 'true' : 'false');
    });
    siteNav.addEventListener('click', function (e) {
      if (e.target.tagName === 'A') siteNav.classList.remove('open');
    });
  }

  /* ---------------------------------------------------- scroll reveal */
  var revealEls = document.querySelectorAll('.reveal');
  if (revealEls.length) {
    if ('IntersectionObserver' in window && !reduceMotion) {
      var io = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
          if (entry.isIntersecting) {
            entry.target.classList.add('in');
            io.unobserve(entry.target);
          }
        });
      }, { threshold: 0.12, rootMargin: '0px 0px -40px 0px' });
      revealEls.forEach(function (el) { io.observe(el); });
    } else {
      revealEls.forEach(function (el) { el.classList.add('in'); });
    }
  }

  /* ---------------------------------------------------- tilt cards (Vanilla-tilt style, no dependency) */
  var tiltEls = document.querySelectorAll('[data-tilt]');
  if (tiltEls.length && !reduceMotion) {
    tiltEls.forEach(function (el) {
      var maxTilt = parseFloat(el.getAttribute('data-tilt')) || 9;
      var raf = null, target = { rx: 0, ry: 0 }, current = { rx: 0, ry: 0 };

      function render() {
        current.rx += (target.rx - current.rx) * 0.16;
        current.ry += (target.ry - current.ry) * 0.16;
        el.style.transform = 'perspective(1000px) rotateX(' + current.rx.toFixed(2) + 'deg) rotateY(' + current.ry.toFixed(2) + 'deg) translateY(-4px)';
        if (Math.abs(target.rx - current.rx) > 0.05 || Math.abs(target.ry - current.ry) > 0.05) {
          raf = requestAnimationFrame(render);
        } else { raf = null; }
      }
      function kick() { if (!raf) raf = requestAnimationFrame(render); }

      el.addEventListener('mousemove', function (e) {
        var r = el.getBoundingClientRect();
        var px = (e.clientX - r.left) / r.width;
        var py = (e.clientY - r.top) / r.height;
        el.style.setProperty('--mx', (px * 100) + '%');
        el.style.setProperty('--my', (py * 100) + '%');
        target.ry = (px - 0.5) * maxTilt * 2;
        target.rx = -(py - 0.5) * maxTilt * 2;
        kick();
      });
      el.addEventListener('mouseleave', function () {
        target.rx = 0; target.ry = 0; kick();
      });
    });
  }

  /* ---------------------------------------------------- hero 3D particle field */
  var canvas = document.getElementById('heroCanvas');
  if (canvas && !reduceMotion) {
    var ctx = canvas.getContext('2d');
    var W = 0, H = 0, DPR = Math.min(window.devicePixelRatio || 1, 2);
    var particles = [], mouse = { x: 0.5, y: 0.5, tx: 0.5, ty: 0.5 };
    var shapes = []; // floating geometric rings/polylines

    function resize() {
      W = canvas.clientWidth; H = canvas.clientHeight;
      canvas.width = Math.floor(W * DPR); canvas.height = Math.floor(H * DPR);
      ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
    }

    function init() {
      resize();
      var count = Math.min(90, Math.max(36, Math.floor(W * H / 22000)));
      particles = [];
      for (var i = 0; i < count; i++) {
        particles.push({
          x: Math.random(), y: Math.random(), z: 0.3 + Math.random() * 0.7,
          vx: (Math.random() - 0.5) * 0.00035, vy: (Math.random() - 0.5) * 0.00035,
          r: 1 + Math.random() * 2.2, hue: Math.random() > 0.55 ? '125,211,252' : '147,197,253'
        });
      }
      shapes = [];
      for (var s = 0; s < 3; s++) {
        shapes.push({
          cx: 0.72 + (Math.random() - 0.5) * 0.2, cy: 0.42 + (Math.random() - 0.5) * 0.3,
          r: 90 + s * 55, rot: Math.random() * Math.PI, speed: (s % 2 ? 1 : -1) * (0.0006 + s * 0.0002),
          sides: 3 + s * 2, depth: 0.4 + s * 0.3
        });
      }
    }

    function draw() {
      ctx.clearRect(0, 0, W, H);
      mouse.x += (mouse.tx - mouse.x) * 0.05;
      mouse.y += (mouse.ty - mouse.y) * 0.05;
      var ox = (mouse.x - 0.5) * 60;   // parallax offset in px
      var oy = (mouse.y - 0.5) * 60;

      // floating polygon wireframes (gives the 3D "hologram" feel)
      shapes.forEach(function (sh, idx) {
        sh.rot += sh.speed;
        var cx = sh.cx * W + ox * sh.depth;
        var cy = sh.cy * H + oy * sh.depth;
        var rr = sh.r * (W / 1440) * 1.6;
        ctx.save();
        ctx.translate(cx, cy);
        ctx.rotate(sh.rot);
        ctx.beginPath();
        for (var i = 0; i < sh.sides; i++) {
          var a = (Math.PI * 2 / sh.sides) * i;
          var px = Math.cos(a) * rr, py = Math.sin(a) * rr * 0.72;
          if (i === 0) ctx.moveTo(px, py); else ctx.lineTo(px, py);
        }
        ctx.closePath();
        ctx.strokeStyle = 'rgba(125,211,252,' + (0.10 + idx * 0.05) + ')';
        ctx.lineWidth = 1.4;
        ctx.stroke();
        ctx.restore();
      });

      // particles + connecting lines
      for (var i = 0; i < particles.length; i++) {
        var p = particles[i];
        p.x += p.vx; p.y += p.vy;
        if (p.x < 0 || p.x > 1) p.vx *= -1;
        if (p.y < 0 || p.y > 1) p.vy *= -1;
        var px = p.x * W + ox * p.z;
        var py = p.y * H + oy * p.z;
        ctx.beginPath();
        ctx.arc(px, py, p.r * p.z, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(' + p.hue + ',' + (0.25 + p.z * 0.5) + ')';
        ctx.fill();
      }
      for (var a = 0; a < particles.length; a++) {
        for (var b = a + 1; b < particles.length; b++) {
          var p1 = particles[a], p2 = particles[b];
          var dx = (p1.x - p2.x) * W, dy = (p1.y - p2.y) * H;
          var d2 = dx * dx + dy * dy;
          if (d2 < 15000) {
            var alpha = (1 - d2 / 15000) * 0.18;
            ctx.beginPath();
            ctx.moveTo(p1.x * W + ox * p1.z, p1.y * H + oy * p1.z);
            ctx.lineTo(p2.x * W + ox * p2.z, p2.y * H + oy * p2.z);
            ctx.strokeStyle = 'rgba(125,211,252,' + alpha + ')';
            ctx.lineWidth = 0.7;
            ctx.stroke();
          }
        }
      }
      requestAnimationFrame(draw);
    }

    window.addEventListener('mousemove', function (e) {
      mouse.tx = e.clientX / window.innerWidth;
      mouse.ty = e.clientY / window.innerHeight;
    });
    window.addEventListener('resize', function () { resize(); });
    init();
    draw();

    // pause the animation when the hero is off-screen (saves CPU/battery)
    if ('IntersectionObserver' in window) {
      var heroEl = canvas.closest('.hero');
      if (heroEl) {
        var hidden = false;
        new IntersectionObserver(function (entries) {
          entries.forEach(function (en) {
            if (en.isIntersecting && hidden) { hidden = false; requestAnimationFrame(draw); }
            else if (!en.isIntersecting) hidden = true;
          });
        }, { threshold: 0 }).observe(heroEl);
        // stop the loop by checking visibility inside draw
        var origDraw = draw;
        draw = function () {
          if (hidden) return;
          origDraw();
        };
      }
    }
  }

  /* ---------------------------------------------------- pointer glow (subtle) */
  var glow = document.getElementById('cursorGlow');
  if (glow && !reduceMotion) {
    var gx = 0, gy = 0, cx = 0, cy = 0;
    window.addEventListener('mousemove', function (e) { gx = e.clientX; gy = e.clientY; });
    (function loop() {
      cx += (gx - cx) * 0.08; cy += (gy - cy) * 0.08;
      glow.style.transform = 'translate3d(' + (cx - 220) + 'px,' + (cy - 220) + 'px,0)';
      requestAnimationFrame(loop);
    })();
  }

  /* ---------------------------------------------------- counter animation for stats */
  var counters = document.querySelectorAll('[data-count]');
  if (counters.length && 'IntersectionObserver' in window && !reduceMotion) {
    var cio = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (!entry.isIntersecting) return;
        var el = entry.target;
        var raw = el.getAttribute('data-count') || '';
        var m = raw.match(/^([^\d]*)(\d[\d,.]*)(.*)$/);
        if (!m) { el.textContent = raw; cio.unobserve(el); return; }
        var prefix = m[1], numStr = m[2].replace(/,/g, ''), suffix = m[3];
        var target = parseFloat(numStr);
        if (isNaN(target)) { el.textContent = raw; cio.unobserve(el); return; }
        var decimals = (numStr.split('.')[1] || '').length;
        var start = performance.now(), dur = 1400;
        function tick(now) {
          var t = Math.min(1, (now - start) / dur);
          var eased = 1 - Math.pow(1 - t, 3);
          var val = target * eased;
          el.textContent = prefix + (decimals ? val.toFixed(decimals) : Math.round(val).toLocaleString('ko-KR')) + suffix;
          if (t < 1) requestAnimationFrame(tick); else el.textContent = raw;
        }
        requestAnimationFrame(tick);
        cio.unobserve(el);
      });
    }, { threshold: 0.4 });
    counters.forEach(function (el) { cio.observe(el); });
  }
})();
