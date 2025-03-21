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
import com.google.firebase.auth.FirebaseUser;

import java.util.Objects;

public class LogInActivity extends AppCompatActivity {

    private TextInputLayout emailTextField;
    private TextInputLayout passwordTextField;
    private Button loginButton;
    private TextView signupTextView;

    private NavigationHelper navigationHelper;
    private AuthHelper authHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        navigationHelper = NavigationHelper.getInstance();
        authHelper = AuthHelper.getInstance();

        emailTextField = findViewById(R.id.email_textfield);
        passwordTextField = findViewById(R.id.password_textfield);
        loginButton = findViewById(R.id.login_button);
        signupTextView = findViewById(R.id.signup_textView);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email =
                        Objects.requireNonNull(emailTextField.getEditText()).getText().toString();
                String password =
                        Objects.requireNonNull(passwordTextField.getEditText()).getText().toString();

                if (validateInputs(email, password)) {
                    authHelper.loginUser(email, password, new AuthCallback() {
                        @Override
                        public void onSuccess(FirebaseUser user) {
                            navigationHelper.navigateToActivity(LogInActivity.this,
                                    AppActivity.class, null);
                            finish();
                        }

                        @Override
                        public void onFailure(Exception e) {
                            if (e instanceof FirebaseAuthInvalidCredentialsException) {
                                passwordTextField.setError("User does not exist or incorrect " +
                                        "password");
                            } else {
                                Toast.makeText(LogInActivity.this, e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
        });

        signupTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigationHelper.navigateToActivity(LogInActivity.this, SignupActivity.class, null);
            }
        });

    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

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