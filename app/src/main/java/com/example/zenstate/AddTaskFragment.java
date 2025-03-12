package com.example.zenstate;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddTaskFragment extends Fragment {
    private AuthHelper authHelper;
    private User loadedUser;
    private final String TAG = "DATE_PICKER";
    private TextInputEditText dateEditText;
    private final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy",
            Locale.getDefault());

    public AddTaskFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authHelper = AuthHelper.getInstance();
        loadedUser = authHelper.getCurrentUser();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_add_task, container, false);
        MaterialToolbar topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        TextInputLayout dateLayout = view.findViewById(R.id.date_layout);
        dateEditText = view.findViewById(R.id.date_edit_text);


        topAppBar.setTitle("Add Task");
        dateEditText.setText(DATE_FORMAT.format(new Date()));
        showTasksForDate(view, DATE_FORMAT.format(new Date()));

        dateLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(view);
            }
        });

        dateEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(view);
            }
        });

        return view;
    }

    private void showDatePicker(View view) {
        //constraint the calendar to the start year and current year
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        long minDate = calendar.getTimeInMillis();
        calendar.set(currentYear, Calendar.DECEMBER, 31);
        long maxDate = calendar.getTimeInMillis();

        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setStart(minDate)
                .setEnd(maxDate)
                .build();

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraints)
                .build();

        datePicker.show(getParentFragmentManager(), TAG);

        datePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener<Long>() {
            @Override
            public void onPositiveButtonClick(Long selection) {
                dateEditText.setText(DATE_FORMAT.format(new Date(selection)));
                showTasksForDate(view, DATE_FORMAT.format(new Date(selection)));
            }
        });
    }

    private void showTasksForDate(View view, String date) {
        String selectedYear = date.substring(6);
        List<Streak> streaks = loadedUser.getYearStreaks().get(selectedYear);
        Streak selectedStreak = null;

        for (Streak streak : streaks) {
            if (streak.getDate().equals(date)) {
                selectedStreak = streak;
                ;
                break;
            }
        }

        RecyclerView addTaskRecyclerView = view.findViewById(R.id.add_tasks_recycler_view);
        addTaskRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));


        AddTaskAdapter addTaskAdapter = new AddTaskAdapter(selectedStreak, selectedYear);
        addTaskRecyclerView.setAdapter(addTaskAdapter);


    }
}