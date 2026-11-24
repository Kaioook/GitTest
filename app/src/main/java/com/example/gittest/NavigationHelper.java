package com.example.gittest;

import android.app.Activity;
import android.content.Intent;
import android.widget.Button;

public class NavigationHelper {
    public static void setupNavigation(Activity activity) {
        Button btn1 = activity.findViewById(R.id.buttonStrona1);
        Button btn2 = activity.findViewById(R.id.buttonStrona2);
        Button btn3 = activity.findViewById(R.id.buttonStrona3);
        Button btn4 = activity.findViewById(R.id.buttonStrona4);
        Button btn5 = activity.findViewById(R.id.buttonStrona5);

        if (btn1 != null) {
            btn1.setOnClickListener(v -> {
                if (!(activity instanceof MainActivity)) {
                    Intent intent = new Intent(activity, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }
        if (btn2 != null) {
            btn2.setOnClickListener(v -> {
                if (!(activity instanceof MainActivity2)) {
                    Intent intent = new Intent(activity, MainActivity2.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }
        if (btn3 != null) {
            btn3.setOnClickListener(v -> {
                if (!(activity instanceof MainActivity3)) {
                    Intent intent = new Intent(activity, MainActivity3.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }
        if (btn4 != null) {
            btn4.setOnClickListener(v -> {
                if (!(activity instanceof MainActivity4)) {
                    Intent intent = new Intent(activity, MainActivity4.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }
        if (btn5 != null) {
            btn5.setOnClickListener(v -> {
                if (!(activity instanceof MainActivity5)) {
                    Intent intent = new Intent(activity, MainActivity5.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });
        }
    }
}
