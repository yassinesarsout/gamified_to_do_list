package tn.rnu.isi.todoapp;

import android.Manifest;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;


public class StepCounterService extends Service implements SensorEventListener {

    public static final String CHANNEL_ID = "step_counter_channel";
    public static final String ACTION_STEPS_UPDATED = "tn.rnu.isi.todoapp.ACTION_STEPS_UPDATED";
    public static final String EXTRA_STEPS_TODAY = "extra_steps_today";

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;

    private float initialStepCount = -1f; // value reported when service starts or at day start
    private int stepsToday = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, buildNotification("Tracking steps..."));

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        if (stepCounterSensor == null) {
            Toast.makeText(this, "No step counter sensor available", Toast.LENGTH_SHORT).show();
            stopSelf();
            return;
        }

        sensorManager.registerListener(
                this,
                stepCounterSensor,
                SensorManager.SENSOR_DELAY_NORMAL
        );
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // If killed, try to restart with same intent
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // We don't support binding
        return null;
    }

    // ---- SensorEventListener ----

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            float totalStepsSinceBoot = event.values[0];

            if (initialStepCount < 0) {
                initialStepCount = totalStepsSinceBoot;
            }

            stepsToday = (int) (totalStepsSinceBoot - initialStepCount);
            if (stepsToday < 0) stepsToday = 0;

            sendStepsBroadcast();
            updateNotification("Steps today: " + stepsToday);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    // ---- Notification helpers ----

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Step Counter",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Tracks your steps to give XP");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification(String contentText) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Hero Step Tracker")
                .setContentText(contentText)
                .setSmallIcon(R.drawable.ic_walk) // TODO: create this icon
                .setContentIntent(pendingIntent)
                .setOngoing(true);

        return builder.build();
    }

    private void updateNotification(String contentText) {
        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        manager.notify(1, buildNotification(contentText));
    }

    // ---- Broadcast to MainActivity ----

    private void sendStepsBroadcast() {
        Intent intent = new Intent(ACTION_STEPS_UPDATED);
        intent.putExtra(EXTRA_STEPS_TODAY, stepsToday);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }
}
