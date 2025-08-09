package com.healthtool.carecompanionz.ui.weight;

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

public class WeightTrackerFragment extends Fragment {
    private static final String PREFS_NAME = "weight_tracker";
    private static final String KEY_CURRENT_WEIGHT = "current_weight";
    private static final String KEY_GOAL_WEIGHT = "goal_weight";
    private static final String KEY_START_WEIGHT = "start_weight";
    private static final String KEY_HISTORY = "weight_history";

    private TextView textCurrentWeight;
    private TextView textGoalWeight;
    private TextView textProgress;
    private TextView textHistory;
    private EditText inputWeight;
    private Button btnAddWeight;
    private Button btnSetGoal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weight_tracker, container, false);

        // Initialize views
        textCurrentWeight = view.findViewById(R.id.text_current_weight);
        textGoalWeight = view.findViewById(R.id.text_goal_weight);
        textProgress = view.findViewById(R.id.text_progress);
        textHistory = view.findViewById(R.id.text_history);
        inputWeight = view.findViewById(R.id.input_weight);
        btnAddWeight = view.findViewById(R.id.btn_add_weight);
        btnSetGoal = view.findViewById(R.id.btn_set_goal);

        // Load saved data
        loadWeightData();

        // Add weight button
        btnAddWeight.setOnClickListener(v -> {
            String weightStr = inputWeight.getText().toString();
            if (!weightStr.isEmpty()) {
                float weight = Float.parseFloat(weightStr);
                addWeightEntry(weight);
                inputWeight.setText("");
            } else {
                Toast.makeText(getContext(), "Please enter weight", Toast.LENGTH_SHORT).show();
            }
        });

        // Set goal button
        btnSetGoal.setOnClickListener(v -> {
            String goalStr = inputWeight.getText().toString();
            if (!goalStr.isEmpty()) {
                float goal = Float.parseFloat(goalStr);
                setGoalWeight(goal);
                inputWeight.setText("");
            } else {
                Toast.makeText(getContext(), "Please enter goal weight", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadWeightData() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        float currentWeight = prefs.getFloat(KEY_CURRENT_WEIGHT, 0f);
        float goalWeight = prefs.getFloat(KEY_GOAL_WEIGHT, 0f);
        float startWeight = prefs.getFloat(KEY_START_WEIGHT, 0f);
        String history = prefs.getString(KEY_HISTORY, "");

        updateUI(currentWeight, goalWeight, startWeight, history);
    }

    private void addWeightEntry(float weight) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        float currentWeight = prefs.getFloat(KEY_CURRENT_WEIGHT, 0f);
        float goalWeight = prefs.getFloat(KEY_GOAL_WEIGHT, 0f);
        float startWeight = prefs.getFloat(KEY_START_WEIGHT, 0f);

        // Set start weight if this is the first entry
        if (startWeight == 0f) {
            startWeight = weight;
            prefs.edit().putFloat(KEY_START_WEIGHT, startWeight).apply();
        }

        // Save current weight
        prefs.edit().putFloat(KEY_CURRENT_WEIGHT, weight).apply();

        // Add to history
        String today = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String historyEntry = today + " | " + weight + "kg\n";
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

        updateUI(weight, goalWeight, startWeight, newHistory);
        Toast.makeText(getContext(), "Weight recorded: " + weight + "kg", Toast.LENGTH_SHORT).show();
    }

    private void setGoalWeight(float goal) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putFloat(KEY_GOAL_WEIGHT, goal).apply();

        float currentWeight = prefs.getFloat(KEY_CURRENT_WEIGHT, 0f);
        float startWeight = prefs.getFloat(KEY_START_WEIGHT, 0f);
        String history = prefs.getString(KEY_HISTORY, "");

        updateUI(currentWeight, goal, startWeight, history);
        Toast.makeText(getContext(), "Goal weight set to " + goal + "kg", Toast.LENGTH_SHORT).show();
    }

    private void updateUI(float currentWeight, float goalWeight, float startWeight, String history) {
        if (currentWeight > 0) {
            textCurrentWeight.setText("Current Weight: " + currentWeight + "kg");
        } else {
            textCurrentWeight.setText("Current Weight: Not recorded");
        }

        if (goalWeight > 0) {
            textGoalWeight.setText("Goal Weight: " + goalWeight + "kg");
        } else {
            textGoalWeight.setText("Goal Weight: Not set");
        }

        // Calculate progress
        if (startWeight > 0 && goalWeight > 0) {
            float totalChange = Math.abs(goalWeight - startWeight);
            float currentChange = Math.abs(currentWeight - startWeight);
            
            if (totalChange > 0) {
                int percentage = (int) ((currentChange / totalChange) * 100);
                textProgress.setText("Progress: " + percentage + "% (" + currentChange + "kg/" + totalChange + "kg)");
            } else {
                textProgress.setText("Progress: Goal reached!");
            }
        } else {
            textProgress.setText("Set a goal weight to track progress");
        }

        if (history.isEmpty()) {
            textHistory.setText("No weight history yet.\nStart tracking your weight!");
        } else {
            textHistory.setText("Recent History:\n" + history);
        }
    }
} 