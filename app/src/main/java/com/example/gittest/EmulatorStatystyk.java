package com.example.gittest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;
public class EmulatorStatystyk {
    public static List<DailyStatistics> generateStatistics() {
        List<DailyStatistics> statistics = new ArrayList<>();
        Random random = new Random();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        for(int i = 0; i < 14; i++) {
            String date = formatter.format(calendar.getTime());
            double min = 30 + random.nextDouble() * 20;
            double max = min + random.nextDouble() * (95 - min);
            double avg = min + random.nextDouble() * (max-min);
            int czasPodlewania = random.nextInt(21);
            double zuzycieWody = czasPodlewania * 0.2;
            DailyStatistics day = new DailyStatistics(date, max, min, avg, czasPodlewania, zuzycieWody);
            statistics.add(day);
            calendar.add(Calendar.DAY_OF_MONTH, -1);
        }
        return statistics;
    }
}
