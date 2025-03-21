package com.example.zenstate;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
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
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView noTaskTV;
    private MaterialToolbar topAppBar;
    private TextView userGreetingTV;
    private MaterialAutoCompleteTextView yearDropDownMenu;

    private AuthHelper authHelper;
    private NavigationHelper navigationHelper;
    private User loadedUser;
    private ZenStatePreferences zenStatePref;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authHelper = AuthHelper.getInstance();
        navigationHelper = NavigationHelper.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        //Initialize views
        topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        userGreetingTV = view.findViewById(R.id.user_greeting_tv);
        yearDropDownMenu = view.findViewById(R.id.year_menu);
        noTaskTV = view.findViewById(R.id.no_tasks_text_view);

        topAppBar.setTitle("ZenState");
        topAppBar.setTitleTextColor(ContextCompat.getColor(requireContext(),
                R.color.md_theme_primary));
        topAppBar.setTitleTextAppearance(getContext(), R.style.AppTitleStyle);
        topAppBar.setNavigationIcon(null);
        topAppBar.setTitleCentered(false);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        createMonthsView(view);

        authHelper.loadUserFromDB(new DatabaseCallback() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded() || getContext() == null) {
                    return;
                }

                if (user == null) {
                    navigationHelper.navigateToActivity(requireContext(), LogInActivity.class,
                            null);
                    requireActivity().finish();
                    return;
                }

                loadedUser = user;
                userGreetingTV.setText("Hi " + loadedUser.getUsername());

                List<String> yearKeys = new ArrayList<>(loadedUser.getYearStreaks().keySet());
                yearDropDownMenu.setSimpleItems(yearKeys.toArray(new String[0]));

                String currentYear = String.valueOf(LocalDate.now().getYear());
                yearDropDownMenu.setText(currentYear, false);

                loadTasksForToday(view, currentYear);
                createStreakView(view, currentYear);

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

                checkZenSessionExist(view);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createMonthsView(View view) {
        RecyclerView monthsRecyclerView = view.findViewById(R.id.months_recycler_view);
        monthsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<String> months = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug",
                "Sep", "Oct", "Nov", "Dec");
        MonthAdapter monthAdapter = new MonthAdapter(months);

        monthsRecyclerView.setAdapter(monthAdapter);
    }

    private void createStreakView(View view, String selectedYear) {
        RecyclerView streakRecyclerView = view.findViewById(R.id.streak_recycler_view);
        streakRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 25));

        List<Streak> streaks = loadedUser.getYearStreaks().get(selectedYear);
        StreakAdapter streakAdapter = new StreakAdapter(streaks);

        streakRecyclerView.setAdapter(streakAdapter);
    }

    private void loadTasksForToday(View view, String selectedYear) {
        RecyclerView taskRecyclerView = view.findViewById(R.id.tasks_recycler_view);
        taskRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.VERTICAL);
        taskRecyclerView.addItemDecoration(dividerItemDecoration);

        LocalDate todayDate = LocalDate.now();
        List<Streak> streaks = loadedUser.getYearStreaks().get(selectedYear);

        //if streaks do not exist create
        if (streaks == null) {
            streaks = Utils.initializeStreaksForYear(Integer.parseInt(selectedYear));
            loadedUser.getYearStreaks().put(selectedYear, streaks);
        }

        Streak todayStreak = null;
        for (Streak streak : streaks) {
            if (streak.getDate().equals(todayDate.format(DATE_FORMAT))) {
                todayStreak = streak;
                break;
            }
        }

        if (todayStreak != null && todayStreak.getTasks() != null && !todayStreak.getTasks().isEmpty()) {
            TaskAdapter taskAdapter = new TaskAdapter(todayStreak);
            taskRecyclerView.setAdapter(taskAdapter);
            noTaskTV.setVisibility(View.GONE);
        } else {
            taskRecyclerView.setAdapter(null);
            noTaskTV.setVisibility(View.VISIBLE);
        }
    }

    private void checkZenSessionExist(View view) {
        zenStatePref = new ZenStatePreferences(requireContext());

        if (zenStatePref.getZenDays().isEmpty() || zenStatePref.getZenStartTime().isEmpty() || zenStatePref.getZenEndTime().isEmpty()) {
            Snackbar.make(view, "No zen session set. Create zen session",
                            Snackbar.LENGTH_INDEFINITE)
                    .setAction("Create", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (!isAdded() || !isResumed()) {
                                return;
                            }

                            navigationHelper.replaceFragment(getParentFragmentManager(),
                                    new OptionsFragment(),
                                    R.id.app_fragment_container_view, false);

                            AppActivity activity = (AppActivity) getActivity();
                            if (activity != null) {
                                activity.setBottomNavigationSelection(R.id.options_nav);
                            }
                        }
                    }).show();
        }
    }
}