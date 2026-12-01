package com.gamex.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setTextColor(0xFF00E5FF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF182238));
        return b;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24)); root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF080C16);
        TextView title = new TextView(this); title.setText("GAME X\nKEYBOARD");
        title.setTextColor(0xFF00E5FF); title.setTextSize(30); title.setGravity(Gravity.CENTER);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        TextView info = new TextView(this); info.setText("Neon gaming keyboard\n\n1. Enable GameX Keyboard\n2. Select it as your keyboard");
        info.setTextColor(0xFFE3EAF7); info.setTextSize(16); info.setGravity(Gravity.CENTER);
        Button enable = button("ENABLE KEYBOARD");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        Button select = button("SELECT KEYBOARD");
        select.setOnClickListener(v -> ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker());
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(150)));
        root.addView(info, new LinearLayout.LayoutParams(-1, dp(160)));
        root.addView(enable, new LinearLayout.LayoutParams(-1, dp(60)));
        root.addView(select, new LinearLayout.LayoutParams(-1, dp(60)));
        setContentView(root);
    }
}
