package com.astrologer.Astrologer.astro;

import java.util.*;

public class NavamsaCalculator {

    private String signName(int idx) {
        return switch (idx) {
            case 0 -> "Aries"; case 1 -> "Taurus"; case 2 -> "Gemini";
            case 3 -> "Cancer"; case 4 -> "Leo"; case 5 -> "Virgo";
            case 6 -> "Libra"; case 7 -> "Scorpio"; case 8 -> "Sagittarius";
            case 9 -> "Capricorn"; case 10 -> "Aquarius"; case 11 -> "Pisces";
            default -> "Unknown";
        };
    }

    private int signIndex(String sign) {
        return switch (sign) {
            case "Aries" -> 0; case "Taurus" -> 1; case "Gemini" -> 2;
            case "Cancer" -> 3; case "Leo" -> 4; case "Virgo" -> 5;
            case "Libra" -> 6; case "Scorpio" -> 7; case "Sagittarius" -> 8;
            case "Capricorn" -> 9; case "Aquarius" -> 10; case "Pisces" -> 11;
            default -> 0;
        };
    }

    // Build Navamsa Grid
    public Map<String, Object> buildD9(
            String navAscSign,
            Map<String, Map<String, Object>> planetData
    ) {
        int ascIdx = signIndex(navAscSign);

        Map<String, Object> d9 = new LinkedHashMap<>();
        d9.put("Ascendant", navAscSign);

        int[] houseSigns = new int[13];
        for (int i = 1; i <= 12; i++) {
            houseSigns[i] = (ascIdx + (i - 1)) % 12;
        }

        Map<String, List<String>> houses = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) houses.put("House_" + i, new ArrayList<>());

        for (var entry : planetData.entrySet()) {
            String pname = entry.getKey();
            String sign = (String) ((Map) entry.getValue().get("navamsa")).get("sign");
            int pIdx = signIndex(sign);

            for (int h = 1; h <= 12; h++) {
                if (houseSigns[h] == pIdx) {
                    houses.get("House_" + h).add(pname);
                    break;
                }
            }
        }

        d9.put("Houses", houses);
        return d9;
    }
}
