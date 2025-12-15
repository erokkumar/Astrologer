package com.astrologer.Astrologer.astro;

import swisseph.*;

import java.util.*;

public class PlanetCalculator {

    private final SwissEph sw;

    public PlanetCalculator(SwissEph sw) {
        this.sw = sw;
    }

    // Normalize 0..360
    private double norm(double deg) {
        deg %= 360;
        return deg < 0 ? deg + 360 : deg;
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private String signName(int idx) {
        return switch (idx) {
            case 0 -> "Aries";
            case 1 -> "Taurus";
            case 2 -> "Gemini";
            case 3 -> "Cancer";
            case 4 -> "Leo";
            case 5 -> "Virgo";
            case 6 -> "Libra";
            case 7 -> "Scorpio";
            case 8 -> "Sagittarius";
            case 9 -> "Capricorn";
            case 10 -> "Aquarius";
            case 11 -> "Pisces";
            default -> "Unknown";
        };
    }

    private int signIndex(double deg) {
        return (int)(norm(deg) / 30);
    }

    // Compute Navamsa
    public Map<String, Object> computeNavamsa(double degree) {
        double navLong = norm(degree) * 9.0;
        double navDeg = navLong % 30;
        int navIdx = (int)(navLong / 30) % 12;

        Map<String, Object> out = new HashMap<>();
        out.put("degree", round(navDeg));
        out.put("sign", signName(navIdx));
        return out;
    }

    // Main method
    public Map<String, Map<String, Object>> computePlanets(double jd) {

        int[] planets = {
                SweConst.SE_SUN, SweConst.SE_MOON, SweConst.SE_MERCURY,
                SweConst.SE_VENUS, SweConst.SE_MARS, SweConst.SE_JUPITER,
                SweConst.SE_SATURN, SweConst.SE_TRUE_NODE
        };

        Map<String, Map<String, Object>> output = new LinkedHashMap<>();

        for (int p : planets) {
            double[] pos = new double[6];
            StringBuffer err = new StringBuffer();

            sw.swe_calc_ut(jd, p, SweConst.SEFLG_SWIEPH, pos, err);

            double deg = round(norm(pos[0]));
            int sIdx = signIndex(deg);

            Map<String, Object> planet = new LinkedHashMap<>();
            planet.put("degree", deg);
            planet.put("sign", signName(sIdx));
            planet.put("navamsa", computeNavamsa(deg));

            output.put(getPlanetName(p), planet);
        }
        return output;
    }

    private String getPlanetName(int p) {
        return switch (p) {
            case SweConst.SE_SUN -> "Sun";
            case SweConst.SE_MOON -> "Moon";
            case SweConst.SE_MERCURY -> "Mercury";
            case SweConst.SE_VENUS -> "Venus";
            case SweConst.SE_MARS -> "Mars";
            case SweConst.SE_JUPITER -> "Jupiter";
            case SweConst.SE_SATURN -> "Saturn";
            case SweConst.SE_TRUE_NODE -> "Rahu";
            case SweConst.SE_MEAN_NODE -> "Ketu";
            default -> "Unknown";
        };
    }
}
