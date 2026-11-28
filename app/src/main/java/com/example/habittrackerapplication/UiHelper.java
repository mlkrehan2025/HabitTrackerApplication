package com.example.habittrackerapplication;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Set;

public class UiHelper {

    public static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    public static String daysText(int n) {
        return n + (n == 1 ? " day" : " days");
    }

    // ---------- Bottom navigation (0 = Today, 1 = Progress) ----------
    public static void setupBottomNav(Activity a, int selected) {
        int active = ContextCompat.getColor(a, R.color.green_primary);
        int inactive = ContextCompat.getColor(a, R.color.text_hint);

        ((ImageView) a.findViewById(R.id.ivNavToday)).setColorFilter(selected == 0 ? active : inactive);
        ((TextView) a.findViewById(R.id.tvNavToday)).setTextColor(selected == 0 ? active : inactive);
        ((ImageView) a.findViewById(R.id.ivNavProgress)).setColorFilter(selected == 1 ? active : inactive);
        ((TextView) a.findViewById(R.id.tvNavProgress)).setTextColor(selected == 1 ? active : inactive);
        ((ImageView) a.findViewById(R.id.ivNavSettings)).setColorFilter(inactive);
        ((TextView) a.findViewById(R.id.tvNavSettings)).setTextColor(inactive);

        a.findViewById(R.id.navToday).setOnClickListener(v -> {
            if (selected != 0) {
                Intent i = new Intent(a, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                a.startActivity(i);
            }
        });
        a.findViewById(R.id.navProgress).setOnClickListener(v -> {
            if (selected != 1) {
                a.startActivity(new Intent(a, ProgressActivity.class));
            }
        });
        a.findViewById(R.id.navSettings).setOnClickListener(v ->
                a.startActivity(new Intent(a, SettingsActivity.class)));
    }

    // ---------- Password show / hide ----------
    public static void togglePassword(EditText et, ImageView icon) {
        boolean hidden = et.getTransformationMethod() instanceof PasswordTransformationMethod;
        if (hidden) {
            et.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.ic_eye);
        } else {
            et.setTransformationMethod(PasswordTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.ic_eye_off);
        }
        et.setSelection(et.getText().length());
    }

    // ---------- Category icon / colors ----------
    public static int categoryIcon(String category) {
        switch (category) {
            case "Health":
                return R.drawable.ic_drop;
            case "Fitness":
                return R.drawable.ic_run;
            default:
                return R.drawable.ic_book;
        }
    }

    public static int categoryTint(Context c, String category) {
        int res;
        switch (category) {
            case "Health":
                res = R.color.blue_primary;
                break;
            case "Study":
                res = R.color.green_primary;
                break;
            case "Fitness":
                res = R.color.purple_primary;
                break;
            default:
                res = R.color.orange_primary;
        }
        return ContextCompat.getColor(c, res);
    }

    public static int categoryBg(Context c, String category) {
        int res;
        switch (category) {
            case "Health":
                res = R.color.blue_light;
                break;
            case "Study":
                res = R.color.green_light;
                break;
            case "Fitness":
                res = R.color.purple_light;
                break;
            default:
                res = R.color.orange_light;
        }
        return ContextCompat.getColor(c, res);
    }

    // ImageView ka background bg_circle_white hona chahiye
    public static void styleCategoryIcon(ImageView iv, String category) {
        Context c = iv.getContext();
        iv.setImageResource(categoryIcon(category));
        iv.setColorFilter(categoryTint(c, category));
        iv.setBackgroundTintList(ColorStateList.valueOf(categoryBg(c, category)));
    }

    // ---------- Last 7 days row ----------
    public static void fillWeek(Context ctx, LinearLayout container, Set<String> doneDates) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -6);
        for (int i = 0; i < 7; i++) {
            View v = inflater.inflate(R.layout.item_day, container, false);
            ((TextView) v.findViewById(R.id.tvDayLabel)).setText(dayFmt.format(c.getTime()));
            ImageView iv = v.findViewById(R.id.ivDayStatus);
            boolean done = doneDates.contains(DatabaseHelper.format(c));
            iv.setBackgroundResource(done ? R.drawable.bg_day_done : R.drawable.bg_day_missed);
            if (done) {
                iv.setImageResource(R.drawable.ic_check);
            } else {
                iv.setImageDrawable(null);
            }
            container.addView(v);
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    // ---------- Logout confirmation dialog ----------
    public static void showLogoutDialog(Activity a) {
        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.dialog_logout);
        d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        d.findViewById(R.id.btnConfirmLogout).setOnClickListener(v -> {
            d.dismiss();
            new Session(a).logout();
            Intent i = new Intent(a, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            a.startActivity(i);
            a.finish();
        });
        d.findViewById(R.id.btnCancelLogout).setOnClickListener(v -> d.dismiss());
        d.show();
    }
}