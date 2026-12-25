package com.thorgameaudio;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

/** Invisible screen behind the "Open setting directly" shortcut: opens Qualcomm's screen and closes. */
public class OpenActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!Aptx.open(this)) {
            Toast.makeText(this, "This device doesn’t have the aptX setting.", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
