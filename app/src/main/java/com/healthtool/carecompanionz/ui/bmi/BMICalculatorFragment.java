package com.healthtool.carecompanionz.ui.bmi;

import android.animation.Animator;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.healthtool.carecompanionz.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BMICalculatorFragment extends Fragment {
    private static final String PREFS_NAME = "bmi_history";
    private static final String KEY_HISTORY = "history";
    
    private EditText nameInput;
    private EditText ageInput;
    private EditText heightInput;
    private EditText weightInput;
    private TextView resultView;
    private RadioGroup genderRadioGroup;
    private float lastCalculatedBMI = 0f;
    private String lastBMICategory = "";
    private String lastGender = "";
    private ImageView jumpingMan;
    private boolean isJumping = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bmi_calculator, container, false);

        nameInput = view.findViewById(R.id.input_name);
        ageInput = view.findViewById(R.id.input_age);
        heightInput = view.findViewById(R.id.input_height);
        weightInput = view.findViewById(R.id.input_weight);
        genderRadioGroup = view.findViewById(R.id.radio_group_gender);
        Button calculateBtn = view.findViewById(R.id.btn_calculate_bmi);
        resultView = view.findViewById(R.id.text_bmi_result);
        jumpingMan = view.findViewById(R.id.jumping_man);

        calculateBtn.setOnClickListener(v -> {
            if (!isJumping) {
                calculateBMI();
            } else {
                Toast.makeText(getContext(), "Please wait for the current animation to finish", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
    
    // Public method to calculate BMI (can be called from toolbar)
    public void calculateBMI() {
        String name = nameInput.getText().toString();
        String ageStr = ageInput.getText().toString();
        String heightStr = heightInput.getText().toString();
        String weightStr = weightInput.getText().toString();
        
        // Get selected gender
        String gender = getSelectedGender();
        
        if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(ageStr) && !TextUtils.isEmpty(heightStr) && !TextUtils.isEmpty(weightStr)) {
            int age = Integer.parseInt(ageStr);
            float height = Float.parseFloat(heightStr) / 100f; // cm to m
            float weight = Float.parseFloat(weightStr);
            float bmi = weight / (height * height);
            
            lastCalculatedBMI = bmi;
            lastGender = gender;
            lastBMICategory = getBMICategory(bmi, age, gender);
            String result = String.format("Name: %s\nAge: %d\nGender: %s\nBMI: %.2f\nCategory: %s", 
                    name, age, gender, bmi, lastBMICategory);
            resultView.setText(result);
            
            // Start jumping animation
            startJumpingAnimation();
            
            // Save to history
            saveToHistory(name, age, gender, height * 100, weight, bmi, lastBMICategory);
            
            Toast.makeText(getContext(), "BMI calculated and saved to history!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Please enter all details", Toast.LENGTH_SHORT).show();
        }
    }
    
    // Public method to clear inputs (can be called from toolbar)
    public void clearInputs() {
        nameInput.setText("");
        ageInput.setText("");
        heightInput.setText("");
        weightInput.setText("");
        genderRadioGroup.check(R.id.radio_male); // Reset to male
        resultView.setText("");
        lastCalculatedBMI = 0f;
        lastBMICategory = "";
        lastGender = "";
        Toast.makeText(getContext(), "Inputs cleared", Toast.LENGTH_SHORT).show();
    }
    
    // Public method to save current result (can be called from toolbar)
    public void saveCurrentResult() {
        if (lastCalculatedBMI > 0) {
            // The result is already saved in history when calculated
            Toast.makeText(getContext(), "BMI result already saved to history", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "No BMI result to save. Please calculate first.", Toast.LENGTH_SHORT).show();
        }
    }
    
    // Public method to show history (can be called from toolbar)
    public void showHistory() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String history = prefs.getString(KEY_HISTORY, "No BMI history available");
        
        // Create a simple dialog to show history
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle("BMI History")
               .setMessage(history)
               .setPositiveButton("OK", null)
               .show();
    }
    
    private void saveToHistory(String name, int age, String gender, float height, float weight, float bmi, String category) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String existingHistory = prefs.getString(KEY_HISTORY, "");
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        
        String newEntry = String.format("%s | %s | Age: %d | Gender: %s | Height: %.1fcm | Weight: %.1fkg | BMI: %.2f | %s\n", 
                timestamp, name, age, gender, height, weight, bmi, category);
        
        String updatedHistory = newEntry + existingHistory;
        
        // Keep only last 10 entries
        String[] entries = updatedHistory.split("\n");
        if (entries.length > 10) {
            StringBuilder limitedHistory = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                if (!entries[i].trim().isEmpty()) {
                    limitedHistory.append(entries[i]).append("\n");
                }
            }
            updatedHistory = limitedHistory.toString();
        }
        
        prefs.edit().putString(KEY_HISTORY, updatedHistory).apply();
    }
    
    // Helper method to get selected gender
    private String getSelectedGender() {
        int selectedId = genderRadioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.radio_male) {
            return "Male";
        } else if (selectedId == R.id.radio_female) {
            return "Female";
        } else {
            return "Male"; // Default to male if nothing is selected
        }
    }
    
    private String getBMICategory(float bmi, int age, String gender) {
        if (age < 18) {
            // For children and teens, BMI categories are different
            if (bmi < 18.5) return "Underweight";
            else if (bmi < 25) return "Normal weight";
            else if (bmi < 30) return "Overweight";
            else return "Obese";
        } else {
            // For adults - gender-specific ranges
            if (gender.equalsIgnoreCase("Male")) {
                if (bmi < 18.5) return "Underweight";
                else if (bmi < 24.9) return "Normal weight";
                else if (bmi < 29.9) return "Overweight";
                else return "Obese";
            } else {
                // Female-specific ranges (slightly different)
                if (bmi < 18.5) return "Underweight";
                else if (bmi < 24.0) return "Normal weight";
                else if (bmi < 28.9) return "Overweight";
                else return "Obese";
            }
        }
    }
    
    private void startJumpingAnimation() {
        if (jumpingMan == null) return;
        
        isJumping = true;
        jumpingMan.setVisibility(View.VISIBLE);
        
        // Reset position
        jumpingMan.setTranslationY(0);
        jumpingMan.setScaleX(1f);
        jumpingMan.setScaleY(1f);
        
        // Create jump animation
        ObjectAnimator jumpUp = ObjectAnimator.ofFloat(jumpingMan, "translationY", -200f);
        jumpUp.setDuration(300);
        
        ObjectAnimator jumpDown = ObjectAnimator.ofFloat(jumpingMan, "translationY", 0f);
        jumpDown.setDuration(300);
        
        // Create squash and stretch effect
        ObjectAnimator stretchX = ObjectAnimator.ofFloat(jumpingMan, "scaleX", 1.2f);
        stretchX.setDuration(150);
        
        ObjectAnimator stretchY = ObjectAnimator.ofFloat(jumpingMan, "scaleY", 0.8f);
        stretchY.setDuration(150);
        
        ObjectAnimator resetX = ObjectAnimator.ofFloat(jumpingMan, "scaleX", 1f);
        resetX.setDuration(150);
        
        ObjectAnimator resetY = ObjectAnimator.ofFloat(jumpingMan, "scaleY", 1f);
        resetY.setDuration(150);
        
        // Create animation sequence
        final AnimatorSet jumpAnimation = new AnimatorSet();
        jumpAnimation.play(jumpUp).with(stretchX).with(stretchY);
        jumpAnimation.play(jumpDown).after(jumpUp);
        jumpAnimation.play(resetX).with(resetY).after(jumpDown);
        
        // Add listener to handle animation end
        jumpAnimation.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {}
            
            @Override
            public void onAnimationEnd(Animator animation) {
                isJumping = false;
                // Optional: Hide the man after animation completes
                // jumpingMan.setVisibility(View.INVISIBLE);
            }
            
            @Override
            public void onAnimationCancel(Animator animation) {
                isJumping = false;
            }
            
            @Override
            public void onAnimationRepeat(Animator animation) {}
        });
        
        // Start the animation
        jumpAnimation.start();
    }
} 