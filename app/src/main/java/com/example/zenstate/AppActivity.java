package com.example.zenstate;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AppActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar topAppBar;
    private NavigationHelper navigationHelper;
    private AuthHelper authHelper;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_app);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });

        authHelper = AuthHelper.getInstance();
        navigationHelper = NavigationHelper.getInstance();
        databaseHelper = DatabaseHelper.getInstance();


        if (savedInstanceState == null) {
            navigationHelper.replaceFragment(getSupportFragmentManager(), new HomeFragment(),
                    R.id.app_fragment_container_view, false);
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        topAppBar = findViewById(R.id.top_app_bar);

        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigationHelper.replaceFragment(getSupportFragmentManager(), new HomeFragment(),
                        R.id.app_fragment_container_view, false);
                bottomNavigationView.setSelectedItemId(R.id.home_nav);
            }
        });

        topAppBar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.profile) {
                authHelper.signOutUser();
                navigationHelper.navigateToActivity(AppActivity.this, LogInActivity.class
                        , null);
            }
            return true;
        });

        handleBottomNavigation(bottomNavigationView);
    }

    @Override
    protected void onStop() {
        super.onStop();
        User user = authHelper.getCurrentUser();
        if (user != null) {
            databaseHelper.saveUserToDB(user);
        }
    }

    private void handleBottomNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.home_nav) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.add_task_nav) {
                selectedFragment = new AddTaskFragment();
            } else if (itemId == R.id.options_nav) {
                selectedFragment = new OptionsFragment();
            }

            if (selectedFragment != null) {
                navigationHelper.replaceFragment(getSupportFragmentManager(), selectedFragment,
                        R.id.app_fragment_container_view, false);
            }
            return true;
        });
    }

    public void setBottomNavigationSelection(int itemId){
        bottomNavigationView.setSelectedItemId(itemId);
    }
}