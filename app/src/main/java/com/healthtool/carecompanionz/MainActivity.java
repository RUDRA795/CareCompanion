package com.healthtool.carecompanionz;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.content.Intent;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;
import androidx.appcompat.app.AppCompatDelegate;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.healthtool.carecompanionz.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme before setting content view
        applySavedTheme();

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);
        binding.appBarMain.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
            }
        });
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_gallery, R.id.nav_slideshow)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        
        // Add navigation listener to update toolbar for BMI
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.nav_bmi) {
                // Update toolbar for BMI
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("BMI Calculator");
                    getSupportActionBar().setSubtitle("Calculate Body Mass Index");
                }
            } else {
                // Reset toolbar for other fragments
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Care Companion");
                    getSupportActionBar().setSubtitle("Health Tools");
                }
            }
            // Invalidate options menu to update toolbar items
            invalidateOptionsMenu();
        });

        // Show permission dialog if it's the first time
        if (PermissionDialog.shouldShowDialog(this)) {
            showPermissionDialog();
        }
    }

    private void showPermissionDialog() {
        PermissionDialog dialog = new PermissionDialog(this);
        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        
        // Check current destination and inflate appropriate menu
        try {
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            if (navController.getCurrentDestination() != null) {
                int currentDestination = navController.getCurrentDestination().getId();
                
                if (currentDestination == R.id.nav_bmi) {
                    // Inflate BMI-specific menu
                    getMenuInflater().inflate(R.menu.bmi_menu, menu);
                }
            }
        } catch (Exception e) {
            // Handle case where NavController is not ready yet
            // Just inflate the main menu
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_bmi_calculator) {
            // Navigate to BMI calculator fragment
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.nav_bmi);
            return true;
        } else if (id == R.id.action_add_profile) {
            // Navigate to profile fragment or show add profile dialog
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.nav_profile);
            return true;
        } else if (id == R.id.action_settings) {
            // Navigate to settings fragment
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.nav_settings);
            return true;
        } else if (id == R.id.action_calculate_bmi) {
            // Trigger BMI calculation
            triggerBMICalculation();
            return true;
        } else if (id == R.id.action_clear_bmi) {
            // Clear BMI inputs
            clearBMIInputs();
            return true;
        } else if (id == R.id.action_save_bmi) {
            // Save BMI result
            saveBMIResult();
            return true;
        } else if (id == R.id.action_bmi_history) {
            // Show BMI history
            showBMIHistory();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void applySavedTheme() {
        SharedPreferences prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        int themeMode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(themeMode);
    }

    // BMI-specific toolbar methods
    private void triggerBMICalculation() {
        try {
            // Find the BMI fragment and trigger calculation
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.nav_bmi) {
                // Get the current BMI fragment and call its calculate method
                androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (currentFragment instanceof com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) {
                    ((com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) currentFragment).calculateBMI();
                }
            }
        } catch (Exception e) {
            // Handle any exceptions
        }
    }

    private void clearBMIInputs() {
        try {
            // Find the BMI fragment and clear inputs
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.nav_bmi) {
                // Get the current BMI fragment and call its clear method
                androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (currentFragment instanceof com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) {
                    ((com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) currentFragment).clearInputs();
                }
            }
        } catch (Exception e) {
            // Handle any exceptions
        }
    }

    private void saveBMIResult() {
        try {
            // Save the current BMI result
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.nav_bmi) {
                // Get the current BMI fragment and call its save method
                androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (currentFragment instanceof com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) {
                    ((com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) currentFragment).saveCurrentResult();
                }
            }
        } catch (Exception e) {
            // Handle any exceptions
        }
    }

    private void showBMIHistory() {
        try {
            // Show BMI calculation history
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == R.id.nav_bmi) {
                // Get the current BMI fragment and call its history method
                androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (currentFragment instanceof com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) {
                    ((com.healthtool.carecompanionz.ui.bmi.BMICalculatorFragment) currentFragment).showHistory();
                }
            }
        } catch (Exception e) {
            // Handle any exceptions
        }
    }
}