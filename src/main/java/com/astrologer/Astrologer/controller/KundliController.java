package com.astrologer.Astrologer.controller;

import com.astrologer.Astrologer.service.AstroService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/kundli")
public class KundliController {

    @Autowired
    private AstroService astroService;

    // 1️⃣ Show Kundli Form
    @GetMapping("")
    public String showForm() {
        return "kundli";
    }

    // 2️⃣ Handle form submit
    @PostMapping("/generate")
    public String generateFromForm(
            @RequestParam("dob") String dob,
            @RequestParam("tob") String tob,
            @RequestParam("place") String place,
            RedirectAttributes redirectAttributes) throws Exception {

        // parse date
        String[] d = dob.split("-");
        int year = Integer.parseInt(d[0]);
        int month = Integer.parseInt(d[1]);
        int day = Integer.parseInt(d[2]);

        // parse time
        String[] t = tob.split(":");
        double hour = Integer.parseInt(t[0]) + Integer.parseInt(t[1]) / 60.0;

        // temp lat/lon
        double lat = 25.6;
        double lon = 85.1;

        Map<String, Object> kundli =
                astroService.computeKundli(year, month, day, hour, lat, lon);

        ObjectMapper om = new ObjectMapper();
        redirectAttributes.addFlashAttribute(
                "kundliJson", om.writeValueAsString(kundli));

        return "redirect:/kundli/view";
    }

    // 3️⃣ View Kundli (FLASH DATA)
    @GetMapping("/view")
    public String kundliView() {
        return "kundli_view";
    }
}
