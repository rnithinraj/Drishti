package in.navkar.drishti;

import android.os.Bundle;
import android.view.KeyEvent;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(VolumeKeysPlugin.class);
        registerPlugin(DrishtiSensorsPlugin.class);
        super.onCreate(savedInstanceState);
    }

    // Volume Up / Down become app commands (Talk / Look) when enabled.
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (VolumeKeysPlugin.enabled && (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0 && getBridge() != null) {
                String key = code == KeyEvent.KEYCODE_VOLUME_UP ? "up" : "down";
                getBridge().triggerWindowJSEvent("drishtiKey", "{\"key\":\"" + key + "\"}");
            }
            return true; // consume: do not change volume
        }
        return super.dispatchKeyEvent(event);
    }
}
