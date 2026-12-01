package com.gamex.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.Button;

public class GameXInputMethodService extends InputMethodService {
    private boolean caps = false, symbols = false;
    private final int bg = Color.rgb(8,12,22), cyan = Color.rgb(0,229,255), keyBg = Color.rgb(22,32,52);
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    @Override public View onCreateInputView() { return buildKeyboard(); }
    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(9)); d.setStroke(dp(1), 0xFF23465C); return d;
    }
    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER); return r;
    }
    private void addKey(LinearLayout row, String label, String value, float weight, int color, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setTextColor(color); b.setTextSize(label.length() > 1 ? 12 : 17);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setAllCaps(false); b.setPadding(dp(1),0,dp(1),0); b.setBackground(shape(keyBg));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), weight); lp.setMargins(dp(2), dp(3), dp(2), dp(3)); row.addView(b, lp);
        b.setOnClickListener(v -> { if(action != null) action.run(); else send(value); });
    }
    private void send(String text) { InputConnection ic = getCurrentInputConnection(); if(ic != null) ic.commitText(text, 1); }
    private View buildKeyboard() {
        LinearLayout base = new LinearLayout(this); base.setOrientation(LinearLayout.VERTICAL); base.setPadding(dp(5),dp(6),dp(5),dp(6)); base.setBackgroundColor(bg);
        String[] normal = {"qwertyuiop","asdfghjkl","zxcvbnm"};
        String[] special = {"1234567890","@#$%&*()-","_+/=!?"};
        String[] rows = symbols ? special : normal;
        for(int i=0;i<rows.length;i++) {
            LinearLayout r = row();
            if(i==2) addKey(r, "⇧", "", 1.35f, cyan, () -> { caps=!caps; setInputView(buildKeyboard()); });
            for(char c: rows[i].toCharArray()) { String k=String.valueOf(c); addKey(r, caps && !symbols ? k.toUpperCase() : k, caps && !symbols ? k.toUpperCase() : k, 1, Color.WHITE, null); }
            if(i==2) addKey(r, "⌫", "", 1.35f, cyan, () -> { InputConnection ic=getCurrentInputConnection(); if(ic!=null) ic.deleteSurroundingText(1,0); });
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); base.addView(r,rp);
        }
        LinearLayout bottom=row();
        addKey(bottom, symbols ? "ABC" : "?123", "", 1.25f, cyan, () -> { symbols=!symbols; setInputView(buildKeyboard()); });
        addKey(bottom, "🌐", "", 1.0f, cyan, () -> { try { switchToNextInputMethod(false); } catch(Exception ignored) {} });
        addKey(bottom, ",", ",", .8f, Color.WHITE, null);
        addKey(bottom, "SPACE", " ", 4.0f, cyan, null);
        addKey(bottom, ".", ".", .8f, Color.WHITE, null);
        addKey(bottom, "↵", "", 1.25f, cyan, () -> send("\n"));
        base.addView(bottom); return base;
    }
}
