package com.example.zenstate;

import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.appbar.MaterialToolbar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    public HomeFragment() {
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
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        MaterialToolbar topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        topAppBar.setTitle("Home");

        TextView userGreetingTV = view.findViewById(R.id.user_greeting_tv);

        createStreakView(view);
        createMonthsView(view);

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

    private void createStreakView(View view) {
        RecyclerView streakRecyclerView = view.findViewById(R.id.streak_recycler_view);
        streakRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 25));

        List<Streak> streaks = getStreaks(2025);
        StreakAdapter streakAdapter = new StreakAdapter(streaks);

        streakRecyclerView.setAdapter(streakAdapter);
    }

    private List<Streak> getStreaks(int year) {
        List<Streak> streaks = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate startDate = LocalDate.of(year, 1, 1);
            int daysInYear = startDate.isLeapYear() ? 366 : 365;

            for (int i = 0; i < daysInYear; i++) {
                streaks.add(new Streak());
            }
        }
        return streaks;
    }
}