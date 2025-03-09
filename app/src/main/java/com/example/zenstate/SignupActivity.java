package com.example.zenstate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

public class SignupActivity extends AppCompatActivity {

    private static final String TAG = "Sign Up Request";
    private final int MAX_CHARS = 6;
    private FirebaseAuth mAuth;
    private Button signUpButton;
    private TextInputLayout usernameTextField;
    private TextInputLayout emailTextField;
    private TextInputLayout passwordTextField;
    private int startYear;
    private TextView loginTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        usernameTextField = findViewById(R.id.username_textfield);
        emailTextField = findViewById(R.id.email_textfield);
        passwordTextField = findViewById(R.id.password_textfield);
        signUpButton = findViewById(R.id.create_account_button);
        loginTextView = findViewById(R.id.log_in_textView);

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameTextField.getEditText().getText().toString();
                String email = emailTextField.getEditText().getText().toString();
                String password = passwordTextField.getEditText().getText().toString();

                if (validateInputs(username, email, password)) {
                    signUpUser(email, password);
                }

            }
        });

        loginTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToLogin();
            }
        });

    }

    private void signUpUser(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser currentUser = mAuth.getCurrentUser();
                            navigateToApp(currentUser);
                        } else {
                            Exception exception = task.getException();

                            if (exception instanceof FirebaseAuthWeakPasswordException) {
                                passwordTextField.setError("Password less than 6 characters");
                            } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                emailTextField.setError("Email badly formatted");
                            } else if (exception instanceof FirebaseAuthUserCollisionException) {
                                emailTextField.setError("User already exists");
                            } else {
                                Log.w(TAG, "createUserWithEmail:failure");
                                Toast.makeText(SignupActivity.this, "Authentication failed",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    private void navigateToApp(FirebaseUser user) {
        Intent intent = new Intent(this, AppActivity.class);
        intent.putExtra(getString(R.string.current_user), user);
        startActivity(intent);
        finish();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LogInActivity.class);
        startActivity(intent);
    }

    private boolean validateInputs(String username, String email, String password) {
        boolean isValid = true;

        if (username.isEmpty()) {
            usernameTextField.setError("*required");
            isValid = false;
        } else if (username.length() > MAX_CHARS) {
            usernameTextField.setError("Maximum six characters");
            isValid = false;
        } else {
            usernameTextField.setError(null);
        }

        if (email.isEmpty()) {
            emailTextField.setError("*required");
            isValid = false;
        } else {
            emailTextField.setError(null);
        }
        if (password.isEmpty()) {
            passwordTextField.setError("*required");
            isValid = false;
        } else {
            passwordTextField.setError(null);
        }

        return isValid;
    }
}