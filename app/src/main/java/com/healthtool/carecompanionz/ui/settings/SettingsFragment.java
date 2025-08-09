package com.healthtool.carecompanionz.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.healthtool.carecompanionz.R;

public class SettingsFragment extends Fragment {
    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_THEME_MODE = "theme_mode";

    private RadioGroup themeRadioGroup;
    private RadioButton lightThemeRadio;
    private RadioButton darkThemeRadio;
    private RadioButton systemThemeRadio;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // Initialize views
        themeRadioGroup = view.findViewById(R.id.theme_radio_group);
        lightThemeRadio = view.findViewById(R.id.radio_light_theme);
        darkThemeRadio = view.findViewById(R.id.radio_dark_theme);
        systemThemeRadio = view.findViewById(R.id.radio_system_theme);

        // Load saved theme preference
        loadThemePreference();

        // Set up theme change listener
        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int themeMode;
            String themeName;
            
            if (checkedId == R.id.radio_light_theme) {
                themeMode = AppCompatDelegate.MODE_NIGHT_NO;
                themeName = "Light";
            } else if (checkedId == R.id.radio_dark_theme) {
                themeMode = AppCompatDelegate.MODE_NIGHT_YES;
                themeName = "Dark";
            } else {
                themeMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                themeName = "System";
            }
            
            // Save theme preference
            saveThemePreference(themeMode);
            
            // Apply theme
            AppCompatDelegate.setDefaultNightMode(themeMode);

            // Show confirmation
            Toast.makeText(getContext(), "Theme changed to " + themeName, Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void loadThemePreference() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int themeMode = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        
        switch (themeMode) {
            case AppCompatDelegate.MODE_NIGHT_NO:
                lightThemeRadio.setChecked(true);
                break;
            case AppCompatDelegate.MODE_NIGHT_YES:
                darkThemeRadio.setChecked(true);
                break;
            default:
                systemThemeRadio.setChecked(true);
                break;
        }
    }

    private void saveThemePreference(int themeMode) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME_MODE, themeMode).apply();
    }
} 