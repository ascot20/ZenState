package com.example.zenstate;

import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;

public class AuthHelper {
    private static final String TAG = "AuthHelper";
    private FirebaseAuth mAuth;
    private static AuthHelper instance;

    private AuthHelper() {
        mAuth = FirebaseAuth.getInstance();
    }

    public static AuthHelper getInstance() {
        if (instance == null) {
            instance = new AuthHelper();
        }
        return instance;
    }

    public void signUpUser(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            Log.d(TAG, "createUserWithEmail:success");

                            callback.onSuccess(user);
                        } else {
                            Exception e = task.getException();
                            Log.w(TAG, "createUserWithEmail:failure", e);

                            callback.onFailure(e);
                        }
                    }
                });
    }

    public void loginUser(String email, String password, AuthCallback callback){
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(task.isSuccessful()){
                            FirebaseUser user = mAuth.getCurrentUser();
                            Log.d(TAG, "signInWithEmail:success");

                            callback.onSuccess(user);
                        }else{
                            Exception e = task.getException();
                            Log.w(TAG, "signInWithEmail:failure", e);

                            callback.onFailure(e);
                        }
                    }
                });
    }

    public void signOutUser(){
        mAuth.signOut();
        Log.d(TAG, "User sign out success");
    }

    public FirebaseUser getCurrentUser(){
        return mAuth.getCurrentUser();
    }

    public void deleteUser(AuthCallback callback){
        FirebaseUser user = mAuth.getCurrentUser();

        if(user != null){
            user.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if(task.isSuccessful()){
                        Log.d(TAG, "User delete success");

                        callback.onSuccess(null);
                    }else{
                        Exception e = task.getException();
                        Log.w(TAG, "User delete failure", e);

                        callback.onFailure(e);
                    }
                }
            });
        }
    }
}
