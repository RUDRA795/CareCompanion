package com.healthtool.carecompanionz;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

public class PermissionDialog extends Dialog {

    private static final String PREFS_NAME = "app_permissions";
    private static final String KEY_PERMISSIONS_ACCEPTED = "permissions_accepted";

    public PermissionDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_permissions, null);
        setContentView(view);

        TextView textTitle = view.findViewById(R.id.text_permission_title);
        TextView textDescription = view.findViewById(R.id.text_permission_description);
        Button btnAccept = view.findViewById(R.id.btn_accept_permissions);
        Button btnDecline = view.findViewById(R.id.btn_decline_permissions);

        textTitle.setText("Trust & Security");
        textDescription.setText(
            "Welcome to Care Companionz!\n\n" +
            "This app requires the following permissions to function properly:\n\n" +
            "• Internet Access: To provide health information and updates\n" +
            "• Storage Access: To save your health data locally\n" +
            "• Network State: To check connectivity status\n\n" +
            "Your privacy and data security are our top priority:\n" +
            "• All data is stored locally on your device\n" +
            "• No personal information is shared with third parties\n" +
            "• You have full control over your data\n\n" +
            "By accepting, you agree to our privacy policy and terms of use."
        );

        btnAccept.setOnClickListener(v -> {
            // Save that permissions were accepted
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_PERMISSIONS_ACCEPTED, true).apply();
            
            dismiss();
        });

        btnDecline.setOnClickListener(v -> {
            // Close the app if permissions are declined
            android.os.Process.killProcess(android.os.Process.myPid());
        });
    }

    public static boolean shouldShowDialog(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return !prefs.getBoolean(KEY_PERMISSIONS_ACCEPTED, false);
    }
} 