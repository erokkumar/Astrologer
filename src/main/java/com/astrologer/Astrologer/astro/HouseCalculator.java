package com.astrologer.Astrologer.astro;

import swisseph.*;

import java.util.*;

public class HouseCalculator {

    private final SwissEph sw;

    public HouseCalculator(SwissEph sw) {
        this.sw = sw;
    }

    private double norm(double d) {
        d %= 360;
        return d < 0 ? d + 360 : d;
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private String signName(int idx) {
        return switch (idx) {
            case 0 -> "Aries"; case 1 -> "Taurus"; case 2 -> "Gemini";
            case 3 -> "Cancer"; case 4 -> "Leo"; case 5 -> "Virgo";
            case 6 -> "Libra"; case 7 -> "Scorpio"; case 8 -> "Sagittarius";
            case 9 -> "Capricorn"; case 10 -> "Aquarius"; case 11 -> "Pisces";
            default -> "Unknown";
        };
    }

    public Map<String, Object> computeHouses(double jd, double lat, double lon) {

        double[] cusps = new double[13];
        double[] ascmc = new double[10];

        sw.swe_houses(jd, SweConst.SEFLG_SWIEPH, lat, lon, SweConst.SE_HSYS_PLACIDUS, cusps, ascmc);

        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> houses = new LinkedHashMap<>();

        for (int i = 1; i <= 12; i++) {
            double deg = round(norm(cusps[i]));
            int sIdx = (int)(deg / 30);

            Map<String, Object> h = new LinkedHashMap<>();
            h.put("degree", deg);
            h.put("sign", signName(sIdx));

            houses.put("House_" + i, h);
        }

        // Ascendant
        double ascDeg = round(norm(ascmc[0]));
        int ascIdx = (int)(ascDeg / 30);

        Map<String, Object> ascData = new LinkedHashMap<>();
        ascData.put("degree", ascDeg);
        ascData.put("sign", signName(ascIdx));

        result.put("Ascendant", ascData);
        result.put("Houses", houses);
        return result;
    }

    // find house for planet degree
    public int findHouse(double degree, double[] cusps) {
        degree = norm(degree);

        for (int i = 1; i <= 12; i++) {
            double start = norm(cusps[i]);
            double end = norm(cusps[i == 12 ? 1 : i + 1]);

            if (start < end) {
                if (degree >= start && degree < end) return i;
            } else {
                if (degree >= start || degree < end) return i;
            }
        }
        return 1;
    }
}
