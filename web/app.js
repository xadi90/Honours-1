const RELEASE_API = "https://api.github.com/repos/xadi90/Honours-1/releases/latest";

document.getElementById("year").textContent = String(new Date().getFullYear());

const themeToggleBtn = document.getElementById("theme-toggle");
if (themeToggleBtn) {
  const savedTheme = localStorage.getItem("solucion_web_theme");
  if (savedTheme === "dark" || savedTheme === "light") {
    document.documentElement.setAttribute("data-theme", savedTheme);
  }
  themeToggleBtn.addEventListener("click", () => {
    const current = document.documentElement.getAttribute("data-theme");
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    const isDarkNow = current === "dark" || (!current && prefersDark);
    const next = isDarkNow ? "light" : "dark";
    document.documentElement.setAttribute("data-theme", next);
    localStorage.setItem("solucion_web_theme", next);
  });
}

function formatBytes(bytes) {
  if (!Number.isFinite(bytes) || bytes <= 0) return "APK Size: --";
  return `APK Size: ${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function formatDate(iso) {
  if (!iso) return "Date: --";
  const dt = new Date(iso);
  if (Number.isNaN(dt.getTime())) return "Date: --";
  return `Released: ${dt.toLocaleDateString("en-US", { year: "numeric", month: "short", day: "numeric" })}`;
}

function extractShaFromText(text) {
  if (!text) return "";
  const match = text.match(/\b([a-fA-F0-9]{64})\b/);
  return match ? match[1].toLowerCase() : "";
}

async function hydrateLatestRelease() {
  const versionEl = document.getElementById("release-version");
  const sizeEl = document.getElementById("release-size");
  const dateEl = document.getElementById("release-date");
  const shaEl = document.getElementById("release-sha256");
  const copyBtn = document.getElementById("copy-sha-btn");
  const notesEl = document.getElementById("release-notes");
  const apkBtn = document.getElementById("apk-download-btn");
  const releaseBtn = document.getElementById("release-page-btn");

  try {
    const res = await fetch(RELEASE_API, {
      headers: { Accept: "application/vnd.github+json" }
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();

    const tag = data.tag_name || "Latest";
    if (versionEl) versionEl.textContent = `Version ${tag}`;
    if (dateEl) dateEl.textContent = formatDate(data.published_at);
    if (notesEl) notesEl.textContent = data.body || "Production release of Solución — AI Super Brain.";
    if (releaseBtn && data.html_url) releaseBtn.href = data.html_url;

    const assets = Array.isArray(data.assets) ? data.assets : [];
    const apkAsset = assets.find((a) => a.browser_download_url && a.browser_download_url.toLowerCase().endsWith(".apk"));
    if (apkAsset) {
      if (apkBtn) {
        apkBtn.href = apkAsset.browser_download_url;
        apkBtn.textContent = `Download Solución ${tag} APK`;
      }
      if (sizeEl) sizeEl.textContent = formatBytes(apkAsset.size);
    }

    let shaValue = extractShaFromText(data.body || "");
    if (!shaValue) {
      const checksumAsset = assets.find((a) =>
        a.name && (a.name.toLowerCase().includes("sha256") || a.name.toLowerCase().endsWith(".sha256"))
      );
      if (checksumAsset && checksumAsset.browser_download_url) {
        try {
          const sumRes = await fetch(checksumAsset.browser_download_url);
          if (sumRes.ok) {
            const sumText = await sumRes.text();
            shaValue = extractShaFromText(sumText);
          }
        } catch (_) {
          // Ignore cross-origin restriction on asset blob if present
        }
      }
    }

    if (shaEl) {
      if (shaValue) {
        shaEl.textContent = shaValue;
        if (copyBtn) {
          copyBtn.hidden = false;
          copyBtn.addEventListener("click", async () => {
            try {
              await navigator.clipboard.writeText(shaValue);
              copyBtn.textContent = "Copied";
              setTimeout(() => { copyBtn.textContent = "Copy"; }, 1800);
            } catch (_) {
              copyBtn.textContent = "Copy manually";
            }
          });
        }
      } else {
        shaEl.textContent = "Check checksums-sha256.txt in GitHub Release assets";
      }
    }
  } catch (_) {
    if (versionEl) versionEl.textContent = "Latest Stable Release";
    if (shaEl) shaEl.textContent = "Available inside GitHub Release assets (checksums-sha256.txt)";
    if (notesEl) notesEl.textContent = "Visit GitHub Releases to inspect full release notes and SHA-256 verification.";
  }
}

hydrateLatestRelease();
