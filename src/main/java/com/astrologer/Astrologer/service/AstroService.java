package com.astrologer.Astrologer.service;

import com.astrologer.Astrologer.astro.PlanetCalculator;
import com.astrologer.Astrologer.astro.HouseCalculator;
import com.astrologer.Astrologer.astro.NavamsaCalculator;
import com.astrologer.Astrologer.astro.RasiChartBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import swisseph.SwissEph;
import swisseph.SweDate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AstroService {

    private final SwissEph sw;

    public AstroService(@Value("${swisseph.data.path}") String ephePath) {
        this.sw = new SwissEph(ephePath);
    }

    public Map<String, Object> computeKundli(
            int year,
            int month,
            int day,
            double hourUtc,
            double lat,
            double lon
    ) {

        Map<String, Object> result = new LinkedHashMap<>();

        // Julian day
        double jd = SweDate.getJulDay(year, month, day, hourUtc);

        // Initialize our clean calculators
        PlanetCalculator planetCalc = new PlanetCalculator(sw);
        HouseCalculator houseCalc = new HouseCalculator(sw);
        NavamsaCalculator navCalc = new NavamsaCalculator();

        // STEP 1 — Planet data
        Map<String, Map<String, Object>> planetData = planetCalc.computePlanets(jd);
        result.put("Planets", planetData);

        // STEP 2 — Houses + Ascendant
        Map<String, Object> houseData = houseCalc.computeHouses(jd, lat, lon);
        result.put("Houses", houseData);


        Map asc = (Map) houseData.get("Ascendant");
        String ascSign = (String) asc.get("sign");

        RasiChartBuilder rasiBuilder = new RasiChartBuilder();
        Map<String, Object> rasiChart = rasiBuilder.buildRasiChart(houseData, planetData);
        result.put("RasiChart", rasiChart);


        // Convert Ascendant sign to Navamsa Ascendant
        Map<String, Object> ascNav = planetCalc.computeNavamsa((double) asc.get("degree"));
        String navAscSign = (String) ascNav.get("sign");

        // Build D9 chart grid
        Map<String, Object> d9Chart = navCalc.buildD9(navAscSign, planetData);
        result.put("NavamsaChart", d9Chart);

        return result;
    }
}
