package com.example.core.model.dtos;

import java.util.List;

public record PreviewWeatherData (
        String location,
        String zoneId,
        String name,
        RealtimePreview realTimePreview,
        List<HourlyPreview> hourlyPreview,
        List<DailyPreview> dailyPreview) {

}

