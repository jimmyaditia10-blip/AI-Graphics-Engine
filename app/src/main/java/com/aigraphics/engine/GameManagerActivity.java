package com.aigraphics.engine;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GameManagerActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout list;
    private TextView selected;
    private Spinner preset;
    private String selectedPackage;
    private String selectedLabel;
    private final int bg = Color.rgb(10,14,24), panel = Color.rgb(22,29,44), accent = Color.rgb(75,155,255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("profiles", MODE_PRIVATE);
        selectedPackage = prefs.getString("selected_game_package", null);
        selectedLabel = prefs.getString("selected_game_label", null);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16,16,16,16);
        root.setBackgroundColor(bg);
        TextView heading = new TextView(this);
        heading.setText("GAME MANAGER");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(24);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(heading);
        TextView explain = new TextView(this);
        explain.setText("Pilih aplikasi/game yang terpasang, simpan profil lokal, lalu buka game. Profil ini belum mengubah pengaturan internal atau pipeline grafis game.");
        explain.setTextColor(Color.LTGRAY);
        explain.setPadding(0,8,0,12);
        root.addView(explain);
        selected = new TextView(this);
        selected.setTextColor(Color.WHITE);
        selected.setTextSize(15);
        root.addView(selected);
        preset = new Spinner(this);
        String[] modes = {"Performance", "Balanced", "Quality"};
        preset.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, modes));
        root.addView(preset);
        Button save = makeButton("Simpan profil game");
        root.addView(save);
        save.setOnClickListener(v -> saveProfile());
        Button launch = makeButton("Jalankan game terpilih");
        root.addView(launch);
        launch.setOnClickListener(v -> launchSelected());
        Button refresh = makeButton("Refresh daftar game");
        root.addView(refresh);
        refresh.setOnClickListener(v -> populate());
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        populate();
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        return b;
    }

    private TextView label(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        t.setPadding(12,8,12,8);
        return t;
    }

    private void populate() {
        list.removeAllViews();
        updateSelected();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.valueOf(a.loadLabel(getPackageManager())).compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager()))));
        int count = 0;
        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            String name = String.valueOf(info.loadLabel(getPackageManager()));
            ApplicationInfo appInfo = info.activityInfo.applicationInfo;
            boolean game = appInfo.category == ApplicationInfo.CATEGORY_GAME;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(8,8,8,8);
            card.setBackgroundColor(panel);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,-2);
            cp.bottomMargin = 8;
            list.addView(card, cp);
            card.addView(label(name + (game ? "  •  GAME" : "  •  APP"), 16));
            card.addView(label(pkg, 11));
            Button select = makeButton("Pilih game ini");
            card.addView(select);
            select.setOnClickListener(v -> {
                selectedPackage = pkg;
                selectedLabel = name;
                prefs.edit().putString("selected_game_package",pkg).putString("selected_game_label",name).apply();
                updateSelected();
                String saved = prefs.getString("profile_"+pkg,"Balanced");
                setPreset(saved);
                Toast.makeText(this, name+" dipilih", Toast.LENGTH_SHORT).show();
            });
            count++;
        }
        if (count == 0) list.addView(label("Tidak ada aplikasi dengan launcher ditemukan.",14));
    }

    private void updateSelected() {
        if (selected == null) return;
        selected.setText(selectedPackage == null ? "Belum ada game dipilih" : "Terpilih: "+selectedLabel+"\n"+selectedPackage);
        if (selectedPackage != null) setPreset(prefs.getString("profile_"+selectedPackage,"Balanced"));
    }

    private void setPreset(String value) {
        if (preset == null) return;
        String[] values = {"Performance","Balanced","Quality"};
        for (int i=0;i<values.length;i++) if(values[i].equals(value)) { preset.setSelection(i); return; }
    }

    private void saveProfile() {
        if (selectedPackage == null) {
            Toast.makeText(this,"Pilih game terlebih dahulu",Toast.LENGTH_SHORT).show();
            return;
        }
        String mode = String.valueOf(preset.getSelectedItem());
        prefs.edit().putString("profile_"+selectedPackage,mode).apply();
        Toast.makeText(this,"Profil "+mode+" tersimpan untuk "+selectedLabel,Toast.LENGTH_LONG).show();
    }

    private void launchSelected() {
        if (selectedPackage == null) {
            Toast.makeText(this,"Pilih game terlebih dahulu",Toast.LENGTH_SHORT).show();
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(selectedPackage);
        if (launch == null) {
            Toast.makeText(this,"Game tidak menyediakan launcher",Toast.LENGTH_LONG).show();
            return;
        }
        try { startActivity(launch); }
        catch (Exception e) { Toast.makeText(this,"Gagal membuka game: "+e.getMessage(),Toast.LENGTH_LONG).show(); }
    }
}
