package com.example.zenstate;

import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthHelper {
    private static final String TAG = "AuthHelper";
    private FirebaseAuth mAuth;
    private static AuthHelper instance;
    private User currentUser;

    private AuthHelper() {
        mAuth = FirebaseAuth.getInstance();
    }

    public static AuthHelper getInstance() {
        if (instance == null) {
            instance = new AuthHelper();
        }
        return instance;
    }

    public String getCurrentUserId(){
        return mAuth.getCurrentUser() != null? mAuth.getCurrentUser().getUid():null;
    }

    public void loadUserFromDB(DatabaseCallback callback){
        if(currentUser != null){
            callback.onSuccess(currentUser);
            return;
        }

        String userId = getCurrentUserId();

        if(userId != null){
            DatabaseHelper.getInstance().getUserFromDB(userId, new DatabaseCallback() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    callback.onSuccess(user);
                }

                @Override
                public void onFailure(Exception e) {
                    Log.w(TAG,"could not load user", e);
                    callback.onFailure(e);
                }
            });
        }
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

    public User getCurrentUser(){
        return currentUser;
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
