package com.example.linearlayout2;

import android.app.Application;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import androidx.activity.ComponentActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.linearlayout2.ui.AdminPhotoManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class FirebaseSyncApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        FirebaseFirestore.getInstance().setFirestoreSettings(
                new FirebaseFirestoreSettings.Builder().setPersistenceEnabled(true).build());
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle state) {
                String name = activity.getClass().getSimpleName();
                if (activity instanceof androidx.activity.ComponentActivity) {
                    AdminPhotoManager.attach((androidx.activity.ComponentActivity) activity,
                            activity.findViewById(android.R.id.content));
                }
                View root = activity.findViewById(android.R.id.content);
                final int left = root.getPaddingLeft(), right = root.getPaddingRight(), bottom = root.getPaddingBottom();
                ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(left + bars.left, bars.top, right + bars.right, bottom + bars.bottom);
                    return insets;
                });
                ViewCompat.requestApplyInsets(root);
            }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }
}
