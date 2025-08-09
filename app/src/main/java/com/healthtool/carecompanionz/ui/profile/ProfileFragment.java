package com.healthtool.carecompanionz.ui.profile;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.healthtool.carecompanionz.R;

public class ProfileFragment extends Fragment {
    private static final String PREFS_NAME = "user_profile";
    private static final String KEY_NAME = "name";
    private static final String KEY_AGE = "age";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        EditText nameInput = view.findViewById(R.id.input_name);
        EditText ageInput = view.findViewById(R.id.input_age);
        Button saveBtn = view.findViewById(R.id.btn_save_profile);

        saveBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString();
            String ageStr = ageInput.getText().toString();
            if (!TextUtils.isEmpty(name) && !TextUtils.isEmpty(ageStr)) {
                int age = Integer.parseInt(ageStr);
                SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(KEY_NAME, name).putInt(KEY_AGE, age).apply();
                Toast.makeText(getContext(), "Profile saved!", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).navigateUp();
            } else {
                Toast.makeText(getContext(), R.string.enter_name_age, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
} 