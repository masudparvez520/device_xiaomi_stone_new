package org.lineageos.settings.hbm;

import android.app.KeyguardManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.IBinder;
import android.os.PowerManager;
import androidx.preference.PreferenceManager;
import android.provider.Settings;

import org.lineageos.settings.utils.FileUtils;
import org.lineageos.settings.display.*;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class AutoHBMService extends Service {
    private static final String HBM = "/sys/devices/platform/soc/5e00000.qcom,mdss_mdp/drm/card0/card0-DSI-1/hbm";
    private static final String BACKLIGHT = "/sys/class/backlight/panel0-backlight/brightness";

    private static volatile boolean mAutoHBMActive = false;
    private ScheduledExecutorService mExecutorService;
    private final Object mLock = new Object();
    private ScheduledFuture<?> mDisableHbmFuture;
    private volatile float mCurrentLux = 0f;

    private volatile SensorManager mSensorManager;
    Sensor mLightSensor;

    private SharedPreferences mSharedPrefs;

    public void activateLightSensorRead() {
        submit(() -> {
            if (mSensorManager == null) {
                mSensorManager = (SensorManager) getApplicationContext().getSystemService(Context.SENSOR_SERVICE);
            }
            if (mSensorManager != null) {
                mLightSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
                if (mLightSensor != null) {
                    mSensorManager.registerListener(mSensorEventListener, mLightSensor, SensorManager.SENSOR_DELAY_NORMAL);
                }
            }
        });
    }

    public void deactivateLightSensorRead() {
        submit(() -> {
            cancelPendingDisable();
            if (mSensorManager != null) {
                mSensorManager.unregisterListener(mSensorEventListener);
            }
            mAutoHBMActive = false;
            enableHBM(false);
        });
    }

    private void cancelPendingDisable() {
        synchronized (mLock) {
            if (mDisableHbmFuture != null) {
                mDisableHbmFuture.cancel(false);
                mDisableHbmFuture = null;
            }
        }
    }

    private void enableHBM(boolean enable) {
        if (enable) {
            FileUtils.writeLine(HBM, "1");
            FileUtils.writeLine(BACKLIGHT, "2047");
            Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 255);
        } else {
            FileUtils.writeLine(HBM, "0");
        }
    }

    private boolean isCurrentlyEnabled() {
        return FileUtils.getFileValueAsBoolean(HBM, false);
    }

    private SensorEventListener mSensorEventListener = new SensorEventListener() {

        @Override
        public void onSensorChanged(SensorEvent event) {
            float lux = event.values[0];
            mCurrentLux = lux;
            KeyguardManager km =
                (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            boolean keyguardShowing = km != null && km.inKeyguardRestrictedInputMode();
            boolean dcDimmingEnabled = mSharedPrefs.getBoolean(DcDimmingTileService.DC_DIMMING_ENABLE_KEY, false);
            float luxThreshold = Float.parseFloat(mSharedPrefs.getString(HBMFragment.KEY_AUTO_HBM_THRESHOLD, "20000"));
            long timeToDisableHBM = Long.parseLong(mSharedPrefs.getString(HBMFragment.KEY_HBM_DISABLE_TIME, "1"));

            if (lux > luxThreshold) {
                synchronized (mLock) {
                    if (mDisableHbmFuture != null) {
                        mDisableHbmFuture.cancel(false);
                        mDisableHbmFuture = null;
                    }
                    if ((!mAutoHBMActive || !isCurrentlyEnabled()) && !keyguardShowing && !dcDimmingEnabled) {
                        mAutoHBMActive = true;
                        enableHBM(true);
                    }
                }
            } else if (lux < luxThreshold && mAutoHBMActive) {
                synchronized (mLock) {
                    if ((mDisableHbmFuture == null || mDisableHbmFuture.isDone())
                            && mExecutorService != null && !mExecutorService.isShutdown()) {
                        try {
                            mDisableHbmFuture = mExecutorService.schedule(() -> {
                                synchronized (mLock) {
                                    if (mCurrentLux < luxThreshold && mAutoHBMActive) {
                                        mAutoHBMActive = false;
                                        enableHBM(false);
                                    }
                                }
                            }, timeToDisableHBM, TimeUnit.SECONDS);
                        } catch (RejectedExecutionException ignored) {
                        }
                    }
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
            // do nothing
        }
    };

    private BroadcastReceiver mScreenStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
                activateLightSensorRead();
            } else if (intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
                deactivateLightSensorRead();
            }
        }
    };

    @Override
    public void onCreate() {
        mExecutorService = Executors.newSingleThreadScheduledExecutor();
        IntentFilter screenStateFilter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        screenStateFilter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(mScreenStateReceiver, screenStateFilter);
        mSharedPrefs = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null && pm.isInteractive()) {
            activateLightSensorRead();
        }
    }

    private Future<?> submit(Runnable runnable) {
        // Intentionally drop late tasks (e.g. screen-off broadcasts) after executor shutdown.
        if (mExecutorService != null && !mExecutorService.isShutdown()) {
            try {
                return mExecutorService.submit(runnable);
            } catch (RejectedExecutionException ignored) {
            }
        }
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(mScreenStateReceiver);
        cancelPendingDisable();
        if (mExecutorService != null) {
            mExecutorService.shutdownNow();
            try {
                mExecutorService.awaitTermination(150, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        if (mSensorManager != null) {
            mSensorManager.unregisterListener(mSensorEventListener);
        }
        synchronized (mLock) {
            if (mAutoHBMActive) {
                mAutoHBMActive = false;
                enableHBM(false);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
