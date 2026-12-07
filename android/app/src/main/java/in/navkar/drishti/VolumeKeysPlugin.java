package in.navkar.drishti;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "VolumeKeys")
public class VolumeKeysPlugin extends Plugin {
    public static volatile boolean enabled = true;

    @PluginMethod
    public void setEnabled(PluginCall call) {
        enabled = call.getBoolean("enabled", true);
        JSObject r = new JSObject();
        r.put("enabled", enabled);
        call.resolve(r);
    }
}
