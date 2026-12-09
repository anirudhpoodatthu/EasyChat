package com.anirudh.myapplication;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import com.google.firebase.auth.FirebaseAuth;

public class EasyChatApplication extends Application
        implements Application.ActivityLifecycleCallbacks {

    private PresenceManager presenceManager;
    private int startedActivities = 0;

    @Override
    public void onCreate() {
        super.onCreate();

        presenceManager = new PresenceManager();
        registerActivityLifecycleCallbacks(this);

        FirebaseAuth.getInstance().addAuthStateListener(auth -> {
            if (startedActivities > 0) {
                if (auth.getCurrentUser() != null) {
                    presenceManager.startPresence();
                } else {
                    presenceManager.stopPresence();
                }
            }
        });
    }

    @Override
    public void onActivityStarted(Activity activity) {
        startedActivities++;

        if (startedActivities == 1) {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                presenceManager.startPresence();
            }
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        startedActivities = Math.max(0, startedActivities - 1);

        if (startedActivities == 0) {
            presenceManager.stopPresence();
        }
    }

    @Override public void onActivityCreated(
            Activity activity, Bundle savedInstanceState) {}

    @Override public void onActivityResumed(Activity activity) {}

    @Override public void onActivityPaused(Activity activity) {}

    @Override public void onActivitySaveInstanceState(
            Activity activity, Bundle outState) {}

    @Override public void onActivityDestroyed(Activity activity) {}
}
