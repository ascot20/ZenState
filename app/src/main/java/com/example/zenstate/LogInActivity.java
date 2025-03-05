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
import com.google.firebase.auth.FirebaseUser;

public class LogInActivity extends AppCompatActivity {

    private final String TAG = "Sign In Request";
    private TextInputLayout emailTextField;
    private TextInputLayout passwordTextField;
    private Button loginButton;
    private TextView signupTextView;
    private FirebaseAuth mAuth;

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

        mAuth = FirebaseAuth.getInstance();

        emailTextField = findViewById(R.id.email_textfield);
        passwordTextField = findViewById(R.id.password_textfield);
        loginButton = findViewById(R.id.login_button);
        signupTextView = findViewById(R.id.signup_textView);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailTextField.getEditText().getText().toString();
                String password = passwordTextField.getEditText().getText().toString();

                if (validateInputs(email, password)) {
                    loginUser(email, password);
                }
            }
        });

        signupTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToSignup();
            }
        });

    }

    private void loginUser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser currentUser = mAuth.getCurrentUser();
                            Log.d(TAG, "signInWithEmail:success");
                            navigateToHome(currentUser);
                        } else {
                            Exception exception = task.getException();

                            if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                passwordTextField.setError("User does not exist or incorrect " +
                                        "password");
                            } else {
                                Log.w(TAG, "signInWithEmail:failure");
                                Toast.makeText(LogInActivity.this, exception.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                    }
                });
    }

    private void navigateToHome(FirebaseUser user) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(getString(R.string.current_user), user);
        startActivity(intent);
        finish();
    }

    private void navigateToSignup() {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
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