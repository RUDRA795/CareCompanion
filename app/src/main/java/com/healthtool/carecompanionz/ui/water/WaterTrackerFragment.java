package com.healthtool.carecompanionz.ui.water;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.healthtool.carecompanionz.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WaterTrackerFragment extends Fragment {
    private static final String PREFS_NAME = "water_tracker";
    private static final String KEY_TODAY_INTAKE = "today_intake";
    private static final String KEY_GOAL = "daily_goal";
    private static final String KEY_LAST_DATE = "last_date";
    private static final String KEY_HISTORY = "water_history";

    private TextView textTodayIntake;
    private TextView textProgress;
    private TextView textGoal;
    private TextView textHistory;
    private EditText inputWaterAmount;
    private Button btnAddWater;
    private Button btnSetGoal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_water_tracker, container, false);

        // Initialize views
        textTodayIntake = view.findViewById(R.id.text_today_intake);
        textProgress = view.findViewById(R.id.text_progress);
        textGoal = view.findViewById(R.id.text_goal);
        textHistory = view.findViewById(R.id.text_history);
        inputWaterAmount = view.findViewById(R.id.input_water_amount);
        btnAddWater = view.findViewById(R.id.btn_add_water);
        btnSetGoal = view.findViewById(R.id.btn_set_goal);

        // Load saved data
        loadWaterData();

        // Add water button
        btnAddWater.setOnClickListener(v -> {
            String amountStr = inputWaterAmount.getText().toString();
            if (!amountStr.isEmpty()) {
                int amount = Integer.parseInt(amountStr);
                addWaterIntake(amount);
                inputWaterAmount.setText("");
            } else {
                Toast.makeText(getContext(), "Please enter amount", Toast.LENGTH_SHORT).show();
            }
        });

        // Set goal button
        btnSetGoal.setOnClickListener(v -> {
            String goalStr = inputWaterAmount.getText().toString();
            if (!goalStr.isEmpty()) {
                int goal = Integer.parseInt(goalStr);
                setDailyGoal(goal);
                inputWaterAmount.setText("");
            } else {
                Toast.makeText(getContext(), "Please enter goal amount", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadWaterData() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastDate = prefs.getString(KEY_LAST_DATE, "");

        // Reset intake if it's a new day
        if (!today.equals(lastDate)) {
            prefs.edit().putString(KEY_LAST_DATE, today).putInt(KEY_TODAY_INTAKE, 0).apply();
        }

        int todayIntake = prefs.getInt(KEY_TODAY_INTAKE, 0);
        int dailyGoal = prefs.getInt(KEY_GOAL, 2000); // Default 2000ml
        String history = prefs.getString(KEY_HISTORY, "");

        updateUI(todayIntake, dailyGoal, history);
    }

    private void addWaterIntake(int amount) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentIntake = prefs.getInt(KEY_TODAY_INTAKE, 0);
        int newIntake = currentIntake + amount;
        int dailyGoal = prefs.getInt(KEY_GOAL, 2000);

        // Save new intake
        prefs.edit().putInt(KEY_TODAY_INTAKE, newIntake).apply();

        // Add to history
        String today = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String historyEntry = today + " | +" + amount + "ml\n";
        String existingHistory = prefs.getString(KEY_HISTORY, "");
        String newHistory = historyEntry + existingHistory;

        // Keep only last 20 entries
        String[] entries = newHistory.split("\n");
        if (entries.length > 20) {
            StringBuilder limitedHistory = new StringBuilder();
            for (int i = 0; i < 20; i++) {
                if (!entries[i].trim().isEmpty()) {
                    limitedHistory.append(entries[i]).append("\n");
                }
            }
            newHistory = limitedHistory.toString();
        }

        prefs.edit().putString(KEY_HISTORY, newHistory).apply();

        updateUI(newIntake, dailyGoal, newHistory);
        Toast.makeText(getContext(), "Added " + amount + "ml of water", Toast.LENGTH_SHORT).show();
    }

    private void setDailyGoal(int goal) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_GOAL, goal).apply();

        int currentIntake = prefs.getInt(KEY_TODAY_INTAKE, 0);
        String history = prefs.getString(KEY_HISTORY, "");

        updateUI(currentIntake, goal, history);
        Toast.makeText(getContext(), "Daily goal set to " + goal + "ml", Toast.LENGTH_SHORT).show();
    }

    private void updateUI(int intake, int goal, String history) {
        textTodayIntake.setText("Today's Intake: " + intake + "ml");
        textGoal.setText("Daily Goal: " + goal + "ml");

        int percentage = goal > 0 ? (intake * 100) / goal : 0;
        textProgress.setText("Progress: " + percentage + "% (" + intake + "/" + goal + "ml)");

        if (history.isEmpty()) {
            textHistory.setText("No water intake history yet.\nStart tracking your water consumption!");
        } else {
            textHistory.setText("Recent History:\n" + history);
        }
    }
} 