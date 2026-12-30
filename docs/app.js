(() => {
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ────────────────────────────────────────────────────────────
  // 1. HOROLOGICAL DIAL & ESCAPEMENT CANVAS (SCROLL + REAL TIME)
  // ────────────────────────────────────────────────────────────
  const dialCanvas = document.getElementById("dial-canvas");
  const ctx = dialCanvas.getContext("2d");

  let vw = 0;
  let vh = 0;
  let scrollTarget = window.scrollY || 0;
  let scrollSmooth = scrollTarget;
  let pointerX = 0;
  let pointerY = 0;

  function resizeDial() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    vw = window.innerWidth;
    vh = window.innerHeight;
    dialCanvas.width = Math.floor(vw * dpr);
    dialCanvas.height = Math.floor(vh * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  resizeDial();
  window.addEventListener("resize", resizeDial);

  function drawHorologyDial() {
    scrollSmooth += (scrollTarget - scrollSmooth) * 0.085;
    ctx.clearRect(0, 0, vw, vh);

    const cx = vw * 0.72 + pointerX * 14;
    const cy = vh * 0.48 - scrollSmooth * 0.06 + pointerY * 10;
    const baseR = Math.min(vw, vh) * 0.56;
    const now = performance.now();
    const sweepAngle = reducedMotion ? 0 : (now * 0.00012 + scrollSmooth * 0.0005);

    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(sweepAngle);

    // Outer hairline ring
    ctx.strokeStyle = "rgba(255, 255, 255, 0.045)";
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.arc(0, 0, baseR, 0, Math.PI * 2);
    ctx.stroke();

    // 60 watchmaker tick marks
    for (let i = 0; i < 60; i++) {
      const a = (i / 60) * Math.PI * 2;
      const isMajor = i % 5 === 0;
      const rIn = baseR - (isMajor ? 14 : 6);
      const rOut = baseR;
      ctx.strokeStyle = isMajor ? "rgba(255, 255, 255, 0.1)" : "rgba(255, 255, 255, 0.04)";
      ctx.beginPath();
      ctx.moveTo(Math.cos(a) * rIn, Math.sin(a) * rIn);
      ctx.lineTo(Math.cos(a) * rOut, Math.sin(a) * rOut);
      ctx.stroke();
    }

    // Inner chronometer ring
    ctx.strokeStyle = "rgba(255, 77, 0, 0.08)";
    ctx.beginPath();
    ctx.arc(0, 0, baseR * 0.68, 0, Math.PI * 2);
    ctx.stroke();

    ctx.restore();
    requestAnimationFrame(drawHorologyDial);
  }
  requestAnimationFrame(drawHorologyDial);

  // ────────────────────────────────────────────────────────────
  // 2. REVEAL ANIMATIONS & PROGRESS LINE
  // ────────────────────────────────────────────────────────────
  const progressFill = document.getElementById("progress-fill");

  function onScroll() {
    scrollTarget = window.scrollY || 0;
    const max = document.documentElement.scrollHeight - window.innerHeight;
    const pct = max > 0 ? Math.min(100, (scrollTarget / max) * 100) : 0;
    if (progressFill) progressFill.style.width = `${pct.toFixed(2)}%`;
  }
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  const revealEls = document.querySelectorAll(".reveal-up, .reveal-scale");
  if (!reducedMotion && "IntersectionObserver" in window) {
    const revObserver = new IntersectionObserver(
      (entries, obs) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-revealed");
            obs.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.14 }
    );
    revealEls.forEach((el) => revObserver.observe(el));
  } else {
    revealEls.forEach((el) => el.classList.add("is-revealed"));
  }

  // ────────────────────────────────────────────────────────────
  // 3. SPRING-DAMPED 3D RIG PHYSICS (HERO + SCROLL STAGE)
  // ────────────────────────────────────────────────────────────
  const heroRig = document.getElementById("hero-rig");
  const heroSpec = document.getElementById("hero-specular");
  const stageSection = document.getElementById("showcase");
  const stageRig = document.getElementById("stage-rig");
  const stageSpec = document.getElementById("stage-specular");

  const chapters = Array.from(document.querySelectorAll(".chapter"));
  const slides = Array.from(document.querySelectorAll(".stage-img"));
  const railIndicator = document.getElementById("rail-indicator");
  const stepIndexEl = document.getElementById("stage-step-index");
  const stepNameEl = document.getElementById("stage-step-name");

  const stepMeta = [
    { name: "Clock Faces", rx: 5, ry: -14, rz: -1.5, sc: 1.0 },
    { name: "Home Screen Widget", rx: -3, ry: 14, rz: 1.5, sc: 1.02 },
    { name: "Cosmic & Vitality", rx: 6, ry: -10, rz: -1, sc: 1.01 },
    { name: "Life in Weeks", rx: 3, ry: 13, rz: 1, sc: 1.02 },
    { name: "Milestones & Stories", rx: 0, ry: 0, rz: 0, sc: 1.04 }
  ];

  let activeStep = 0;
  let heroState = { rx: 4, ry: -10 };
  let stageState = { rx: 5, ry: -14, rz: -1.5, sc: 1 };

  window.addEventListener("pointermove", (e) => {
    pointerX = (e.clientX / window.innerWidth - 0.5) * 2;
    pointerY = (e.clientY / window.innerHeight - 0.5) * 2;
  });

  function setStep(idx) {
    if (idx === activeStep && slides[idx]?.classList.contains("is-active")) return;
    activeStep = idx;
    chapters.forEach((c, i) => c.classList.toggle("is-active", i === idx));
    slides.forEach((s, i) => s.classList.toggle("is-active", i === idx));

    if (railIndicator) {
      railIndicator.style.transform = `translateY(${idx * 72}px)`;
    }
    if (stepIndexEl) stepIndexEl.textContent = `0${idx + 1} / 05`;
    if (stepNameEl) stepNameEl.textContent = stepMeta[idx].name;
  }

  function lerp(a, b, t) {
    return a + (b - a) * t;
  }

  function animate3DRigs() {
    if (!reducedMotion) {
      // Hero subtle spring tilt
      if (heroRig) {
        const targetHeroRx = 4 - pointerY * 5;
        const targetHeroRy = -10 + pointerX * 8;
        heroState.rx += (targetHeroRx - heroState.rx) * 0.1;
        heroState.ry += (targetHeroRy - heroState.ry) * 0.1;
        heroRig.style.transform = `rotateX(${heroState.rx.toFixed(2)}deg) rotateY(${heroState.ry.toFixed(2)}deg)`;
        if (heroSpec) {
          const shift = 115 + heroState.ry * 2;
          heroSpec.style.background = `linear-gradient(${shift.toFixed(0)}deg, rgba(255,255,255,0.11) 0%, transparent 34%, transparent 72%, rgba(255,255,255,0.04) 100%)`;
        }
      }

      // Sticky Scroll Stage spring interpolation
      if (stageSection && stageRig && window.innerWidth > 960) {
        const rect = stageSection.getBoundingClientRect();
        const total = Math.max(stageSection.offsetHeight - window.innerHeight, 1);
        const p = Math.min(Math.max(-rect.top / total, 0), 1);

        const maxIdx = stepMeta.length - 1;
        const scaled = p * maxIdx;
        const i0 = Math.min(Math.floor(scaled), maxIdx);
        const i1 = Math.min(i0 + 1, maxIdx);
        const t = scaled - i0;
        const ease = t * t * (3 - 2 * t);

        const m0 = stepMeta[i0];
        const m1 = stepMeta[i1];

        const tgtRx = lerp(m0.rx, m1.rx, ease) - pointerY * 3.5;
        const tgtRy = lerp(m0.ry, m1.ry, ease) + pointerX * 5.5;
        const tgtRz = lerp(m0.rz, m1.rz, ease);
        const tgtSc = lerp(m0.sc, m1.sc, ease);

        stageState.rx += (tgtRx - stageState.rx) * 0.1;
        stageState.ry += (tgtRy - stageState.ry) * 0.1;
        stageState.rz += (tgtRz - stageState.rz) * 0.1;
        stageState.sc += (tgtSc - stageState.sc) * 0.1;

        stageRig.style.transform = `rotateX(${stageState.rx.toFixed(2)}deg) rotateY(${stageState.ry.toFixed(2)}deg) rotateZ(${stageState.rz.toFixed(2)}deg) scale(${stageState.sc.toFixed(3)})`;
        if (stageSpec) {
          const sShift = 120 + stageState.ry * 2.2;
          stageSpec.style.background = `linear-gradient(${sShift.toFixed(0)}deg, rgba(255,255,255,0.11) 0%, transparent 32%, transparent 72%, rgba(255,255,255,0.04) 100%)`;
        }
      } else if (stageRig) {
        stageRig.style.transform = "none";
      }
    }
    requestAnimationFrame(animate3DRigs);
  }
  requestAnimationFrame(animate3DRigs);

  const chapterObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          setStep(Number(entry.target.dataset.step || 0));
        }
      });
    },
    { threshold: 0.5, rootMargin: "-10% 0px -15% 0px" }
  );
  chapters.forEach((ch) => chapterObserver.observe(ch));
  chapters.forEach((ch, idx) => ch.addEventListener("click", () => setStep(idx)));

  // ────────────────────────────────────────────────────────────
  // 4. REAL-TIME 20 FPS CHRONOMETER ENGINE (HERO + SANDBOX)
  // ────────────────────────────────────────────────────────────
  const heroMainEl = document.getElementById("hero-live-main");
  const heroSubEl = document.getElementById("hero-face-sub");
  const heroUnitEl = document.getElementById("hero-face-unit");
  let heroFace = "decimal";

  document.querySelectorAll("[data-hero-face]").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("[data-hero-face]").forEach((b) => b.classList.remove("is-active"));
      btn.classList.add("is-active");
      heroFace = btn.dataset.heroFace;
      if (heroMainEl) {
        heroMainEl.classList.toggle("is-compact", heroFace === "breakdown" || heroFace === "birthday");
      }
    });
  });

  const dobInput = document.getElementById("sim-dob");
  const simWidgetBox = document.getElementById("sim-widget-box");
  const simSub = document.getElementById("sim-subtitle");
  const simMain = document.getElementById("sim-main-readout");
  const simMeta = document.getElementById("sim-meta-readout");
  const simBeats = document.getElementById("sim-beats");
  const simOrbit = document.getElementById("sim-orbit");
  const simWeeks = document.getElementById("sim-weeks");
  const simMars = document.getElementById("sim-mars");
  let simFace = "decimal";

  document.querySelectorAll("#sim-face-tabs .tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-face-tabs .tab-btn").forEach((b) => b.classList.remove("is-active"));
      btn.classList.add("is-active");
      simFace = btn.dataset.face;
    });
  });

  document.querySelectorAll("#sim-theme-tabs .tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-theme-tabs .tab-btn").forEach((b) => b.classList.remove("is-active"));
      btn.classList.add("is-active");
      if (simWidgetBox) {
        simWidgetBox.className = `widget-shell theme-${btn.dataset.wtheme}`;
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
      return {
        sub: "DECIMAL YEARS · 20 FPS",
        main: m.decimalYears.toFixed(9),
        meta: "YEARS ON EARTH"
      };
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

  function tick() {
    const now = new Date();
    const hm = computeAge(sampleDate, now);
    const hf = formatFace(hm, heroFace);
    if (heroSubEl) heroSubEl.textContent = hf.sub;
    if (heroMainEl) heroMainEl.textContent = hf.main;
    if (heroUnitEl) heroUnitEl.textContent = hf.meta;

    let simBirth = sampleDate;
    if (dobInput && dobInput.value) {
      const parts = dobInput.value.split("-").map(Number);
      if (parts.length === 3 && !parts.some(Number.isNaN)) {
        simBirth = new Date(parts[0], parts[1] - 1, parts[2]);
      }
    }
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

  tick();
  setInterval(tick, 50);

  // ────────────────────────────────────────────────────────────
  // 5. 3D PERSPECTIVE SCREENSHOT DECK & LIGHTBOX
  // ────────────────────────────────────────────────────────────
  const deckData = [
    { src: "screenshots/setup.png", title: "Setup & Birth Date Picker" },
    { src: "screenshots/clock_decimal.png", title: "Decimal Years (9-Decimal Precision)" },
    { src: "screenshots/clock_breakdown.png", title: "Calendar Age Breakdown" },
    { src: "screenshots/clock_seconds.png", title: "Big Seconds (20 FPS)" },
    { src: "screenshots/clock_birthday.png", title: "Next Birthday Countdown" },
    { src: "screenshots/widget.png", title: "Live Home Screen Widget" },
    { src: "screenshots/cosmic.png", title: "Cosmic & Biological Vitality" },
    { src: "screenshots/life_grid.png", title: "90-Year Life in Weeks Grid" },
    { src: "screenshots/milestones.png", title: "Chronological Life Milestones" },
    { src: "screenshots/share_card.png", title: "Shareable Story Cards" }
  ];

  const deckStage = document.getElementById("deck-stage");
  const deckCaption = document.getElementById("deck-caption");
  const deckPrev = document.getElementById("deck-prev");
  const deckNext = document.getElementById("deck-next");
  const lightbox = document.getElementById("lightbox");
  const lightboxImg = document.getElementById("lightbox-img");
  const lightboxCap = document.getElementById("lightbox-caption");
  const lightboxClose = document.getElementById("lightbox-close");

  let deckIdx = 1;

  function openLightbox(item) {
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
  lightbox?.addEventListener("click", (e) => {
    if (e.target === lightbox) closeLightbox();
  });
  window.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeLightbox();
  });

  if (deckStage) {
    const cards = deckData.map((item, i) => {
      const card = document.createElement("div");
      card.className = "deck-card";
      const img = document.createElement("img");
      img.src = item.src;
      img.alt = item.title;
      img.loading = "lazy";
      card.appendChild(img);

      card.addEventListener("click", () => {
        if (deckIdx === i) openLightbox(item);
        else {
          deckIdx = i;
          renderDeck();
        }
      });

      deckStage.appendChild(card);
      return card;
    });

    function renderDeck() {
      const stepX = window.innerWidth < 680 ? 115 : 168;
      cards.forEach((card, i) => {
        const offset = i - deckIdx;
        const abs = Math.abs(offset);
        const clamped = Math.max(-3, Math.min(3, offset));
        const tx = clamped * stepX;
        const tz = -abs * 130;
        const ry = clamped * -18;
        const sc = Math.max(0.64, 1 - abs * 0.12);
        const op = abs > 3 ? 0 : Math.max(0.24, 1 - abs * 0.24);

        card.style.transform = `translateX(${tx}px) translateZ(${tz}px) rotateY(${ry}deg) scale(${sc})`;
        card.style.opacity = String(op);
        card.style.zIndex = String(20 - abs);
        card.style.pointerEvents = abs > 3 ? "none" : "auto";
        card.classList.toggle("is-center", offset === 0);
      });

      if (deckCaption) {
        deckCaption.textContent = `${p2(deckIdx + 1)} / ${deckData.length} · ${deckData[deckIdx].title}`;
      }
    }

    const moveDeck = (delta) => {
      deckIdx = (deckIdx + delta + deckData.length) % deckData.length;
      renderDeck();
    };

    deckPrev?.addEventListener("click", () => moveDeck(-1));
    deckNext?.addEventListener("click", () => moveDeck(1));
    deckStage.addEventListener("keydown", (e) => {
      if (e.key === "ArrowLeft") moveDeck(-1);
      if (e.key === "ArrowRight") moveDeck(1);
    });

    window.addEventListener("resize", renderDeck);
    renderDeck();
  }

  // ────────────────────────────────────────────────────────────
  // 6. COPY TOAST + GITHUB LATEST RELEASE HYDRATION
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

  document.querySelectorAll(".copy-chip").forEach((btn) => {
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
          const shaBtn = document.querySelector(".sha-panel .copy-chip");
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
