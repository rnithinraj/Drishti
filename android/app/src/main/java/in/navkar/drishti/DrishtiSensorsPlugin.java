package in.navkar.drishti;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.telephony.SmsManager;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import java.util.ArrayList;

/**
 * Phone sensors that a WebView cannot read (light, proximity, air pressure),
 * a list of which sensors this phone has, and SOS (SMS + phone call).
 */
@CapacitorPlugin(
    name = "DrishtiSensors",
    permissions = {
        @Permission(strings = { Manifest.permission.SEND_SMS }, alias = "sms"),
        @Permission(strings = { Manifest.permission.CALL_PHONE }, alias = "call")
    }
)
public class DrishtiSensorsPlugin extends Plugin implements SensorEventListener {

    private SensorManager sm;
    private long lastLight = 0, lastPressure = 0;
    private float lastProx = -1;

    private SensorManager sm() {
        if (sm == null) sm = (SensorManager) getContext().getSystemService(Context.SENSOR_SERVICE);
        return sm;
    }

    private boolean has(int type) {
        return sm() != null && sm().getDefaultSensor(type) != null;
    }

    @PluginMethod
    public void getAvailable(PluginCall call) {
        JSObject r = new JSObject();
        r.put("accelerometer", has(Sensor.TYPE_ACCELEROMETER));
        r.put("gyroscope", has(Sensor.TYPE_GYROSCOPE));
        r.put("compass", has(Sensor.TYPE_MAGNETIC_FIELD));
        r.put("light", has(Sensor.TYPE_LIGHT));
        r.put("proximity", has(Sensor.TYPE_PROXIMITY));
        r.put("barometer", has(Sensor.TYPE_PRESSURE));
        r.put("stepDetector", has(Sensor.TYPE_STEP_DETECTOR));
        call.resolve(r);
    }

    @PluginMethod
    public void start(PluginCall call) {
        SensorManager m = sm();
        if (m != null) {
            int[] types = { Sensor.TYPE_LIGHT, Sensor.TYPE_PROXIMITY, Sensor.TYPE_PRESSURE };
            for (int t : types) {
                Sensor s = m.getDefaultSensor(t);
                if (s != null) m.registerListener(this, s, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
        call.resolve();
    }

    @PluginMethod
    public void stop(PluginCall call) {
        if (sm() != null) sm().unregisterListener(this);
        call.resolve();
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        long now = System.currentTimeMillis();
        int t = e.sensor.getType();
        if (t == Sensor.TYPE_LIGHT) {
            if (now - lastLight < 1000) return;
            lastLight = now;
            JSObject d = new JSObject(); d.put("lux", e.values[0]);
            notifyListeners("light", d);
        } else if (t == Sensor.TYPE_PRESSURE) {
            if (now - lastPressure < 1000) return;
            lastPressure = now;
            JSObject d = new JSObject(); d.put("hPa", e.values[0]);
            notifyListeners("pressure", d);
        } else if (t == Sensor.TYPE_PROXIMITY) {
            float v = e.values[0];
            if (v == lastProx) return;
            lastProx = v;
            JSObject d = new JSObject();
            d.put("near", v < e.sensor.getMaximumRange() && v < 5f);
            notifyListeners("proximity", d);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void handleOnDestroy() {
        if (sm != null) sm.unregisterListener(this);
        super.handleOnDestroy();
    }

    // ---------- SOS ----------
    @PluginMethod
    public void requestSosPermissions(PluginCall call) {
        if (getPermissionState("sms") == PermissionState.GRANTED && getPermissionState("call") == PermissionState.GRANTED) {
            sosState(call);
            return;
        }
        requestPermissionForAliases(new String[] { "sms", "call" }, call, "sosPermCallback");
    }

    @PermissionCallback
    private void sosPermCallback(PluginCall call) { sosState(call); }

    private void sosState(PluginCall call) {
        JSObject r = new JSObject();
        r.put("sms", getPermissionState("sms") == PermissionState.GRANTED);
        r.put("call", getPermissionState("call") == PermissionState.GRANTED);
        call.resolve(r);
    }

    @PluginMethod
    public void sendSms(PluginCall call) {
        String to = call.getString("to", ""), text = call.getString("text", "");
        if (to.isEmpty()) { call.reject("no number"); return; }
        if (getPermissionState("sms") != PermissionState.GRANTED) { call.reject("sms permission not granted"); return; }
        try {
            SmsManager sms;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) sms = getContext().getSystemService(SmsManager.class);
            else sms = SmsManager.getDefault();
            ArrayList<String> parts = sms.divideMessage(text);
            sms.sendMultipartTextMessage(to, null, parts, null, null);
            call.resolve();
        } catch (Exception ex) {
            call.reject("sms failed: " + ex.getMessage());
        }
    }

    @PluginMethod
    public void callNumber(PluginCall call) {
        String to = call.getString("to", "");
        if (to.isEmpty()) { call.reject("no number"); return; }
        try {
            boolean direct = getPermissionState("call") == PermissionState.GRANTED;
            Intent i = new Intent(direct ? Intent.ACTION_CALL : Intent.ACTION_DIAL, Uri.parse("tel:" + to));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getActivity().startActivity(i);
            call.resolve();
        } catch (Exception ex) {
            call.reject("call failed: " + ex.getMessage());
        }
    }
}
