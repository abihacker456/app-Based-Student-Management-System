package com.example.studentmanagement.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.studentmanagement.R;

import java.util.Locale;

/** Small helpers shared by the screens. */
public final class UiUtils {

    private UiUtils() {
    }

    public static String text(EditText field) {
        return field.getText().toString().trim();
    }

    public static int intValue(EditText field, String fieldName) {
        try {
            return Integer.parseInt(text(field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    public static double doubleValue(EditText field, String fieldName) {
        try {
            return Double.parseDouble(text(field));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** "Abebe Kebede" becomes "AK"; a single word becomes its first letter. */
    public static String initials(String name) {
        if (name == null) {
            return "?";
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        String[] parts = trimmed.split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase(Locale.ROOT);
    }

    /** Picks a stable avatar color for a key such as a student ID. */
    public static int avatarColor(Context context, String key) {
        int[] palette = {
                R.color.avatar_1, R.color.avatar_2, R.color.avatar_3,
                R.color.avatar_4, R.color.avatar_5
        };
        int hash = key == null ? 0 : key.hashCode();
        return ContextCompat.getColor(context, palette[Math.floorMod(hash, palette.length)]);
    }

    /** Colors a letter badge according to the grade letter. */
    public static void applyLetterBadge(TextView badge, String letter) {
        int color = gradeColor(badge.getContext(), letter);
        badge.setText(letter);
        badge.setTextColor(color);
        badge.setBackgroundTintList(ColorStateList.valueOf(
                ColorUtils.setAlphaComponent(color, 40)));
    }

    public static int gradeColor(Context context, String letter) {
        int colorRes;
        if (letter == null) {
            colorRes = R.color.text_secondary;
        } else {
            switch (letter) {
                case "A":
                    colorRes = R.color.success;
                    break;
                case "B":
                    colorRes = R.color.primary;
                    break;
                case "C":
                    colorRes = R.color.warning;
                    break;
                case "D":
                    colorRes = R.color.accent;
                    break;
                default:
                    colorRes = R.color.danger;
                    break;
            }
        }
        return ContextCompat.getColor(context, colorRes);
    }

    /** TextWatcher that only needs an "after text changed" callback. */
    public static class SimpleTextWatcher implements TextWatcher {
        private final Runnable onChange;

        public SimpleTextWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onChange.run();
        }
    }
}
