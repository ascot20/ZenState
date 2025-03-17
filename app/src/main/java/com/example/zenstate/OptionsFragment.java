package com.example.zenstate;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class OptionsFragment extends Fragment {

    private TextInputEditText startEditText;
    private TextInputLayout startInputLayout;
    private TextInputEditText endEditText;
    private TextInputLayout endInputLayout;
    private MaterialToolbar topAppBar;
    private ChipGroup daysChipGroup;
    private Button saveButton;
    private Button clearButton;

    private User loadedUser;
    private AuthHelper authHelper;
    private NavigationHelper navigationHelper;
    private ZenStatePreferences zenStatePrefs;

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
        navigationHelper = NavigationHelper.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_options, container, false);

        //initialize views
        topAppBar = requireActivity().findViewById(R.id.top_app_bar);
        startEditText = view.findViewById(R.id.start_time_edit_text);
        startInputLayout = view.findViewById(R.id.start_time_layout);
        endEditText = view.findViewById(R.id.end_time_edit_text);
        endInputLayout = view.findViewById(R.id.end_time_layout);
        daysChipGroup = view.findViewById(R.id.days_chip_group);
        saveButton = view.findViewById(R.id.save_button);
        clearButton = view.findViewById(R.id.clear_button);

        topAppBar.setTitle("Options");
        topAppBar.setTitleTextAppearance(getContext(), R.style.ToolbarTitleStyle);
        topAppBar.setNavigationIcon(R.drawable.baseline_arrow_back_24);
        topAppBar.setTitleCentered(true);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        zenStatePrefs = new ZenStatePreferences(requireContext());
        loadedUser = authHelper.getCurrentUser();

        this.loadSavedPefData();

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
            public void onCheckedChanged(@NonNull ChipGroup group,
                                         @NonNull List<Integer> checkedIds) {
                for (int id : checkedIds) {
                    Chip chip = group.findViewById(id);

                    if (chip != null) {

                    }
                }
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInputs()) {
                    if (checkAlarmPermission() && checkDNDPermission() && checkNotificationPermission()) {
                        saveDataToPref();
                        Intent serviceIntent = new Intent(requireContext(), ZenService.class);
                        requireContext().startService(serviceIntent);
                    }
                }
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearDataFromPref();
                Intent serviceIntent = new Intent(requireContext(), ZenService.class);
                requireContext().stopService(serviceIntent);
            }
        });
    }

    private void showTimePicker(TextInputEditText timeEditText, String title) {
        Calendar currentTime = Calendar.getInstance();

        MaterialTimePicker timePicker =
                new MaterialTimePicker.Builder()
                        .setTimeFormat(TimeFormat.CLOCK_12H).setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
                        .setHour(currentTime.get(Calendar.HOUR_OF_DAY))
                        .setMinute(currentTime.get(Calendar.MINUTE))
                        .setTitleText(title)
                        .build();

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

    private void loadSavedPefData() {
        //load zen days
        Set<String> savedZenDays = zenStatePrefs.getZenDays();

        for (int i = 0; i < daysChipGroup.getChildCount(); i++) {
            Chip chip = (Chip) daysChipGroup.getChildAt(i);

            if (savedZenDays.contains(chip.getText().toString())) {
                chip.setChecked(true);
            }
        }

        //load zen times
        String startTime = zenStatePrefs.getZenStartTime();
        String endTime = zenStatePrefs.getZenEndTime();
        startEditText.setText(startTime);
        endEditText.setText(endTime);

        Log.d(TAG, "Data loaded from preferences");
    }

    private void saveDataToPref() {
        //save zen days
        Set<String> selectedDays = new HashSet<>();
        List<Integer> checkedChipIds = daysChipGroup.getCheckedChipIds();

        for (int chipId : checkedChipIds) {
            Chip chip = daysChipGroup.findViewById(chipId);
            if (chip != null) {
                selectedDays.add(chip.getText().toString());
            }
        }
        zenStatePrefs.saveZenDays(selectedDays);

        //save zen times
        String startTime = (startEditText.getText() != null) ?
                startEditText.getText().toString() : "";
        String endTime = (endEditText.getText() != null) ? endEditText.getText().toString() : "";

        zenStatePrefs.saveZenTimes(startTime, endTime);

        Toast.makeText(requireContext(), "Zen session saved", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Data saved to preferences");
    }

    private void clearDataFromPref() {
        zenStatePrefs.clearZenDataFromPref();

        startEditText.setText("");
        endEditText.setText("");
        for (int i = 0; i < daysChipGroup.getChildCount(); i++) {
            Chip chip = (Chip) daysChipGroup.getChildAt(i);
            chip.setChecked(false);
        }

        Toast.makeText(requireContext(), "Zen session cleared", Toast.LENGTH_SHORT).show();
    }

    public boolean validateInputs() {
        boolean inputsValid = true;

        if (daysChipGroup.getCheckedChipIds().isEmpty()) {
            inputsValid = false;
            Toast.makeText(requireContext(), "Please select days before saving",
                    Toast.LENGTH_SHORT).show();
        }

        String startTime = (startEditText.getText() != null) ?
                startEditText.getText().toString().trim() : "";
        String endTime = (endEditText.getText() != null) ?
                endEditText.getText().toString().trim() : "";

        if (startTime.isEmpty()) {
            inputsValid = false;
            startInputLayout.setError("*required");
        } else {
            startInputLayout.setError(null);
        }

        if (endTime.isEmpty()) {
            inputsValid = false;
            endInputLayout.setError("*required");
        } else {
            endInputLayout.setError(null);
        }

        return inputsValid;
    }

    private boolean checkAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager =
                    (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);

            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
                startActivity(intent);
                return false;
            }
        }
        return true;
    }

    private boolean checkDNDPermission() {
        NotificationManager notificationManager =
                (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !notificationManager.isNotificationPolicyAccessGranted()) {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            startActivity(intent);
            return false;
        }
        return true;
    }

    private boolean checkNotificationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions((Activity) getContext(),
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            return false;
        }
        return true;
    }

    @Override
    public void onResume() {
        super.onResume();
        checkAlarmPermission();
        checkDNDPermission();
        checkNotificationPermission();
    }
}