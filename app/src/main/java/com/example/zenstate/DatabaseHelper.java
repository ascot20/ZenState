package com.example.zenstate;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Map;

public class DatabaseHelper {
    private FirebaseFirestore db;
    private final String COLLECTION_REF = "users";
    private final String TAG = "DatabaseHelper";
    private static DatabaseHelper instance;

    private  DatabaseHelper(){
        db = FirebaseFirestore.getInstance();
    }

    public static DatabaseHelper getInstance(){
        if(instance==null){
            instance = new DatabaseHelper();
        }
        return instance;
    }

    public void saveUserToDB(User user){

        db.collection(COLLECTION_REF)
                .document(user.getUserID())
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void avoid) {
                        Log.d(TAG, "DocumentSnapshot added with ID: ");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }


    public void getUserFromDB(String userId, DatabaseCallback callBack){
        db.collection(COLLECTION_REF)
                .document(userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if(task.isSuccessful()){
                            Log.d(TAG, "DocumentSnap retrieved successfully");
                            User user = task.getResult().toObject(User.class);
                            callBack.onSuccess(user);
                        }else{
                            Exception e = task.getException();
                            Log.w(TAG, "Error retrieving document", e);

                            callBack.onFailure(e);
                        }
                    }
                });
    }

    public void updateUserDB(String userId, Map<String, Object> updates){
        db.collection(COLLECTION_REF)
                .document(userId)
                .update(updates)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Log.d(TAG, "DocumentSnapshot successfully updated!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error updating document", e);
                    }
                });

    }
}
