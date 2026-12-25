package com.clipviral.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView content = new TextView(this);
        content.setText(R.string.app_name);
        content.setPadding(48, 48, 48, 48);
        setContentView(content);
    }
}
