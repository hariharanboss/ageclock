(() => {
  const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ────────────────────────────────────────────────────────────
  // 1. FULLSCREEN 3D STARFIELD & ORBITAL RINGS CANVAS
  // ────────────────────────────────────────────────────────────
  const canvas = document.getElementById("cosmic-canvas");
  const ctx = canvas.getContext("2d");

  let width = 0;
  let height = 0;
  let scrollY = window.scrollY || 0;
  let targetScrollY = scrollY;
  let mouseX = 0;
  let mouseY = 0;

  const STAR_COUNT = 240;
  const stars = Array.from({ length: STAR_COUNT }, () => ({
    x: (Math.random() - 0.5) * 2400,
    y: (Math.random() - 0.5) * 2400,
    z: Math.random() * 1800 + 80,
    color:
      Math.random() > 0.82
        ? "#00e5ff"
        : Math.random() > 0.65
          ? "#9d4edd"
          : Math.random() > 0.5
            ? "#06d6a0"
            : "#e6edf7"
  }));

  function resizeCanvas() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    width = window.innerWidth;
    height = window.innerHeight;
    canvas.width = Math.floor(width * dpr);
    canvas.height = Math.floor(height * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  resizeCanvas();
  window.addEventListener("resize", resizeCanvas);

  function renderCanvas() {
    scrollY += (targetScrollY - scrollY) * 0.08;
    const scrollDelta = targetScrollY - scrollY;
    const speed = prefersReducedMotion ? 0.25 : 0.7 + Math.min(Math.abs(scrollDelta) * 0.08, 12);

    ctx.clearRect(0, 0, width, height);

    const cx = width * 0.5 + mouseX * 26;
    const cy = height * 0.5 + mouseY * 18;
    const fov = 560;

    // Subtle 3D tilted orbital ellipses rotating with scroll
    const scrollAngle = scrollY * 0.0007;
    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(scrollAngle * 0.35);
    ctx.strokeStyle = "rgba(0, 229, 255, 0.06)";
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.ellipse(0, 0, Math.min(width, 900) * 0.45, Math.min(width, 900) * 0.16, 0.28, 0, Math.PI * 2);
    ctx.stroke();

    ctx.strokeStyle = "rgba(157, 78, 221, 0.07)";
    ctx.beginPath();
    ctx.ellipse(0, 0, Math.min(width, 900) * 0.58, Math.min(width, 900) * 0.22, -0.35, 0, Math.PI * 2);
    ctx.stroke();
    ctx.restore();

    for (let i = 0; i < stars.length; i++) {
      const s = stars[i];
      s.z -= speed;
      if (s.z <= 12) {
        s.z = 1880;
        s.x = (Math.random() - 0.5) * 2400;
        s.y = (Math.random() - 0.5) * 2400;
      }

      const scale = fov / s.z;
      const sx = cx + s.x * scale;
      const sy = cy + (s.y - scrollY * 0.22) * scale;

      if (sx < -40 || sx > width + 40 || sy < -40 || sy > height + 40) continue;

      const size = Math.max(0.6, (1 - s.z / 1900) * 2.8);
      const alpha = Math.min(0.95, (1 - s.z / 1900) * 1.15);

      ctx.globalAlpha = alpha;
      ctx.fillStyle = s.color;
      ctx.beginPath();
      ctx.arc(sx, sy, size, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.globalAlpha = 1;

    requestAnimationFrame(renderCanvas);
  }
  requestAnimationFrame(renderCanvas);

  // ────────────────────────────────────────────────────────────
  // 2. HERO 3D POINTER PARALLAX + SCROLL PROGRESS BAR
  // ────────────────────────────────────────────────────────────
  const heroTiltCard = document.getElementById("hero-tilt-card");
  const progressBar = document.getElementById("scroll-progress-bar");

  window.addEventListener("pointermove", (e) => {
    mouseX = (e.clientX / window.innerWidth - 0.5) * 2;
    mouseY = (e.clientY / window.innerHeight - 0.5) * 2;

    if (heroTiltCard && !prefersReducedMotion) {
      const rx = 6 - mouseY * 7;
      const ry = -12 + mouseX * 10;
      heroTiltCard.style.transform = `rotateY(${ry.toFixed(2)}deg) rotateX(${rx.toFixed(2)}deg)`;
    }
  });

  function updateScrollProgress() {
    targetScrollY = window.scrollY || 0;
    const maxScroll = document.documentElement.scrollHeight - window.innerHeight;
    const pct = maxScroll > 0 ? Math.min(100, (targetScrollY / maxScroll) * 100) : 0;
    if (progressBar) progressBar.style.width = `${pct.toFixed(2)}%`;
  }
  window.addEventListener("scroll", updateScrollProgress, { passive: true });
  updateScrollProgress();

  // ────────────────────────────────────────────────────────────
  // 3. STICKY 3D SCROLL NARRATIVE CHOREOGRAPHY
  // ────────────────────────────────────────────────────────────
  const stageSection = document.getElementById("journey");
  const phoneRig = document.getElementById("scroll-phone-rig");
  const chapters = Array.from(document.querySelectorAll(".chapter-card"));
  const slides = Array.from(document.querySelectorAll(".stage-slide"));
  const dots = Array.from(document.querySelectorAll(".stage-dot"));
  const tagAText = document.getElementById("stage-tag-a-text");
  const tagBText = document.getElementById("stage-tag-b-text");

  const chapterKeyframes = [
    { rx: 6, ry: -16, rz: -1.5, scale: 1.0, tagA: "20 FPS · 50ms", tagB: "9 DECIMALS" },
    { rx: -4, ry: 15, rz: 1.5, scale: 1.03, tagA: "HOME WIDGET", tagB: "4 THEMES" },
    { rx: 7, ry: -11, rz: -1, scale: 1.01, tagA: "29.78 km/s ORBIT", tagB: "230 km/s GALAXY" },
    { rx: 4, ry: 14, rz: 1, scale: 1.02, tagA: "52 WEEKS / YR", tagB: "6 LIFE ERAS" },
    { rx: 0, ry: 0, rz: 0, scale: 1.05, tagA: "9:16 & 1:1 PNG", tagB: "37+ MILESTONES" }
  ];

  let activeChapter = 0;

  function setChapter(idx) {
    if (idx === activeChapter && slides[idx]?.classList.contains("is-visible")) return;
    activeChapter = idx;
    chapters.forEach((c, i) => c.classList.toggle("is-active", i === idx));
    slides.forEach((s, i) => s.classList.toggle("is-visible", i === idx));
    dots.forEach((d, i) => d.classList.toggle("is-active", i === idx));
    const kf = chapterKeyframes[idx];
    if (tagAText) tagAText.textContent = kf.tagA;
    if (tagBText) tagBText.textContent = kf.tagB;
  }

  function lerp(a, b, t) {
    return a + (b - a) * t;
  }

  function updateStage3D() {
    if (stageSection && phoneRig && window.innerWidth > 960 && !prefersReducedMotion) {
      const rect = stageSection.getBoundingClientRect();
      const totalTravel = Math.max(stageSection.offsetHeight - window.innerHeight, 1);
      const passed = Math.min(Math.max(-rect.top / totalTravel, 0), 1);

      const segmentCount = chapterKeyframes.length - 1;
      const exactIdx = passed * segmentCount;
      const i0 = Math.min(Math.floor(exactIdx), segmentCount);
      const i1 = Math.min(i0 + 1, segmentCount);
      const localT = exactIdx - i0;
      const eased = localT * localT * (3 - 2 * localT);

      const k0 = chapterKeyframes[i0];
      const k1 = chapterKeyframes[i1];

      const rx = lerp(k0.rx, k1.rx, eased) - mouseY * 4;
      const ry = lerp(k0.ry, k1.ry, eased) + mouseX * 6;
      const rz = lerp(k0.rz, k1.rz, eased);
      const sc = lerp(k0.scale, k1.scale, eased);

      phoneRig.style.transform = `rotateX(${rx.toFixed(2)}deg) rotateY(${ry.toFixed(2)}deg) rotateZ(${rz.toFixed(2)}deg) scale(${sc.toFixed(3)})`;
    } else if (phoneRig) {
      phoneRig.style.transform = "none";
    }
    requestAnimationFrame(updateStage3D);
  }
  requestAnimationFrame(updateStage3D);

  // IntersectionObserver determines active chapter
  const chapterObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const idx = Number(entry.target.dataset.chapter || 0);
          setChapter(idx);
        }
      });
    },
    { threshold: 0.52, rootMargin: "-10% 0px -15% 0px" }
  );
  chapters.forEach((card) => chapterObserver.observe(card));

  chapters.forEach((card, idx) => {
    card.addEventListener("click", () => setChapter(idx));
  });
  dots.forEach((dot, idx) => {
    dot.addEventListener("click", () => {
      setChapter(idx);
      chapters[idx]?.scrollIntoView({ behavior: "smooth", block: "center" });
    });
  });

  // ────────────────────────────────────────────────────────────
  // 4. LIVE 20 FPS AGE CLOCK & SANDBOX ENGINE
  // ────────────────────────────────────────────────────────────
  const heroYearsEl = document.getElementById("hero-live-years");
  const heroDaysEl = document.getElementById("hero-live-days");
  const heroBeatsEl = document.getElementById("hero-live-beats");
  const heroSolarEl = document.getElementById("hero-solar-km");

  const dobInput = document.getElementById("sim-dob");
  const simWidgetBox = document.getElementById("sim-widget-box");
  const simSubtitle = document.getElementById("sim-subtitle");
  const simMain = document.getElementById("sim-main-readout");
  const simMeta = document.getElementById("sim-meta-readout");
  const simBeats = document.getElementById("sim-beats");
  const simOrbit = document.getElementById("sim-orbit");
  const simWeeks = document.getElementById("sim-weeks");
  const simMars = document.getElementById("sim-mars");

  let currentFace = "decimal";

  document.querySelectorAll("#sim-face-tabs .seg-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-face-tabs .seg-btn").forEach((b) => b.classList.remove("is-active"));
      btn.classList.add("is-active");
      currentFace = btn.dataset.face;
    });
  });

  document.querySelectorAll("#sim-theme-tabs .seg-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#sim-theme-tabs .seg-btn").forEach((b) => b.classList.remove("is-active"));
      btn.classList.add("is-active");
      if (simWidgetBox) {
        simWidgetBox.className = `widget-preview theme-${btn.dataset.wtheme}`;
      }
    });
  });

  function computeAgeMetrics(birthDate, now) {
    if (now < birthDate) {
      return {
        decimalYears: 0,
        years: 0,
        months: 0,
        days: 0,
        hours: 0,
        mins: 0,
        secs: 0,
        ms: 0,
        totalSeconds: 0,
        totalDays: 0,
        nextBdayDays: 0,
        nextBdayHours: 0,
        nextBdayMins: 0,
        nextBdaySecs: 0,
        turningAge: 1
      };
    }

    // Exact fractional year matching AgeCalculator.kt
    let completedYears = now.getFullYear() - birthDate.getFullYear();
    const mDiff = now.getMonth() - birthDate.getMonth();
    if (mDiff < 0 || (mDiff === 0 && now.getDate() < birthDate.getDate())) {
      completedYears--;
    }

    const lastBday = new Date(
      birthDate.getFullYear() + completedYears,
      birthDate.getMonth(),
      birthDate.getDate(),
      0,
      0,
      0,
      0
    );
    const nextBday = new Date(
      birthDate.getFullYear() + completedYears + 1,
      birthDate.getMonth(),
      birthDate.getDate(),
      0,
      0,
      0,
      0
    );
    const yearMs = nextBday - lastBday;
    const elapsedInYear = now - lastBday;
    const decimalYears = completedYears + (yearMs > 0 ? elapsedInYear / yearMs : 0);

    // Breakdown
    let cursor = new Date(lastBday.getTime());
    let months = 0;
    while (true) {
      const candidate = new Date(cursor.getFullYear(), cursor.getMonth() + 1, cursor.getDate());
      if (candidate <= now) {
        months++;
        cursor = candidate;
      } else {
        break;
      }
    }
    let remMs = now - cursor;
    const days = Math.floor(remMs / 86400000);
    remMs %= 86400000;
    const hours = Math.floor(remMs / 3600000);
    remMs %= 3600000;
    const mins = Math.floor(remMs / 60000);
    remMs %= 60000;
    const secs = Math.floor(remMs / 1000);
    const ms = Math.floor(remMs % 1000);

    const totalMs = now - birthDate;
    const totalSeconds = totalMs / 1000;
    const totalDays = Math.floor(totalMs / 86400000);

    // Next Birthday Countdown
    let bdayRem = nextBday - now;
    const nextBdayDays = Math.floor(bdayRem / 86400000);
    bdayRem %= 86400000;
    const nextBdayHours = Math.floor(bdayRem / 3600000);
    bdayRem %= 3600000;
    const nextBdayMins = Math.floor(bdayRem / 60000);
    bdayRem %= 60000;
    const nextBdaySecs = Math.floor(bdayRem / 1000);

    return {
      decimalYears,
      years: completedYears,
      months,
      days,
      hours,
      mins,
      secs,
      ms,
      totalSeconds,
      totalDays,
      nextBdayDays,
      nextBdayHours,
      nextBdayMins,
      nextBdaySecs,
      turningAge: completedYears + 1
    };
  }

  const sampleBirth = new Date(2000, 0, 1, 0, 0, 0, 0);

  function pad2(n) {
    return String(n).padStart(2, "0");
  }

  function pad3(n) {
    return String(n).padStart(3, "0");
  }

  function tickClocks() {
    const now = new Date();

    // Hero live demo (2000-01-01 sample)
    const heroStats = computeAgeMetrics(sampleBirth, now);
    if (heroYearsEl) heroYearsEl.textContent = heroStats.decimalYears.toFixed(9);
    if (heroDaysEl) heroDaysEl.textContent = heroStats.totalDays.toLocaleString("en-US");
    if (heroBeatsEl) {
      const beats = heroStats.totalSeconds * (80 / 60);
      heroBeatsEl.textContent = `${(beats / 1e9).toFixed(2)}B`;
    }
    if (heroSolarEl) {
      const km = Math.floor(heroStats.totalSeconds * 29.78);
      heroSolarEl.textContent = `${km.toLocaleString("en-US")} km`;
    }

    // Interactive sandbox
    let simDate = sampleBirth;
    if (dobInput && dobInput.value) {
      const parts = dobInput.value.split("-").map(Number);
      if (parts.length === 3 && !parts.some(Number.isNaN)) {
        simDate = new Date(parts[0], parts[1] - 1, parts[2], 0, 0, 0, 0);
      }
    }

    const s = computeAgeMetrics(simDate, now);
    if (simMain && simSubtitle && simMeta) {
      if (currentFace === "decimal") {
        simSubtitle.textContent = "DECIMAL YEARS · 20 FPS";
        simMain.textContent = s.decimalYears.toFixed(9);
        simMeta.textContent = "YEARS ON EARTH";
      } else if (currentFace === "breakdown") {
        simSubtitle.textContent = `${s.years}Y ${s.months}M ${s.days}D`;
        simMain.textContent = `${pad2(s.hours)}:${pad2(s.mins)}:${pad2(s.secs)}.${pad3(s.ms)}`;
        simMeta.textContent = "EXACT CALENDAR BREAKDOWN";
      } else if (currentFace === "seconds") {
        simSubtitle.textContent = "ELAPSED SECONDS";
        simMain.textContent = `${Math.floor(s.totalSeconds).toLocaleString("en-US")}.${pad3(s.ms)} s`;
        simMeta.textContent = "CONTINUOUS LIFE SECONDS";
      } else {
        simSubtitle.textContent = `TURNING ${s.turningAge} IN`;
        simMain.textContent = `${s.nextBdayDays}d ${pad2(s.nextBdayHours)}h ${pad2(s.nextBdayMins)}m ${pad2(s.nextBdaySecs)}s`;
        simMeta.textContent = "NEXT BIRTHDAY COUNTDOWN";
      }
    }

    if (simBeats) simBeats.textContent = Math.floor(s.totalSeconds * (80 / 60)).toLocaleString("en-US");
    if (simOrbit) simOrbit.textContent = `${((s.totalSeconds * 29.78) / 1e9).toFixed(2)}B km`;
    if (simWeeks) {
      const weeksLived = Math.min(4680, Math.floor(s.years * 52 + (s.totalDays % 365) / 7));
      simWeeks.textContent = `${weeksLived.toLocaleString("en-US")} / 4,680`;
    }
    if (simMars) simMars.textContent = `${(s.decimalYears / 1.8808476).toFixed(2)} yrs`;
  }

  tickClocks();
  setInterval(tickClocks, 50);

  // ────────────────────────────────────────────────────────────
  // 5. 3D PERSPECTIVE SCREENSHOT DECK & LIGHTBOX
  // ────────────────────────────────────────────────────────────
  const deckScreens = [
    { src: "screenshots/setup.png", title: "Setup & Birth Date Picker" },
    { src: "screenshots/clock_decimal.png", title: "Decimal Years (9-Decimal Precision)" },
    { src: "screenshots/clock_breakdown.png", title: "Calendar Age Breakdown" },
    { src: "screenshots/clock_seconds.png", title: "Big Seconds (20 FPS)" },
    { src: "screenshots/clock_birthday.png", title: "Next Birthday Countdown" },
    { src: "screenshots/widget.png", title: "Live Home Screen Widget" },
    { src: "screenshots/cosmic.png", title: "Cosmic & Biological Vitality" },
    { src: "screenshots/life_grid.png", title: "90-Year Life in Weeks Grid" },
    { src: "screenshots/milestones.png", title: "Chronological Life Milestones" },
    { src: "screenshots/share_card.png", title: "Shareable Social Story Cards" }
  ];

  const deckStage = document.getElementById("deck-stage");
  const deckCaption = document.getElementById("deck-caption");
  const deckPrev = document.getElementById("deck-prev");
  const deckNext = document.getElementById("deck-next");
  const lightbox = document.getElementById("lightbox");
  const lightboxImg = document.getElementById("lightbox-img");
  const lightboxCap = document.getElementById("lightbox-caption");
  const lightboxClose = document.getElementById("lightbox-close");

  let deckIndex = 1; // Start on Decimal Years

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

  if (lightboxClose) lightboxClose.addEventListener("click", closeLightbox);
  if (lightbox) {
    lightbox.addEventListener("click", (e) => {
      if (e.target === lightbox) closeLightbox();
    });
  }
  window.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeLightbox();
  });

  if (deckStage) {
    const cardEls = deckScreens.map((item, i) => {
      const card = document.createElement("div");
      card.className = "deck-card";
      const img = document.createElement("img");
      img.src = item.src;
      img.alt = item.title;
      img.loading = "lazy";
      card.appendChild(img);

      card.addEventListener("click", () => {
        if (deckIndex === i) {
          openLightbox(item);
        } else {
          deckIndex = i;
          layoutDeck();
        }
      });

      deckStage.appendChild(card);
      return card;
    });

    function layoutDeck() {
      const stepX = window.innerWidth < 680 ? 115 : 165;
      cardEls.forEach((el, i) => {
        const offset = i - deckIndex;
        const abs = Math.abs(offset);
        const clamped = Math.max(-3, Math.min(3, offset));
        const tx = clamped * stepX;
        const tz = -abs * 130;
        const ry = clamped * -20;
        const sc = Math.max(0.62, 1 - abs * 0.12);
        const op = abs > 3 ? 0 : Math.max(0.25, 1 - abs * 0.24);

        el.style.transform = `translateX(${tx}px) translateZ(${tz}px) rotateY(${ry}deg) scale(${sc})`;
        el.style.opacity = String(op);
        el.style.zIndex = String(20 - abs);
        el.style.pointerEvents = abs > 3 ? "none" : "auto";
        el.classList.toggle("is-center", offset === 0);
      });

      if (deckCaption) {
        const num = String(deckIndex + 1).padStart(2, "0");
        deckCaption.textContent = `${num} / ${deckScreens.length} · ${deckScreens[deckIndex].title}`;
      }
    }

    deckPrev?.addEventListener("click", () => {
      deckIndex = (deckIndex - 1 + deckScreens.length) % deckScreens.length;
      layoutDeck();
    });

    deckNext?.addEventListener("click", () => {
      deckIndex = (deckIndex + 1) % deckScreens.length;
      layoutDeck();
    });

    window.addEventListener("resize", layoutDeck);
    layoutDeck();
  }

  // ────────────────────────────────────────────────────────────
  // 6. COPY TOAST + LIVE GITHUB LATEST RELEASE HYDRATION
  // ────────────────────────────────────────────────────────────
  const toastEl = document.getElementById("toast");
  let toastTimer = null;

  function showToast(msg) {
    if (!toastEl) return;
    toastEl.textContent = msg;
    toastEl.classList.add("is-visible");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.remove("is-visible"), 2200);
  }

  document.querySelectorAll(".copy-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const text = btn.dataset.copy || "";
      try {
        await navigator.clipboard.writeText(text);
        showToast("Copied to clipboard!");
      } catch {
        showToast("Copy unavailable in this context");
      }
    });
  });

  // Dynamically hydrate latest release details if newer tags are published
  async function syncLatestRelease() {
    try {
      const res = await fetch("https://api.github.com/repos/hariharanboss/ageclock/releases/latest", {
        headers: { Accept: "application/vnd.github+json" }
      });
      if (!res.ok) return;
      const rel = await res.json();
      if (!rel || !rel.tag_name) return;

      const apk = (rel.assets || []).find((a) => a.name && a.name.endsWith(".apk"));
      const tag = rel.tag_name;
      const sizeMb = apk ? (apk.size / (1024 * 1024)).toFixed(1) : "14.2";

      const navPill = document.getElementById("nav-version-pill");
      const heroBtn = document.getElementById("hero-download-btn");
      const heroMeta = document.getElementById("hero-apk-meta");
      const dlTag = document.getElementById("dl-release-tag");
      const dlTitle = document.getElementById("dl-release-title");
      const dlBtn = document.getElementById("dl-primary-btn");
      const dlLabel = document.getElementById("dl-btn-label");
      const dlNotes = document.getElementById("dl-release-notes-link");
      const dlFile = document.getElementById("dl-file-name");
      const dlSize = document.getElementById("dl-file-size");

      if (navPill) navPill.textContent = tag;
      if (dlTag) dlTag.textContent = `LATEST RELEASE · ${tag.toUpperCase()}`;
      if (dlTitle && rel.name) dlTitle.textContent = rel.name;
      if (dlNotes && rel.html_url) dlNotes.href = rel.html_url;

      if (apk) {
        if (heroBtn) heroBtn.href = apk.browser_download_url;
        if (heroMeta) heroMeta.textContent = `(${tag} · ${sizeMb} MB)`;
        if (dlBtn) dlBtn.href = apk.browser_download_url;
        if (dlLabel) dlLabel.textContent = `Download ${apk.name}`;
        if (dlFile) dlFile.textContent = apk.name;
        if (dlSize) dlSize.textContent = `${sizeMb} MB`;
        if (apk.digest && apk.digest.startsWith("sha256:")) {
          const sha = apk.digest.replace("sha256:", "");
          const shaEl = document.getElementById("dl-sha256");
          const shaCopy = document.querySelector(".checksum-box .copy-btn");
          if (shaEl) shaEl.textContent = sha;
          if (shaCopy) shaCopy.dataset.copy = sha;
        }
      }
    } catch {
      // Static fallback metadata already matches v2.4.4 release
    }
  }

  syncLatestRelease();
})();
