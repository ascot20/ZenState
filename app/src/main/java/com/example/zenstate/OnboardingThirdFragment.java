package com.example.zenstate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

public class OnboardingThirdFragment extends Fragment {
    private final boolean IS_NEW_USER = false;

    public OnboardingThirdFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_onboarding_third, container, false);

        Button nextButton = view.findViewById(R.id.next_button);
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                writeToSharedPreferences();
                navigateToSignup();
            }
        });
        return view;
    }

    private void writeToSharedPreferences(){
        SharedPreferences sharedPref =
                getActivity().getSharedPreferences(getString(R.string.preference_file_key), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putBoolean(getString(R.string.is_first_time_user_key), IS_NEW_USER);
        editor.apply();
    }

    private void navigateToSignup(){
        Intent intent = new Intent(getActivity(), SignupActivity.class);
        startActivity(intent);
        getActivity().finish();
    }
}