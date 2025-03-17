package com.example.zenstate;

import android.content.Intent;
import android.content.IntentFilter;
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

    private FirebaseAuth mAuth;
    private NavigationHelper navigationHelper;
    private ZenStatePreferences zenStatePrefs;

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
        zenStatePrefs = new ZenStatePreferences(this);


    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        boolean isNewUser = zenStatePrefs.getIsNewUser();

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
}