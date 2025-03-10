package com.example.zenstate;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {
    private DatabaseHelper databaseHelper;
    private AuthHelper authHelper;
    private User userData;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authHelper = AuthHelper.getInstance();
        databaseHelper = DatabaseHelper.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        //Initialize views
        MaterialToolbar topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        TextView userGreetingTV = view.findViewById(R.id.user_greeting_tv);
        MaterialAutoCompleteTextView yearDropDownMenu = view.findViewById(R.id.year_menu);

        FirebaseUser currentUser = authHelper.getCurrentUser();
        String userId = currentUser.getUid();

        databaseHelper.getUserFromDB(userId, new DatabaseCallback() {
            @Override
            public void onSuccess(User user) {
                userData = user;
                userGreetingTV.setText("Hi " + userData.getUsername());

                List<String> yearKeys = new ArrayList<>(userData.getYearStreaks().keySet());
                yearDropDownMenu.setSimpleItems(yearKeys.toArray(new String[0]));
                yearDropDownMenu.setText(yearKeys.get(0), false);

                createStreakView(view, yearKeys.get(0));

                yearDropDownMenu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view1, int position,
                                               long id) {
                        String selectedYear = yearKeys.get(position);

                        createStreakView(view, selectedYear);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                });

                createMonthsView(view);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Error getting data", Toast.LENGTH_SHORT).show();
            }
        });


        topAppBar.setTitle("Home");

        return view;
    }

    private void createMonthsView(View view) {
        RecyclerView monthsRecyclerView = view.findViewById(R.id.months_recycler_view);
        monthsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<String> months = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug",
                "Sep", "Oct", "Nov", "Dec");
        MonthAdapter monthAdapter = new MonthAdapter(months);

        monthsRecyclerView.setAdapter(monthAdapter);
    }

    private void createStreakView(View view, String selectedYear) {
        RecyclerView streakRecyclerView = view.findViewById(R.id.streak_recycler_view);
        streakRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 25));

        List<Streak> streaks = userData.getYearStreaks().get(selectedYear);
        StreakAdapter streakAdapter = new StreakAdapter(streaks);

        streakRecyclerView.setAdapter(streakAdapter);
    }
}