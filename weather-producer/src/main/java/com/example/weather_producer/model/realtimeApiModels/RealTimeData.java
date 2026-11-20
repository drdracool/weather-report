package com.example.weather_producer.model.realtimeApiModels;

public class RealTimeData {
    String time;
    RealTimeValue values;

    public RealTimeData(String time, RealTimeValue values) {
        this.time = time;
        this.values = values;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public RealTimeValue getValues() {
        return values;
    }

    public void setValues(RealTimeValue values) {
        this.values = values;
    }
}
