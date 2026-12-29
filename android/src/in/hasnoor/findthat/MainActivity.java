package in.hasnoor.findthat;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.util.Locale;

/** Shows the bundled web app fullscreen and feeds it Android's own sensors. */
public class MainActivity extends Activity implements SensorEventListener {
    private WebView web;
    private SensorManager sensors;
    private final float[] rotation = new float[9];
    private final float[] gravity = new float[3];
    private final float[] magnet = new float[3];
    private boolean hasGravity, hasMagnet, fused;
    private long lastSent;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) { // use the area beside a notch or camera hole too
            try { // set by name: the SDK we build against predates this field
                WindowManager.LayoutParams window = getWindow().getAttributes();
                window.getClass().getField("layoutInDisplayCutoutMode").setInt(window, 1); // short edges
                getWindow().setAttributes(window);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        web = new WebView(this);
        web.setBackgroundColor(0xff000000);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUserAgentString(settings.getUserAgentString() + " FindThatApp");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
    }

    private boolean listen(int type) {
        Sensor sensor = sensors.getDefaultSensor(type);
        return sensor != null && sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        hasGravity = hasMagnet = false;
        listen(Sensor.TYPE_LINEAR_ACCELERATION); // shaking splashes the water
        fused = listen(Sensor.TYPE_ROTATION_VECTOR);
        if (!fused) { // phones without a fused sensor
            listen(Sensor.TYPE_ACCELEROMETER);
            listen(Sensor.TYPE_MAGNETIC_FIELD);
        }
    }

    @Override
    protected void onPause() {
        sensors.unregisterListener(this);
        web.onPause();
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LINEAR_ACCELERATION) {
            web.evaluateJavascript(String.format(Locale.US, "window.nativeShake&&nativeShake(%.2f,%.2f)",
                    event.values[0], event.values[1]), null);
            return;
        }
        if (fused) {
            SensorManager.getRotationMatrixFromVector(rotation, event.values);
            send(rotation[6], rotation[7], rotation[8], heading());
            return;
        }
        boolean isAccel = event.sensor.getType() == Sensor.TYPE_ACCELEROMETER;
        float[] target = isAccel ? gravity : magnet;
        boolean seen = isAccel ? hasGravity : hasMagnet;
        for (int i = 0; i < 3; i++) target[i] = seen ? target[i] * 0.85f + event.values[i] * 0.15f : event.values[i];
        if (isAccel) hasGravity = true; else hasMagnet = true;
        if (!hasGravity) return;
        float length = (float) Math.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1] + gravity[2] * gravity[2]);
        if (length == 0) return;
        boolean north = hasMagnet && SensorManager.getRotationMatrix(rotation, null, gravity, magnet);
        send(gravity[0] / length, gravity[1] / length, gravity[2] / length, north ? heading() : -1);
    }

    /** Degrees from magnetic north, blending the top edge and the back so tilt doesn't break it. */
    private double heading() {
        double east = rotation[1] - rotation[2];
        double north = rotation[4] - rotation[5];
        return (Math.toDegrees(Math.atan2(east, north)) + 360) % 360;
    }

    private void send(float x, float y, float z, double heading) {
        long now = System.currentTimeMillis();
        if (now - lastSent < 16) return;
        lastSent = now;
        web.evaluateJavascript(String.format(Locale.US,
                "window.nativeSensors&&nativeSensors(%.5f,%.5f,%.5f,%.2f)", x, y, z, heading), null);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        // both system bars hide; a swipe from the edge shows them for a moment
        if (focused) web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
}
