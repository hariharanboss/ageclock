(() => {
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ────────────────────────────────────────────────────────────
  // 1. LIGHT / DARK THEME TOGGLE & PERSISTENCE
  // ────────────────────────────────────────────────────────────
  const rootEl = document.documentElement;
  const themeToggleBtn = document.getElementById("theme-toggle");
  const themeLabelEl = document.getElementById("theme-label");
  const metaThemeColor = document.getElementById("meta-theme-color");

  function applyTheme(theme, persist = false) {
    rootEl.setAttribute("data-theme", theme);
    if (themeLabelEl) themeLabelEl.textContent = theme === "dark" ? "Dark" : "Light";
    if (metaThemeColor) metaThemeColor.setAttribute("content", theme === "dark" ? "#050507" : "#f4f3ee");
    if (persist) {
      try {
        localStorage.setItem("ageclock-site-theme", theme);
      } catch {}
    }
  }

  applyTheme(rootEl.getAttribute("data-theme") === "dark" ? "dark" : "light", false);

  themeToggleBtn?.addEventListener("click", () => {
    const next = rootEl.getAttribute("data-theme") === "dark" ? "light" : "dark";
    applyTheme(next, true);
  });

  // ────────────────────────────────────────────────────────────
  // 2. MOBILE NAVIGATION DRAWER
  // ────────────────────────────────────────────────────────────
  const menuToggle = document.getElementById("menu-toggle");
  const mobileDrawer = document.getElementById("mobile-drawer");

  function closeDrawer() {
    if (!menuToggle || !mobileDrawer) return;
    menuToggle.setAttribute("aria-expanded", "false");
    mobileDrawer.hidden = true;
  }

  menuToggle?.addEventListener("click", () => {
    const isOpen = menuToggle.getAttribute("aria-expanded") === "true";
    menuToggle.setAttribute("aria-expanded", String(!isOpen));
    if (mobileDrawer) mobileDrawer.hidden = isOpen;
  });

  document.querySelectorAll(".m-nav-link").forEach((link) => {
    link.addEventListener("click", closeDrawer);
  });

  // ────────────────────────────────────────────────────────────
  // 3. SCROLL PROGRESS & STAGGERED REVEAL ANIMATIONS
  // ────────────────────────────────────────────────────────────
  const scrollFill = document.getElementById("scroll-fill");

  function updateScrollBar() {
    const sy = window.scrollY || 0;
    const max = document.documentElement.scrollHeight - window.innerHeight;
    const pct = max > 0 ? Math.min(100, (sy / max) * 100) : 0;
    if (scrollFill) scrollFill.style.width = `${pct.toFixed(2)}%`;
  }
  window.addEventListener("scroll", updateScrollBar, { passive: true });
  updateScrollBar();

  requestAnimationFrame(() => {
    document.querySelectorAll(".hero .line-inner, .hero .anim-line").forEach((el) => {
      el.classList.add("is-visible");
    });
  });

  const reveals = document.querySelectorAll(".reveal");
  if (!reducedMotion && "IntersectionObserver" in window) {
    const io = new IntersectionObserver(
      (entries, obs) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            obs.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.1 }
    );
    reveals.forEach((el) => io.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add("is-visible"));
  }

  // ────────────────────────────────────────────────────────────
  // 4. SECOND-ORDER SPRING PHYSICS FOR 3D HARDWARE RIGS (DESKTOP + MOBILE)
  // ────────────────────────────────────────────────────────────
  const heroRig = document.getElementById("hero-rig");
  const heroRim = document.getElementById("hero-rim");
  const studioBand = document.getElementById("showcase");
  const studioRig = document.getElementById("studio-rig");
  const studioRim = document.getElementById("studio-rim");

  let mx = 0;
  let my = 0;

  window.addEventListener("pointermove", (e) => {
    if (e.pointerType === "mouse") {
      mx = (e.clientX / window.innerWidth - 0.5) * 2;
      my = (e.clientY / window.innerHeight - 0.5) * 2;
    }
  });

  function createSpring(init) {
    return { val: init, vel: 0 };
  }

  function stepSpring(s, target, stiffness = 0.085, damping = 0.78) {
    const force = (target - s.val) * stiffness;
    s.vel = (s.vel + force) * damping;
    s.val += s.vel;
    return s.val;
  }

  const heroSpr = {
    rx: createSpring(4),
    ry: createSpring(-9),
    ty: createSpring(0)
  };
  let lastHeroTransform = "";
  let isInteractingHeroControls = false;

  const heroSwitcher = document.querySelector(".oled-switcher");
  heroSwitcher?.addEventListener("pointerenter", () => {
    isInteractingHeroControls = true;
  });
  heroSwitcher?.addEventListener("pointerleave", () => {
    isInteractingHeroControls = false;
  });

  const studioKeyframes = [
    { rx: 5, ry: -13, rz: -1.4, sc: 1.0 },
    { rx: -4, ry: 14, rz: 1.4, sc: 1.02 },
    { rx: 6, ry: -10, rz: -1, sc: 1.01 },
    { rx: 3, ry: 12, rz: 1, sc: 1.02 },
    { rx: 0, ry: 0, rz: 0, sc: 1.03 }
  ];

  const studioSpr = {
    rx: createSpring(5),
    ry: createSpring(-13),
    rz: createSpring(-1.4),
    sc: createSpring(1.0)
  };

  const lerp = (a, b, t) => a + (b - a) * t;
  let activeStep = 0;

  function tickPhysics() {
    if (!reducedMotion) {
      const isMobile = window.innerWidth <= 960;

      // Hero phone: pointer + scroll-linked 3D tilt (settled writes skipped so hit-testing stays rock-solid)
      if (heroRig) {
        const scrollShift = Math.min(window.scrollY / 520, 1);
        const rxTarget = (isMobile ? 2 : 5) - my * 4.5 + scrollShift * 6;
        const ryTarget = (isMobile ? -5 + scrollShift * 10 : -9 + mx * 7.5);
        const tyTarget = scrollShift * (isMobile ? -12 : -22);

        if (!isInteractingHeroControls) {
          const rx = stepSpring(heroSpr.rx, rxTarget);
          const ry = stepSpring(heroSpr.ry, ryTarget);
          const ty = stepSpring(heroSpr.ty, tyTarget);
          const nextTransform = `translateY(${ty.toFixed(2)}px) rotateX(${rx.toFixed(2)}deg) rotateY(${ry.toFixed(2)}deg)`;

          if (nextTransform !== lastHeroTransform) {
            lastHeroTransform = nextTransform;
            heroRig.style.transform = nextTransform;
            if (heroRim) {
              heroRim.style.background = `linear-gradient(${(120 + ry * 2.2).toFixed(0)}deg, rgba(255,255,255,0.1) 0%, transparent 34%)`;
            }
          }
        }
      }

      // Studio 3D rig: scroll-driven on desktop, active-step keyframe spring on mobile
      if (studioBand && studioRig) {
        let tgtRx = 0;
        let tgtRy = 0;
        let tgtRz = 0;
        let tgtSc = 1;

        if (!isMobile) {
          const rect = studioBand.getBoundingClientRect();
          const total = Math.max(studioBand.offsetHeight - window.innerHeight, 1);
          const p = Math.min(Math.max(-rect.top / total, 0), 1);

          const maxIdx = studioKeyframes.length - 1;
          const scaled = p * maxIdx;
          const i0 = Math.min(Math.floor(scaled), maxIdx);
          const i1 = Math.min(i0 + 1, maxIdx);
          const t = scaled - i0;
          const ease = t * t * (3 - 2 * t);

          const k0 = studioKeyframes[i0];
          const k1 = studioKeyframes[i1];

          tgtRx = lerp(k0.rx, k1.rx, ease) - my * 3.5;
          tgtRy = lerp(k0.ry, k1.ry, ease) + mx * 5.5;
          tgtRz = lerp(k0.rz, k1.rz, ease);
          tgtSc = lerp(k0.sc, k1.sc, ease);
        } else {
          const rect = studioBand.getBoundingClientRect();
          const scrollTilt = Math.max(-6, Math.min(6, (rect.top / window.innerHeight) * 6));
          const k = studioKeyframes[activeStep];
          tgtRx = k.rx * 0.5 + scrollTilt;
          tgtRy = k.ry * 0.45;
          tgtRz = k.rz * 0.5;
          tgtSc = 1.0;
        }

        const rx = stepSpring(studioSpr.rx, tgtRx);
        const ry = stepSpring(studioSpr.ry, tgtRy);
        const rz = stepSpring(studioSpr.rz, tgtRz);
        const sc = stepSpring(studioSpr.sc, tgtSc);

        studioRig.style.transform = `rotateX(${rx.toFixed(2)}deg) rotateY(${ry.toFixed(2)}deg) rotateZ(${rz.toFixed(2)}deg) scale(${sc.toFixed(3)})`;
        if (studioRim) {
          studioRim.style.background = `linear-gradient(${(120 + ry * 2.4).toFixed(0)}deg, rgba(255,255,255,0.1) 0%, transparent 34%)`;
        }
      }
    }
    requestAnimationFrame(tickPhysics);
  }
  requestAnimationFrame(tickPhysics);

  // Studio step observer + mobile tabs + touch swipe
  const steps = Array.from(document.querySelectorAll(".studio-step"));
  const slides = Array.from(document.querySelectorAll(".studio-slide"));
  const dots = Array.from(document.querySelectorAll(".s-dot"));
  const mobileStepTabs = Array.from(document.querySelectorAll(".m-step-tab"));
  const studioTouchArea = document.getElementById("studio-touch-area");

  let ignoreObserverUntil = 0;

  function setStep(idx) {
    const safeIdx = ((idx % steps.length) + steps.length) % steps.length;
    if (safeIdx === activeStep && slides[safeIdx]?.classList.contains("is-active")) return;
    activeStep = safeIdx;
    steps.forEach((s, i) => s.classList.toggle("is-active", i === safeIdx));
    slides.forEach((sl, i) => sl.classList.toggle("is-active", i === safeIdx));
    dots.forEach((d, i) => d.classList.toggle("is-active", i === safeIdx));
    mobileStepTabs.forEach((tb, i) => tb.classList.toggle("is-active", i === safeIdx));
  }

  function updateActiveStepFromScroll() {
    if (window.innerWidth <= 960 || performance.now() < ignoreObserverUntil || steps.length === 0) return;
    const focusY = window.innerHeight * 0.44;
    let bestIdx = 0;
    let bestDist = Infinity;
    steps.forEach((step, idx) => {
      const r = step.getBoundingClientRect();
      const center = r.top + r.height / 2;
      const dist = Math.abs(center - focusY);
      if (dist < bestDist) {
        bestDist = dist;
        bestIdx = idx;
      }
    });
    setStep(bestIdx);
  }

  window.addEventListener("scroll", updateActiveStepFromScroll, { passive: true });
  steps.forEach((s, idx) => s.addEventListener("click", () => {
    ignoreObserverUntil = performance.now() + 650;
    setStep(idx);
  }));
  mobileStepTabs.forEach((tb, idx) => tb.addEventListener("click", () => setStep(idx)));
  dots.forEach((d, idx) => {
    d.addEventListener("click", () => {
      ignoreObserverUntil = performance.now() + 650;
      setStep(idx);
      if (window.innerWidth > 960) {
        steps[idx]?.scrollIntoView({ behavior: "smooth", block: "center" });
      }
    });
  });

  if (studioTouchArea) {
    let sx = 0;
    studioTouchArea.addEventListener("touchstart", (e) => {
      sx = e.touches[0].clientX;
    }, { passive: true });
    studioTouchArea.addEventListener("touchend", (e) => {
      const dx = e.changedTouches[0].clientX - sx;
      if (Math.abs(dx) > 40) {
        setStep(activeStep + (dx < 0 ? 1 : -1));
      }
    }, { passive: true });
  }

  // ────────────────────────────────────────────────────────────
  // 5. ANALOG DIAL TICKS & 20 FPS CHRONOMETER MATH
  // ────────────────────────────────────────────────────────────
  const dialTicksGroup = document.getElementById("dial-ticks");
  const dialHand = document.getElementById("dial-hand");
  if (dialTicksGroup) {
    const ns = "http://www.w3.org/2000/svg";
    for (let i = 0; i < 60; i++) {
      const a = (i / 60) * Math.PI * 2;
      const major = i % 5 === 0;
      const r1 = major ? 31 : 33.5;
      const r2 = 36;
      const line = document.createElementNS(ns, "line");
      line.setAttribute("x1", (40 + Math.cos(a) * r1).toFixed(2));
      line.setAttribute("y1", (40 + Math.sin(a) * r1).toFixed(2));
      line.setAttribute("x2", (40 + Math.cos(a) * r2).toFixed(2));
      line.setAttribute("y2", (40 + Math.sin(a) * r2).toFixed(2));
      line.setAttribute("stroke", major ? "#787882" : "#a8a8b0");
      line.setAttribute("stroke-opacity", major ? "0.85" : "0.4");
      line.setAttribute("stroke-width", major ? "1.3" : "0.8");
      dialTicksGroup.appendChild(line);
    }
  }

  const heroReadoutWrap = document.getElementById("hero-readout-wrap");
  const heroMainEl = document.getElementById("hero-live-main");
  const heroSubEl = document.getElementById("hero-face-sub");
  const heroUnitEl = document.getElementById("hero-face-unit");
  let heroFace = "decimal";

  const heroFaceBtns = Array.from(document.querySelectorAll("[data-hero-face]"));
  heroFaceBtns.forEach((btn) => {
    btn.addEventListener("click", () => {
      heroFaceBtns.forEach((b) => b.classList.remove("is-on"));
      btn.classList.add("is-on");
      heroFace = btn.dataset.heroFace || "decimal";
      if (heroMainEl) {
        heroMainEl.classList.toggle("is-compact", heroFace !== "decimal");
      }
      tickClocks();
      if (heroReadoutWrap) {
        heroReadoutWrap.classList.add("is-switching");
        setTimeout(() => heroReadoutWrap.classList.remove("is-switching"), 180);
      }
    });
  });

  const calToggle = document.getElementById("cal-toggle");
  const calPopover = document.getElementById("cal-popover");
  const calPrevM = document.getElementById("cal-prev-m");
  const calNextM = document.getElementById("cal-next-m");
  const calMonthSel = document.getElementById("cal-month-sel");
  const calYearSel = document.getElementById("cal-year-sel");
  const calDaysEl = document.getElementById("cal-days");

  const dayInput = document.getElementById("sim-day");
  const monthInput = document.getElementById("sim-month");
  const yearInput = document.getElementById("sim-year");
  const simWidgetBox = document.getElementById("sim-widget-box");
  const simSub = document.getElementById("sim-subtitle");
  const simMain = document.getElementById("sim-main-readout");
  const simMeta = document.getElementById("sim-meta-readout");
  const simBeats = document.getElementById("sim-beats");
  const simOrbit = document.getElementById("sim-orbit");
  const simWeeks = document.getElementById("sim-weeks");
  const simMars = document.getElementById("sim-mars");
  let simFace = "decimal";
  let simState = { year: 2000, month: 1, day: 1 };
  let calView = { year: 2000, month: 1 };

  const MONTH_NAMES = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

  if (calMonthSel) {
    MONTH_NAMES.forEach((mName, idx) => {
      const opt = document.createElement("option");
      opt.value = String(idx + 1);
      opt.textContent = mName;
      calMonthSel.appendChild(opt);
    });
  }

  if (calYearSel) {
    for (let y = 2099; y >= 1900; y--) {
      const opt = document.createElement("option");
      opt.value = String(y);
      opt.textContent = String(y);
      calYearSel.appendChild(opt);
    }
  }

  function daysInMonth(year, month) {
    return new Date(year, month, 0).getDate();
  }

  function renderCalendarGrid() {
    if (!calDaysEl || !calMonthSel || !calYearSel) return;
    calMonthSel.value = String(calView.month);
    calYearSel.value = String(calView.year);

    const firstWeekday = new Date(calView.year, calView.month - 1, 1).getDay();
    const totalDays = daysInMonth(calView.year, calView.month);
    calDaysEl.innerHTML = "";

    for (let i = 0; i < firstWeekday; i++) {
      const empty = document.createElement("span");
      empty.className = "cal-day is-empty";
      calDaysEl.appendChild(empty);
    }

    for (let d = 1; d <= totalDays; d++) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "cal-day";
      btn.textContent = String(d);
      if (calView.year === simState.year && calView.month === simState.month && d === simState.day) {
        btn.classList.add("is-selected");
      }
      btn.addEventListener("click", () => {
        simState = { year: calView.year, month: calView.month, day: d };
        syncDobInputs("calendar");
        closeCalendar();
      });
      calDaysEl.appendChild(btn);
    }
  }

  function openCalendar() {
    if (!calPopover || !calToggle) return;
    calView = { year: simState.year, month: simState.month };
    renderCalendarGrid();
    calPopover.hidden = false;
    calToggle.setAttribute("aria-expanded", "true");
  }

  function closeCalendar() {
    if (!calPopover || !calToggle) return;
    calPopover.hidden = true;
    calToggle.setAttribute("aria-expanded", "false");
  }

  calToggle?.addEventListener("click", (e) => {
    e.stopPropagation();
    if (calPopover?.hidden) openCalendar();
    else closeCalendar();
  });

  calPopover?.addEventListener("click", (e) => e.stopPropagation());
  document.addEventListener("click", () => {
    if (calPopover && !calPopover.hidden) closeCalendar();
  });
  window.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && calPopover && !calPopover.hidden) closeCalendar();
  });

  calPrevM?.addEventListener("click", () => {
    calView.month -= 1;
    if (calView.month < 1) {
      calView.month = 12;
      calView.year = Math.max(1900, calView.year - 1);
    }
    renderCalendarGrid();
  });

  calNextM?.addEventListener("click", () => {
    calView.month += 1;
    if (calView.month > 12) {
      calView.month = 1;
      calView.year = Math.min(2099, calView.year + 1);
    }
    renderCalendarGrid();
  });

  calMonthSel?.addEventListener("change", () => {
    calView.month = Number(calMonthSel.value);
    renderCalendarGrid();
  });

  calYearSel?.addEventListener("change", () => {
    calView.year = Number(calYearSel.value);
    renderCalendarGrid();
  });

  function flashUpdatedReadouts() {
    [simMain, simBeats, simOrbit, simWeeks, simMars].forEach((el) => {
      if (!el) return;
      el.classList.remove("is-updated");
      void el.offsetWidth;
      el.classList.add("is-updated");
    });
  }

  function syncDobInputs(source) {
    const maxD = daysInMonth(simState.year, simState.month);
    if (simState.day > maxD) simState.day = maxD;
    if (simState.day < 1) simState.day = 1;

    if (source !== "day" && dayInput) dayInput.value = String(simState.day);
    if (source !== "month" && monthInput) monthInput.value = String(simState.month);
    if (source !== "year" && yearInput) yearInput.value = String(simState.year);
    if (calPopover && !calPopover.hidden) {
      calView = { year: simState.year, month: simState.month };
      renderCalendarGrid();
    }
    tickClocks();
    flashUpdatedReadouts();
  }

  dayInput?.addEventListener("input", () => {
    const v = parseInt(dayInput.value, 10);
    if (!Number.isNaN(v) && v >= 1 && v <= 31) {
      simState.day = Math.min(v, daysInMonth(simState.year, simState.month));
      syncDobInputs("day");
    }
  });
  dayInput?.addEventListener("blur", () => syncDobInputs("blur"));

  monthInput?.addEventListener("input", () => {
    const v = parseInt(monthInput.value, 10);
    if (!Number.isNaN(v) && v >= 1 && v <= 12) {
      simState.month = v;
      syncDobInputs("month");
    }
  });
  monthInput?.addEventListener("blur", () => syncDobInputs("blur"));

  yearInput?.addEventListener("input", () => {
    const raw = yearInput.value.trim();
    const v = parseInt(raw, 10);
    if (raw.length === 4 && !Number.isNaN(v) && v >= 1900 && v <= 2099) {
      simState.year = v;
      syncDobInputs("year");
    }
  });
  yearInput?.addEventListener("blur", () => {
    const v = parseInt(yearInput.value, 10);
    if (!Number.isNaN(v)) {
      simState.year = Math.max(1900, Math.min(2099, v));
    }
    syncDobInputs("blur");
  });

  document.querySelectorAll("[data-step-target]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = btn.dataset.stepTarget;
      const delta = Number(btn.dataset.stepDelta || 0);
      if (target === "day") {
        const maxD = daysInMonth(simState.year, simState.month);
        simState.day = ((simState.day - 1 + delta + maxD) % maxD) + 1;
      } else if (target === "month") {
        simState.month = ((simState.month - 1 + delta + 12) % 12) + 1;
      } else if (target === "year") {
        simState.year = Math.max(1900, Math.min(2099, simState.year + delta));
      }
      syncDobInputs("stepper");
    });
  });

  document.querySelectorAll("#sim-face-tabs .pill-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-face-tabs .pill-btn").forEach((b) => b.classList.remove("is-on"));
      btn.classList.add("is-on");
      simFace = btn.dataset.face;
      tickClocks();
      flashUpdatedReadouts();
    });
  });

  document.querySelectorAll("#sim-theme-tabs .pill-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-theme-tabs .pill-btn").forEach((b) => b.classList.remove("is-on"));
      btn.classList.add("is-on");
      if (simWidgetBox) {
        simWidgetBox.className = `widget-card theme-${btn.dataset.wtheme}`;
      }
    });
  });

  function computeAge(birth, now) {
    if (now < birth) {
      return {
        decimalYears: 0, years: 0, months: 0, days: 0, hours: 0, mins: 0, secs: 0, ms: 0,
        totalSeconds: 0, totalDays: 0, nextBdayDays: 0, nextBdayHours: 0, nextBdayMins: 0, nextBdaySecs: 0, turningAge: 1
      };
    }

    let completedYears = now.getFullYear() - birth.getFullYear();
    const md = now.getMonth() - birth.getMonth();
    if (md < 0 || (md === 0 && now.getDate() < birth.getDate())) completedYears--;

    const lastBday = new Date(birth.getFullYear() + completedYears, birth.getMonth(), birth.getDate());
    const nextBday = new Date(birth.getFullYear() + completedYears + 1, birth.getMonth(), birth.getDate());
    const decimalYears = completedYears + (now - lastBday) / Math.max(nextBday - lastBday, 1);

    let cursor = new Date(lastBday.getTime());
    let months = 0;
    while (true) {
      const nextMonth = new Date(cursor.getFullYear(), cursor.getMonth() + 1, cursor.getDate());
      if (nextMonth <= now) {
        months++;
        cursor = nextMonth;
      } else {
        break;
      }
    }

    let rem = now - cursor;
    const days = Math.floor(rem / 86400000);
    rem %= 86400000;
    const hours = Math.floor(rem / 3600000);
    rem %= 3600000;
    const mins = Math.floor(rem / 60000);
    rem %= 60000;
    const secs = Math.floor(rem / 1000);
    const ms = Math.floor(rem % 1000);

    const totalMs = now - birth;
    const totalSeconds = totalMs / 1000;
    const totalDays = Math.floor(totalMs / 86400000);

    let bRem = nextBday - now;
    const nextBdayDays = Math.floor(bRem / 86400000);
    bRem %= 86400000;
    const nextBdayHours = Math.floor(bRem / 3600000);
    bRem %= 3600000;
    const nextBdayMins = Math.floor(bRem / 60000);
    bRem %= 60000;
    const nextBdaySecs = Math.floor(bRem / 1000);

    return {
      decimalYears, years: completedYears, months, days, hours, mins, secs, ms,
      totalSeconds, totalDays, nextBdayDays, nextBdayHours, nextBdayMins, nextBdaySecs, turningAge: completedYears + 1
    };
  }

  const p2 = (n) => String(n).padStart(2, "0");
  const p3 = (n) => String(n).padStart(3, "0");
  const sampleDate = new Date(2000, 0, 1);

  function formatFace(m, face) {
    if (face === "decimal") {
      return { sub: "DECIMAL YEARS · 20 FPS", main: m.decimalYears.toFixed(9), meta: "YEARS ON EARTH" };
    }
    if (face === "breakdown") {
      return {
        sub: `${m.years}Y ${m.months}M ${m.days}D`,
        main: `${p2(m.hours)}:${p2(m.mins)}:${p2(m.secs)}.${p3(m.ms)}`,
        meta: "CALENDAR BREAKDOWN"
      };
    }
    if (face === "seconds") {
      return {
        sub: "ELAPSED SECONDS",
        main: `${Math.floor(m.totalSeconds).toLocaleString("en-US")}.${p3(m.ms)} s`,
        meta: "CONTINUOUS LIFE SECONDS"
      };
    }
    return {
      sub: `TURNING ${m.turningAge} IN`,
      main: `${m.nextBdayDays}d ${p2(m.nextBdayHours)}h ${p2(m.nextBdayMins)}m ${p2(m.nextBdaySecs)}s`,
      meta: "NEXT BIRTHDAY COUNTDOWN"
    };
  }

  function tickClocks() {
    const now = new Date();

    if (dialHand) {
      const secAngle = (now.getSeconds() + now.getMilliseconds() / 1000) * 6;
      dialHand.setAttribute("transform", `rotate(${secAngle.toFixed(2)} 40 40)`);
    }

    const hm = computeAge(sampleDate, now);
    const hf = formatFace(hm, heroFace);
    if (heroSubEl) heroSubEl.textContent = hf.sub;
    if (heroMainEl) heroMainEl.textContent = hf.main;
    if (heroUnitEl) heroUnitEl.textContent = hf.meta;

    const simBirth = new Date(simState.year, simState.month - 1, simState.day);
    simBirth.setFullYear(simState.year);
    const sm = computeAge(simBirth, now);
    const sf = formatFace(sm, simFace);
    if (simSub) simSub.textContent = sf.sub;
    if (simMain) simMain.textContent = sf.main;
    if (simMeta) simMeta.textContent = sf.meta;

    if (simBeats) simBeats.textContent = Math.floor(sm.totalSeconds * (80 / 60)).toLocaleString("en-US");
    if (simOrbit) simOrbit.textContent = `${((sm.totalSeconds * 29.78) / 1e9).toFixed(2)}B km`;
    if (simWeeks) {
      const weeks = Math.min(4680, Math.floor(sm.years * 52 + (sm.totalDays % 365) / 7));
      simWeeks.textContent = `${weeks.toLocaleString("en-US")} / 4,680`;
    }
    if (simMars) simMars.textContent = `${(sm.decimalYears / 1.8808476).toFixed(2)} yrs`;
  }

  tickClocks();
  setInterval(tickClocks, 50);

  // ────────────────────────────────────────────────────────────
  // 6. DRAGGABLE SCREEN FILMSTRIP & LIGHTBOX (WITH PREV/NEXT)
  // ────────────────────────────────────────────────────────────
  const screenItems = [
    { src: "screenshots/setup.png", title: "01 · Setup" },
    { src: "screenshots/clock_decimal.png", title: "02 · Decimal Years" },
    { src: "screenshots/clock_breakdown.png", title: "03 · Breakdown" },
    { src: "screenshots/clock_seconds.png", title: "04 · Big Seconds" },
    { src: "screenshots/clock_birthday.png", title: "05 · Next Birthday" },
    { src: "screenshots/widget.png", title: "06 · Home Widget" },
    { src: "screenshots/cosmic.png", title: "07 · Cosmic & Vitality" },
    { src: "screenshots/life_grid.png", title: "08 · Life in Weeks" },
    { src: "screenshots/milestones.png", title: "09 · Milestones" },
    { src: "screenshots/share_card.png", title: "10 · Story Export" }
  ];

  const track = document.getElementById("filmstrip-track");
  const prevBtn = document.getElementById("strip-prev");
  const nextBtn = document.getElementById("strip-next");
  const lightbox = document.getElementById("lightbox");
  const lightboxImg = document.getElementById("lightbox-img");
  const lightboxCap = document.getElementById("lightbox-caption");
  const lightboxClose = document.getElementById("lightbox-close");
  const lightboxPrev = document.getElementById("lightbox-prev");
  const lightboxNext = document.getElementById("lightbox-next");

  let lightboxIdx = 0;

  function showLightboxAt(idx) {
    lightboxIdx = ((idx % screenItems.length) + screenItems.length) % screenItems.length;
    const item = screenItems[lightboxIdx];
    if (!lightbox || !lightboxImg || !lightboxCap) return;
    lightboxImg.src = item.src;
    lightboxImg.alt = item.title;
    lightboxCap.textContent = item.title;
    lightbox.hidden = false;
  }

  function closeLightbox() {
    if (lightbox) lightbox.hidden = true;
  }

  lightboxClose?.addEventListener("click", closeLightbox);
  lightboxPrev?.addEventListener("click", () => showLightboxAt(lightboxIdx - 1));
  lightboxNext?.addEventListener("click", () => showLightboxAt(lightboxIdx + 1));
  lightbox?.addEventListener("click", (e) => {
    if (e.target === lightbox) closeLightbox();
  });

  window.addEventListener("keydown", (e) => {
    if (lightbox && !lightbox.hidden) {
      if (e.key === "Escape") closeLightbox();
      if (e.key === "ArrowLeft") showLightboxAt(lightboxIdx - 1);
      if (e.key === "ArrowRight") showLightboxAt(lightboxIdx + 1);
    }
  });

  if (track) {
    let isDown = false;
    let dragged = false;
    let startX = 0;
    let scrollStart = 0;

    screenItems.forEach((item, idx) => {
      const fig = document.createElement("figure");
      fig.className = "strip-item";

      const frame = document.createElement("div");
      frame.className = "strip-frame";

      const img = document.createElement("img");
      img.src = item.src;
      img.alt = item.title;
      img.loading = "lazy";
      frame.appendChild(img);

      const cap = document.createElement("figcaption");
      cap.className = "strip-cap mono";
      cap.textContent = item.title;

      fig.appendChild(frame);
      fig.appendChild(cap);

      fig.addEventListener("click", () => {
        if (!dragged) showLightboxAt(idx);
      });

      track.appendChild(fig);
    });

    track.addEventListener("pointerdown", (e) => {
      if (e.pointerType !== "mouse") return;
      isDown = true;
      dragged = false;
      startX = e.pageX;
      scrollStart = track.scrollLeft;
      track.classList.add("is-dragging");
    });

    window.addEventListener("pointermove", (e) => {
      if (!isDown) return;
      const dx = e.pageX - startX;
      if (Math.abs(dx) > 5) dragged = true;
      track.scrollLeft = scrollStart - dx;
    });

    window.addEventListener("pointerup", () => {
      if (!isDown) return;
      isDown = false;
      track.classList.remove("is-dragging");
    });

    prevBtn?.addEventListener("click", () => {
      track.scrollBy({ left: -260, behavior: "smooth" });
    });
    nextBtn?.addEventListener("click", () => {
      track.scrollBy({ left: 260, behavior: "smooth" });
    });
  }

  // ────────────────────────────────────────────────────────────
  // 7. COPY TOAST + GITHUB LATEST RELEASE HYDRATION
  // ────────────────────────────────────────────────────────────
  const toastEl = document.getElementById("toast");
  let toastTimer = null;

  function showToast(msg) {
    if (!toastEl) return;
    toastEl.textContent = msg;
    toastEl.classList.add("is-visible");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.remove("is-visible"), 2000);
  }

  document.querySelectorAll(".copy-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(btn.dataset.copy || "");
        showToast("Copied to clipboard");
      } catch {
        showToast("Copy unavailable");
      }
    });
  });

  async function hydrateLatestRelease() {
    try {
      const res = await fetch("https://api.github.com/repos/hariharanboss/ageclock/releases/latest", {
        headers: { Accept: "application/vnd.github+json" }
      });
      if (!res.ok) return;
      const rel = await res.json();
      if (!rel?.tag_name) return;

      const apk = (rel.assets || []).find((a) => a.name && a.name.endsWith(".apk"));
      const tag = rel.tag_name;
      const sizeMb = apk ? (apk.size / (1024 * 1024)).toFixed(1) : "14.2";

      const navVer = document.getElementById("nav-version");
      const heroBtn = document.getElementById("hero-download-btn");
      const heroMeta = document.getElementById("hero-apk-meta");
      const dlTag = document.getElementById("dl-release-tag");
      const dlTitle = document.getElementById("dl-release-title");
      const dlBtn = document.getElementById("dl-primary-btn");
      const dlLabel = document.getElementById("dl-btn-label");
      const dlNotes = document.getElementById("dl-release-notes-link");
      const dlFile = document.getElementById("dl-file-name");
      const dlSize = document.getElementById("dl-file-size");

      if (navVer) navVer.textContent = tag;
      if (dlTag) dlTag.textContent = `LATEST RELEASE · ${tag.toUpperCase()}`;
      if (dlTitle && rel.name) dlTitle.textContent = rel.name;
      if (dlNotes && rel.html_url) dlNotes.href = rel.html_url;

      if (apk) {
        if (heroBtn) heroBtn.href = apk.browser_download_url;
        if (heroMeta) heroMeta.textContent = `${tag} · ${sizeMb} MB`;
        if (dlBtn) dlBtn.href = apk.browser_download_url;
        if (dlLabel) dlLabel.textContent = `Download ${apk.name}`;
        if (dlFile) dlFile.textContent = apk.name;
        if (dlSize) dlSize.textContent = `${sizeMb} MB`;
        if (apk.digest && apk.digest.startsWith("sha256:")) {
          const sha = apk.digest.replace("sha256:", "");
          const shaEl = document.getElementById("dl-sha256");
          const shaBtn = document.querySelector(".checksum-card .copy-btn");
          if (shaEl) shaEl.textContent = sha;
          if (shaBtn) shaBtn.dataset.copy = sha;
        }
      }
    } catch {
      // Static fallback metadata remains active
    }
  }

  hydrateLatestRelease();
})();
