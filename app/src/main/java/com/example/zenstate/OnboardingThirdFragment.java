package com.example.zenstate;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

public class OnboardingThirdFragment extends Fragment {

    private NavigationHelper navigationHelper;
    private ZenStatePreferences zenStatePrefs;

    public OnboardingThirdFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        navigationHelper = NavigationHelper.getInstance();
        zenStatePrefs = new ZenStatePreferences(getContext());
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
                zenStatePrefs.changeUserStatus();
                navigationHelper.navigateToActivity(getContext(), SignupActivity.class, null);
                getActivity().finish();
            }
        });
        return view;
    }
}