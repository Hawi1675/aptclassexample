package com.example.linearlayout2.ui;

import android.app.Activity;
import android.content.Intent;
import com.example.linearlayout2.R;

public class NavigationUtils {

    public static void startActivityWithAnimation(Activity activity, Class<?> destination) {
        Intent intent = new Intent(activity, destination);
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void finishWithAnimation(Activity activity) {
        activity.finish();
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}