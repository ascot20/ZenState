package com.example.zenstate;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OptionsFragment extends Fragment {

    private TextInputEditText startEditText;
    private TextInputEditText endEditText;
    private MaterialToolbar topAppBar;
    private ChipGroup daysChipGroup;

    private int zenStart;
    private int zenEnd;

    private User loadedUser;
    private AuthHelper authHelper;

    private final String TAG = "OptionsFragment";
    private final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy",
            Locale.getDefault());

    public OptionsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authHelper = AuthHelper.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_options, container, false);

        //initialize views
        topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        startEditText = view.findViewById(R.id.start_time_edit_text);
        endEditText = view.findViewById(R.id.end_time_edit_text);
        daysChipGroup = view.findViewById(R.id.days_chip_group);

        topAppBar.setTitle("Options");
        topAppBar.setTitleTextAppearance(getContext(), R.style.ToolbarTitleStyle);
        topAppBar.setNavigationIcon(R.drawable.baseline_arrow_back_24);
        topAppBar.setTitleCentered(true);

        loadedUser = authHelper.getCurrentUser();

        startEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker(startEditText, "Select zen start time");
            }
        });

        endEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker(endEditText, "Select zen end time");
            }
        });

        daysChipGroup.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup group, @NonNull List<Integer> checkedIds) {
                for(int id: checkedIds){
                    Chip chip = group.findViewById(id);

                    if(chip != null){

                    }
                }
            }
        });

        return view;
    }

    private void showTimePicker(TextInputEditText timeEditText, String title) {
        MaterialTimePicker timePicker =
                new MaterialTimePicker.Builder().setTimeFormat(TimeFormat.CLOCK_12H).setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD).setHour(12).setMinute(10).setTitleText(title).build();

        timePicker.show(getParentFragmentManager(), TAG);

        timePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();
                setTimeInput(timeEditText, hour, minute);

            }
        });
    }


    private void setTimeInput(TextInputEditText timeEditText, int hour, int minute) {
        String period = (hour < 12) ? "AM" : "PM";
        int displayHour = (hour == 0 || hour == 12) ? 12 : hour % 12;
        String formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour,
                minute, period);
        timeEditText.setText(formattedTime);

    }
}