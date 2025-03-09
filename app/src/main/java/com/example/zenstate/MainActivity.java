package com.example.zenstate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private final boolean isFirstTimeUserDefault = true;
    private FirebaseAuth mAuth;
    private NavigationHelper navigationHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        navigationHelper = NavigationHelper.getInstance();
    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        boolean isNewUser = checkNewUser();

        if(currentUser != null && !isNewUser){
            navigationHelper.navigateToActivity(MainActivity.this, AppActivity.class, null);
            finish();
        }
        else if(currentUser == null && !isNewUser){
            navigationHelper.navigateToActivity(MainActivity.this, LogInActivity.class, null);
            finish();
        }
        else{
            navigationHelper.navigateToActivity(MainActivity.this, OnboardingActivity.class, null);
            finish();
        }
    }

    private boolean checkNewUser(){
        SharedPreferences sharedPref =
                getSharedPreferences(getString(R.string.preference_file_key), MODE_PRIVATE);

        return sharedPref.getBoolean(getString(R.string.is_first_time_user_key),
                isFirstTimeUserDefault);
    }

}