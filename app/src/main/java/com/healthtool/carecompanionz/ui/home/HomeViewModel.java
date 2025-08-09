package com.healthtool.carecompanionz.ui.home;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> mText;
    private final MutableLiveData<String> mHistory;

    public HomeViewModel() {
        mText = new MutableLiveData<>();
        mHistory = new MutableLiveData<>();
        mText.setValue("Welcome to Care Companionz!\n\nTrack your health calculations and view history here.");
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<String> getHistory() {
        return mHistory;
    }

    public void loadHistory(Context context) {
        StringBuilder historyBuilder = new StringBuilder();
        
        // Load BMI history
        SharedPreferences bmiPrefs = context.getSharedPreferences("bmi_history", Context.MODE_PRIVATE);
        String bmiHistory = bmiPrefs.getString("history", "");
        if (!bmiHistory.isEmpty()) {
            historyBuilder.append("📊 BMI Calculations:\n");
            historyBuilder.append(bmiHistory).append("\n\n");
        }
        
        // Load Water history
        SharedPreferences waterPrefs = context.getSharedPreferences("water_tracker", Context.MODE_PRIVATE);
        String waterHistory = waterPrefs.getString("water_history", "");
        if (!waterHistory.isEmpty()) {
            historyBuilder.append("💧 Water Intake:\n");
            historyBuilder.append(waterHistory).append("\n\n");
        }
        
        // Load Weight history
        SharedPreferences weightPrefs = context.getSharedPreferences("weight_tracker", Context.MODE_PRIVATE);
        String weightHistory = weightPrefs.getString("weight_history", "");
        if (!weightHistory.isEmpty()) {
            historyBuilder.append("⚖️ Weight Tracking:\n");
            historyBuilder.append(weightHistory).append("\n\n");
        }
        
        if (historyBuilder.length() == 0) {
            historyBuilder.append("No calculation history yet.\n\n");
            historyBuilder.append("Start using the tools to see your history here:\n");
            historyBuilder.append("• BMI Calculator\n");
            historyBuilder.append("• Water Tracker\n");
            historyBuilder.append("• Weight Tracker");
        }
        
        mHistory.setValue(historyBuilder.toString());
    }
}