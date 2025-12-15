// kundli_view.js
(async function () {

  // 1. Get kundli JSON: either injected by Thymeleaf or fetch fallback
  let kundli = null;
  try {
    if (typeof kundliFromServer !== "undefined" && kundliFromServer) {
      kundli = JSON.parse(kundliFromServer);
    }
  } catch (e) {
    console.error("Invalid kundliFromServer payload", e);
  }

  if (!kundli) {
    // fallback: try to fetch latest kundli (implement /api/kundli/latest server-side)
    try {
      const resp = await fetch("/api/kundli/latest", {
        headers: { "Content-Type": "application/json" }
      });
      if (resp.ok) kundli = await resp.json();
    } catch (e) {
      console.warn("No kundli found on server", e);
    }
  }

  if (!kundli) {
    document.querySelector(".kundli-wrapper").innerHTML = "<div style='color:#a00'>No Kundli data available. Generate one first.</div>";
    return;
  }

  // 2. Helper: map house numbers to cell selectors for North Indian chart.
  // IMPORTANT: This mapping assumes houses 1..12 as in your JSON 'Houses' keys names (House_1..House_12)
  const houseToCellClass = {
    "House_1": "c1",
    "House_2": "c2",
    "House_3": "c3",
    "House_4": "c4",
    "House_5": "c5",
    "House_6": "c6",
    "House_7": "c7",
    "House_8": "c8",
    "House_9": "c9",
    "House_10": "c10",
    "House_11": "c11",
    "House_12": "c12"
  };

  // 3. Prepare display for each house: show house title (sign) + planets
  const houses = kundli.Houses && kundli.Houses.Houses ? kundli.Houses.Houses : kundli.Houses;

  for (const [hName, data] of Object.entries(houses)) {
    const cellClass = houseToCellClass[hName];
    if (!cellClass) continue;

    const el = document.querySelector("." + cellClass);
    if (!el) continue;

    const sign = data.sign || (data.displayName ? data.displayName : "");
    const deg = data.degree ? (Number(data.degree).toFixed(2) + "°") : "";

    const titleHtml = `<div class="house-title">${hName.replace("_"," ")} ${sign ? "• " + sign : ""} ${deg}</div>`;

    // find planets located in this house: use kundli.RasiChart.Houses mapping if available or PlanetHouses
    let planetsInHouse = [];
    if (kundli.RasiChart && kundli.RasiChart.Houses) {
      const houseMap = kundli.RasiChart.Houses;
      // houseMap keys are House_1..House_12 and values arrays
      const arr = houseMap[hName] || [];
      planetsInHouse = arr;
    } else if (kundli.PlanetHouses) {
      // PlanetHouses is map planet->House_#
      for (const [pl, h] of Object.entries(kundli.PlanetHouses)) {
        if (h === hName) planetsInHouse.push(pl);
      }
    } else {
      // fallback: iterate Planets degrees and compute sign -> house (not ideal)
      planetsInHouse = [];
    }

    let planetsHtml = "<div class='planets'>";
    if (planetsInHouse.length === 0) planetsHtml += "<em style='color:#888;'>—</em>";
    planetsInHouse.forEach(pl => {
      const p = kundli.Planets && kundli.Planets[pl] ? kundli.Planets[pl] : null;
      const degText = p && p.degree ? (" " + Number(p.degree).toFixed(2) + "°") : "";
      planetsHtml += `<div class="planet" data-planet="${pl}">${pl}${degText}</div>`;
    });
    planetsHtml += "</div>";

    el.innerHTML = titleHtml + planetsHtml;
  }

  // 4. Tooltip on planet click: show navamsa and detailed info
  const tooltip = document.getElementById("tooltip");
  document.body.addEventListener("click", function (ev) {
    const p = ev.target.closest(".planet");
    if (!p) {
      tooltip.style.display = "none";
      return;
    }
    const name = p.dataset.planet;
    const pdata = kundli.Planets && kundli.Planets[name] ? kundli.Planets[name] : null;

    let html = `<strong>${name}</strong><br/>`;
    if (pdata) {
      html += `Degree: ${Number(pdata.degree).toFixed(2)}°<br/>`;
      if (pdata.sign) html += `Sign: ${pdata.sign}<br/>`;
      if (pdata.navamsa) html += `Navamsa: ${Number(pdata.navamsa.degree).toFixed(2)}° (${pdata.navamsa.sign})<br/>`;
    } else {
      html += "No data available.";
    }

    tooltip.innerHTML = html;
    tooltip.style.left = (ev.pageX + 10) + "px";
    tooltip.style.top = (ev.pageY + 10) + "px";
    tooltip.style.display = "block";
  });

  // 5. Small legend
  const legend = document.getElementById("legend");
  legend.innerHTML = `Ascendant: ${kundli.Houses && kundli.Houses.Ascendant ? kundli.Houses.Ascendant.sign + " (" + Number(kundli.Houses.Ascendant.degree).toFixed(2) + "°)" : "—" } &nbsp; | &nbsp; Navamsa Asc: ${kundli.NavamsaChart && kundli.NavamsaChart.Ascendant ? kundli.NavamsaChart.Ascendant : "—"}`;

})();
