package com.clipviral.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText textInput;
    private ClipboardManager clipboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        int padding = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, dp(24), padding, padding);
        root.setBackgroundColor(Color.parseColor("#F5F7FB"));

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#172033"));

        TextView subtitle = new TextView(this);
        subtitle.setText(R.string.app_subtitle);
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.parseColor("#667085"));
        subtitle.setPadding(0, dp(4), 0, dp(16));

        textInput = new EditText(this);
        textInput.setHint(R.string.text_hint);
        textInput.setTextColor(Color.parseColor("#172033"));
        textInput.setHintTextColor(Color.parseColor("#98A2B3"));
        textInput.setTextSize(16);
        textInput.setMinHeight(dp(180));
        textInput.setGravity(Gravity.TOP | Gravity.START);
        textInput.setPadding(dp(16), dp(16), dp(16), dp(16));
        textInput.setBackgroundColor(Color.WHITE);
        textInput.setFocusableInTouchMode(true);
        textInput.setTextIsSelectable(true);

        LinearLayout primaryActions = new LinearLayout(this);
        primaryActions.setOrientation(LinearLayout.HORIZONTAL);
        primaryActions.setPadding(0, dp(16), 0, dp(8));

        Button pasteButton = createButton(R.string.paste_clipboard, "#4F46E5");
        pasteButton.setOnClickListener(v -> pasteFromClipboard());

        Button copyButton = createButton(R.string.copy_text, "#059669");
        copyButton.setOnClickListener(v -> copyText());

        LinearLayout.LayoutParams equalWidth = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        equalWidth.setMargins(0, 0, dp(6), 0);
        pasteButton.setLayoutParams(equalWidth);

        LinearLayout.LayoutParams copyWidth = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        copyWidth.setMargins(dp(6), 0, 0, 0);
        copyButton.setLayoutParams(copyWidth);

        primaryActions.addView(pasteButton);
        primaryActions.addView(copyButton);

        LinearLayout secondaryActions = new LinearLayout(this);
        secondaryActions.setOrientation(LinearLayout.HORIZONTAL);

        Button shareButton = createButton(R.string.share_text, "#64748B");
        shareButton.setOnClickListener(v -> shareText());

        Button clearButton = createButton(R.string.clear_text, "#EF4444");
        clearButton.setOnClickListener(v -> {
            textInput.setText("");
            textInput.requestFocus();
        });

        LinearLayout.LayoutParams shareWidth = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        shareWidth.setMargins(0, 0, dp(6), 0);
        shareButton.setLayoutParams(shareWidth);

        LinearLayout.LayoutParams clearWidth = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        clearWidth.setMargins(dp(6), 0, 0, 0);
        clearButton.setLayoutParams(clearWidth);

        secondaryActions.addView(shareButton);
        secondaryActions.addView(clearButton);

        root.addView(title);
        root.addView(subtitle);
        root.addView(textInput);
        root.addView(primaryActions);
        root.addView(secondaryActions);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.addView(root);
        setContentView(scrollView);
    }

    private Button createButton(int textResource, String backgroundColor) {
        Button button = new Button(this);
        button.setText(textResource);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.parseColor(backgroundColor));
        button.setMinHeight(dp(48));
        return button;
    }

    private void pasteFromClipboard() {
        if (clipboard == null || !clipboard.hasPrimaryClip()) {
            Toast.makeText(this, R.string.clipboard_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
        CharSequence clipboardText = item.coerceToText(this);
        if (TextUtils.isEmpty(clipboardText)) {
            Toast.makeText(this, R.string.clipboard_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        textInput.setText(clipboardText);
        textInput.setSelection(textInput.getText().length());
        Toast.makeText(this, R.string.pasted, Toast.LENGTH_SHORT).show();
    }

    private void copyText() {
        String text = textInput.getText().toString();
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(this, R.string.nothing_to_copy, Toast.LENGTH_SHORT).show();
            return;
        }
        if (clipboard == null) {
            Toast.makeText(this, R.string.clipboard_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text));
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }

    private void shareText() {
        String text = textInput.getText().toString();
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(this, R.string.nothing_to_share, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_text)));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
