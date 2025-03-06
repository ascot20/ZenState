package com.example.zenstate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AppActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    Button signOutUserButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_app);

        mAuth = FirebaseAuth.getInstance();
    }

    private void signOutUser(){
        mAuth.signOut();
        navigateToLogin();
    }

    private void navigateToLogin(){
        Intent intent = new Intent(this, LogInActivity.class);
        startActivity(intent);
        finish();
    }
}