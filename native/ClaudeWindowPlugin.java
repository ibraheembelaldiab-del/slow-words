package com.ibraheem.slowwords.app;

import android.content.Intent;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Opens Claude in a window inside Slow Words and hands it this phone's progress. */
@CapacitorPlugin(name = "ClaudeWindow")
public class ClaudeWindowPlugin extends Plugin {
    @PluginMethod
    public void open(PluginCall call) {
        String url = call.getString("url");
        if (url == null) { call.reject("no url"); return; }
        ClaudeActivity.progress = call.getString("progress", "");
        Intent i = new Intent(getActivity(), ClaudeActivity.class);
        i.putExtra("url", url);
        i.putExtra("back", call.getString("back", "Back"));
        getActivity().startActivity(i);
        call.resolve();
    }
}
