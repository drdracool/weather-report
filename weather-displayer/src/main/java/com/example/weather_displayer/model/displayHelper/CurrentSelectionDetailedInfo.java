package com.example.weather_displayer.model.displayHelper;

import java.util.List;

public record CurrentSelectionDetailedInfo(
        int score,
        String evaluation,
        String name,
        String dateLong,
        String dateShort,
        List<String> reasons) {}
