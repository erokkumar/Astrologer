package com.astrologer.Astrologer.astro;

import java.util.*;

public class RasiChartBuilder {

    // sign name helpers
    private String signNameByIndex(int idx) {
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

    private int signIndexByName(String sign) {
        return switch (sign) {
            case "Aries" -> 0;
            case "Taurus" -> 1;
            case "Gemini" -> 2;
            case "Cancer" -> 3;
            case "Leo" -> 4;
            case "Virgo" -> 5;
            case "Libra" -> 6;
            case "Scorpio" -> 7;
            case "Sagittarius" -> 8;
            case "Capricorn" -> 9;
            case "Aquarius" -> 10;
            case "Pisces" -> 11;
            default -> 0;
        };
    }

    /**
     * Build Rasi Chart (main Lagna) grid.
     *
     * @param houseData    the result of HouseCalculator.computeHouses(jd, lat, lon)
     *                     expected to be a Map with keys: "Ascendant" -> { degree, sign }, "Houses" -> map of House_1..House_12 -> {degree, sign}
     * @param planetData   map of planets, each value is Map with key "sign" (e.g., "Leo")
     * @return Map with keys: "Ascendant", "HouseSigns" (int[] indexed 1..12), "Houses" (House_1..House_12 -> list of planet names)
     */
    public Map<String, Object> buildRasiChart(Map<String, Object> houseData,
                                              Map<String, Map<String, Object>> planetData) {

        Map<String, Object> out = new LinkedHashMap<>();

        // 1. Ascendant sign from houseData
        @SuppressWarnings("unchecked")
        Map<String, Object> ascMap = (Map<String, Object>) houseData.get("Ascendant");
        String ascSign = (String) ascMap.get("sign");
        out.put("Ascendant", ascSign);

        // 2. Build houseSigns array (1..12) based on asc sign index
        int ascIdx = signIndexByName(ascSign);
        int[] houseSigns = new int[13]; // index 1..12
        for (int i = 1; i <= 12; i++) {
            houseSigns[i] = (ascIdx + (i - 1)) % 12;
        }
        out.put("HouseSigns", houseSigns); // useful for frontend: mapping house->zodiac index

        // 3. Prepare Houses map with empty planet lists
        Map<String, List<String>> houses = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) houses.put("House_" + i, new ArrayList<>());

        // 4. For each planet, find its sign index and assign it to the house where that sign sits
        for (Map.Entry<String, Map<String, Object>> pe : planetData.entrySet()) {
            String planetName = pe.getKey();
            @SuppressWarnings("unchecked")
            Map<String, Object> pMap = pe.getValue();
            Object signObj = pMap.get("sign");
            if (signObj == null) continue;
            String pSign = signObj.toString();
            int pSignIdx = signIndexByName(pSign);

            // find house h where houseSigns[h] == pSignIdx
            for (int h = 1; h <= 12; h++) {
                if (houseSigns[h] == pSignIdx) {
                    houses.get("House_" + h).add(planetName);
                    break;
                }
            }
        }

        out.put("Houses", houses);

        return out;
    }
}
