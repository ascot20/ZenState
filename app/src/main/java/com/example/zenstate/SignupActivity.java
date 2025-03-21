package com.example.zenstate;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;
import java.util.Objects;

public class SignupActivity extends AppCompatActivity {

    private final int MAX_CHARS = 10;

    private Button signUpButton;
    private TextInputLayout usernameTextField;
    private TextInputLayout emailTextField;
    private TextInputLayout passwordTextField;
    private TextView loginTextView;

    private NavigationHelper navigationHelper;
    private AuthHelper authHelper;
    private DatabaseHelper databaseHelper;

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

        navigationHelper = NavigationHelper.getInstance();
        authHelper = AuthHelper.getInstance();
        databaseHelper = DatabaseHelper.getInstance();

        usernameTextField = findViewById(R.id.username_textfield);
        emailTextField = findViewById(R.id.email_textfield);
        passwordTextField = findViewById(R.id.password_textfield);
        signUpButton = findViewById(R.id.create_account_button);
        loginTextView = findViewById(R.id.log_in_textView);

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username =
                        Objects.requireNonNull(usernameTextField.getEditText()).getText().toString();
                String email =
                        Objects.requireNonNull(emailTextField.getEditText()).getText().toString();
                String password =
                        Objects.requireNonNull(passwordTextField.getEditText()).getText().toString();

                if (validateInputs(username, email, password)) {
                    authHelper.signUpUser(email, password, new AuthCallback() {
                        @Override
                        public void onSuccess(FirebaseUser user) {
                            //save new user to database
                            int startYear = Calendar.getInstance().get(Calendar.YEAR);
                            User newUser = new User(user.getUid(), username, email, startYear);
                            databaseHelper.saveUserToDB(newUser);

                            navigationHelper.navigateToActivity(SignupActivity.this,
                                    AppActivity.class, null);
                            finish();
                        }

                        @Override
                        public void onFailure(Exception e) {
                            if (e instanceof FirebaseAuthWeakPasswordException) {
                                passwordTextField.setError("Password must be more than 6 " +
                                        "characters");
                            } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                                emailTextField.setError("Email badly formatted");
                            } else if (e instanceof FirebaseAuthUserCollisionException) {
                                emailTextField.setError("User already exists");
                            } else {
                                Toast.makeText(SignupActivity.this, "Authentication failed",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }

            }
        });

        loginTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigationHelper.navigateToActivity(SignupActivity.this, LogInActivity.class, null);
            }
        });

    }

    private boolean validateInputs(String username, String email, String password) {
        boolean isValid = true;

        if (username.isEmpty()) {
            usernameTextField.setError("*required");
            isValid = false;
        } else if (username.length() > MAX_CHARS) {
            usernameTextField.setError("Maximum ten characters");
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