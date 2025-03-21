package com.example.zenstate;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AddTaskFragment extends Fragment {

    private TextInputEditText dateEditText;
    private TextInputEditText taskEditText;
    private ExtendedFloatingActionButton addTaskFAB;
    private TextView noTaskTV;
    private MaterialToolbar topAppBar;
    private TextInputLayout dateLayout;

    private AuthHelper authHelper;
    private User loadedUser;
    private AddTaskAdapter addTaskAdapter;
    private final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy",
            Locale.getDefault());

    private String selectedDate;
    private Streak streakForDate;
    private final String TAG = "DATE_PICKER";
    private final int YEAR_BEGIN_INDEX = 6;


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

        topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        dateLayout = view.findViewById(R.id.date_layout);
        dateEditText = view.findViewById(R.id.date_edit_text);
        taskEditText = view.findViewById(R.id.task_input_edit_text);
        addTaskFAB = view.findViewById(R.id.add_button_extended_fab);
        noTaskTV = view.findViewById(R.id.add_some_tasks_text_view);
        selectedDate = DATE_FORMAT.format(new Date());

        topAppBar.setTitle("Add Task");
        topAppBar.setTitleTextAppearance(getContext(), R.style.ToolbarTitleStyle);
        topAppBar.setNavigationIcon(R.drawable.baseline_arrow_back_24);
        topAppBar.setTitleCentered(true);
        dateEditText.setText(selectedDate);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        showTasksForDate(view, selectedDate);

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

        addTaskFAB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String taskToAdd = Objects.requireNonNull(taskEditText.getText()).toString();
                addTask(taskToAdd);
                taskEditText.setText("");
            }
        });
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

        datePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener<>() {
            @Override
            public void onPositiveButtonClick(Long selection) {
                selectedDate = DATE_FORMAT.format(selection);
                dateEditText.setText(selectedDate);
                showTasksForDate(view, selectedDate);
            }
        });
    }

    private void showTasksForDate(View view, String date) {
        String selectedYear = date.substring(YEAR_BEGIN_INDEX);
        List<Streak> streaks = loadedUser.getYearStreaks().get(selectedYear);

        if (streaks == null){
            return;
        }

        for (Streak streak : streaks) {
            if (streak.getDate().equals(date)) {
                streakForDate = streak;
                break;
            }
        }

        RecyclerView addTaskRecyclerView = view.findViewById(R.id.add_tasks_recycler_view);
        addTaskRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.VERTICAL);
        addTaskRecyclerView.addItemDecoration(dividerItemDecoration);

        if (streakForDate != null && streakForDate.getTasks() != null && !streakForDate.getTasks().isEmpty()) {
            addTaskAdapter = new AddTaskAdapter(streakForDate);
            addTaskRecyclerView.setAdapter(addTaskAdapter);
            noTaskTV.setVisibility(View.GONE);
        }else{
            addTaskRecyclerView.setAdapter(null);
            noTaskTV.setVisibility(View.VISIBLE);
        }
    }

    public void addTask(String task) {
        if (!task.isEmpty()) {
            streakForDate.getTasks().put(task, false);

            if(addTaskAdapter != null){
                addTaskAdapter.updateTaskList(streakForDate.getTasks());
                addTaskAdapter.notifyDataSetChanged();
            } else{
                showTasksForDate(getView(), selectedDate);
            }

            Toast.makeText(getContext(), "Task added successfully", Toast.LENGTH_SHORT).show();
        }
    }
}