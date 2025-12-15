/* =========================
   DEBUG
========================= */
console.log("Kundli Data:", kundliData);

/* =========================
   PLANET ICONS & COLORS
========================= */
const planetIcons = {
  Sun: "☀️",
  Moon: "🌙",
  Mars: "♂️",
  Mercury: "☿️",
  Jupiter: "♃",
  Venus: "♀️",
  Saturn: "♄",
  Rahu: "☊",
  Ketu: "☋"
};

const planetColors = {
  Sun: "#ff9800",
  Moon: "#3f51b5",
  Mars: "#e53935",
  Mercury: "#4caf50",
  Jupiter: "#ffb300",
  Venus: "#e91e63",
  Saturn: "#607d8b",
  Rahu: "#795548",
  Ketu: "#9c27b0"
};

/* =========================
   PLANET TABLE
========================= */
const tableBody = document.querySelector("#planetTable tbody");

if (kundliData?.Planets && tableBody) {
  Object.entries(kundliData.Planets).forEach(([planet, info]) => {

    const icon = planetIcons[planet] || "";
    const color = planetColors[planet] || "#333";

    const row = `
      <tr>
        <td style="color:${color}; font-weight:600">
          ${icon} ${planet}
        </td>
        <td>${info.degree?.toFixed(2) ?? "-"}</td>
        <td>${info.sign ?? "-"}</td>
        <td>${info.navamsa?.sign ?? "-"}</td>
      </tr>
    `;

    tableBody.insertAdjacentHTML("beforeend", row);
  });
}

/* =========================
   NORTH INDIAN CHART (RASI)
========================= */
const houses = kundliData?.RasiChart?.Houses || {};

for (let i = 1; i <= 12; i++) {
  const houseDiv = document.getElementById("H" + i);
  const planets = houses["House_" + i] || [];

  if (!houseDiv) continue;

  // Lagna highlight (House 1)
  if (i === 1) {
    houseDiv.classList.add("lagna");
  }

  if (planets.length === 0) {
    houseDiv.innerHTML = `<strong>${i}</strong><br>-`;
    continue;
  }

  const htmlPlanets = planets.map(p => {
    const icon = planetIcons[p] || "";
    const color = planetColors[p] || "#333";
    return `<span style="color:${color}; font-weight:500">
              ${icon} ${p}
            </span>`;
  }).join("<br>");

  houseDiv.innerHTML = `
    <strong>${i}</strong><br>
    ${htmlPlanets}
  `;
}
