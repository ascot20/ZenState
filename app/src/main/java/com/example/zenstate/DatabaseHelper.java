package com.example.zenstate;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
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
                .add(user)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }

    public void getUserFromDB(String userId, UserCallBack userCallBack){
        db.collection(COLLECTION_REF)
                .document(userId)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        Log.d(TAG, "DocumentSnap retrieved successfully");
                        User user = documentSnapshot.toObject(User.class);
                        userCallBack.onCallBack(user);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error retrieving document", e);
                        userCallBack.onCallBack(null);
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
