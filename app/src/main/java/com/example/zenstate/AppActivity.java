package com.example.zenstate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class AppActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private BottomNavigationView bottomNavigationView;
    MaterialToolbar topAppBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_app);

        if(savedInstanceState == null){
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.app_fragment_container_view, new HomeFragment())
                    .commit();
        }

        mAuth = FirebaseAuth.getInstance();
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        topAppBar = findViewById(R.id.top_app_bar);

        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.app_fragment_container_view, new HomeFragment())
                        .commit();
            }
        });

        handleBottomNavigation(bottomNavigationView);
    }

    private void signOutUser() {
        mAuth.signOut();
        navigateToLogin();
    }

    private void handleBottomNavigation(BottomNavigationView bottomNavigationView){
        bottomNavigationView.setOnItemSelectedListener(item ->{
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if(itemId == R.id.home_nav){
                selectedFragment = new HomeFragment();
            }else if(itemId == R.id.add_task_nav){
                selectedFragment = new AddTaskFragment();
            }else if (itemId == R.id.options_nav){
                selectedFragment = new OptionsFragment();
            }

            if(selectedFragment != null){
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.app_fragment_container_view, selectedFragment)
                        .commit();
            }
            return true;
        });
    }
    private void navigateToLogin() {
        Intent intent = new Intent(this, LogInActivity.class);
        startActivity(intent);
        finish();
    }


}