package com.example.zenstate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class NavigationHelper {
    private static NavigationHelper instance;

    private NavigationHelper(){}

    public static NavigationHelper getInstance() {
        if(instance == null){
            instance = new NavigationHelper();
        }
        return instance;
    }

    public void navigateToActivity(Context context, Class destination, Bundle extras){
        Intent intent = new Intent(context, destination);

        if(extras != null){
            intent.putExtras(extras);
        }
        context.startActivity(intent);
    }

    public void replaceFragment(FragmentManager fragmentManager,Fragment fragment, int containerId, boolean addToBacKStack){
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(containerId,fragment);
        transaction.setReorderingAllowed(true);

        if(addToBacKStack){
            transaction.addToBackStack(null);
        }

        transaction.commit();
    }
}
