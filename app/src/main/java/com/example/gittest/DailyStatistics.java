package com.example.gittest;

public class DailyStatistics {
    private String date;
    private double wilgMax;
    private double wilgMin;
    private double wilgAvg;
    private int czasPodlewania;
    private double zuzycieWody;

    public DailyStatistics(String date, double wilgMax, double wilgMin, double wilgAvg, int czasPodlewania, double zuzycieWody) {
        this.date=date;
        this.wilgMax=wilgMax;
        this.wilgMin=wilgMin;
        this.wilgAvg=wilgAvg;
        this.czasPodlewania=czasPodlewania;
        this.zuzycieWody=zuzycieWody;
    }
    public String getDate() {
        return date;
    }
    public double getWilgMax() {
        return  wilgMax;
    }
    public double getWilgMin() {
        return  wilgMin;
    }
    public double getWilgAvg() {
        return wilgAvg;
    }
    public int getCzasPodlewania() {
        return czasPodlewania;
    }
    public double getZuzycieWody() {
        return zuzycieWody;
    }
}
