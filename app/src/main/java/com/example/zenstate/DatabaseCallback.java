package com.example.zenstate;

public interface DatabaseCallback {
    void onSuccess(User user);
    void onFailure(Exception e);
}
