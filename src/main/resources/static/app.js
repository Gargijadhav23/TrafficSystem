// app.js — TrafficIQ Frontend Logic

const API_BASE = "";

// ─── Fine Calculation (mirrors backend logic) ───────────────────────────────
function calculateFine(speed) {
  if (speed > 100) return 2000;
  if (speed > 80)  return 1000;
  if (speed > 60)  return 500;
  return 0;
}

// ─── Live fine preview as user types speed ──────────────────────────────────
function previewFine() {
  const speed = parseInt(document.getElementById("speed").value);
  const preview = document.getElementById("finePreview");
  const fineEl  = document.getElementById("fineAmount");

  if (!isNaN(speed) && speed > 60) {
    const fine = calculateFine(speed);
    fineEl.textContent = `₹${fine}`;
    preview.style.display = "flex";
  } else {
    preview.style.display = "none";
  }
}

// ─── Submit violation to backend ─────────────────────────────────────────────
async function submitViolation() {
  const vehicleNumber = document.getElementById("vehicleNumber").value.trim();
  const speed         = parseInt(document.getElementById("speed").value);
  const msgEl         = document.getElementById("msg");

  // Basic validation
  if (!vehicleNumber) return showMsg("Please enter a vehicle number.", "error");
  if (isNaN(speed) || speed <= 0) return showMsg("Please enter a valid speed.", "error");
  if (speed <= 60) return showMsg("Speed must be > 60 km/h to record a violation.", "error");

  const fine = calculateFine(speed);

  try {
    const res = await fetch(`${API_BASE}/addViolation`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ vehicleNumber, speed, fine })
    });

    if (res.ok) {
      showMsg("✅ Violation recorded successfully!", "success");
      document.getElementById("vehicleNumber").value = "";
      document.getElementById("speed").value = "";
      document.getElementById("finePreview").style.display = "none";
      loadStats(); // refresh dashboard
    } else {
      showMsg("❌ Server error. Please try again.", "error");
    }
  } catch (e) {
    showMsg("❌ Cannot reach backend. Is Spring Boot running?", "error");
  }
}

// ─── Load dashboard stats from backend ───────────────────────────────────────
async function loadStats() {
  try {
    const res  = await fetch(`${API_BASE}/stats`);
    const data = await res.json();

    document.getElementById("totalViolations").textContent = data.totalViolations ?? 0;
    document.getElementById("totalFine").textContent       = `₹${data.totalFineCollected ?? 0}`;
    document.getElementById("highestSpeed").textContent    = `${data.highestSpeed ?? 0} km/h`;
  } catch (e) {
    console.warn("Stats fetch failed:", e.message);
  }
}

// ─── Helper ──────────────────────────────────────────────────────────────────
function showMsg(text, type) {
  const el = document.getElementById("msg");
  el.textContent = text;
  el.className = `msg ${type}`;
  setTimeout(() => { el.textContent = ""; el.className = "msg"; }, 4000);
}

// ─── Init ────────────────────────────────────────────────────────────────────
loadStats();
setInterval(loadStats, 15000); // auto-refresh every 15s
