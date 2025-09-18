package com.example.medicinereminder;

import androidx.appcompat.app.AppCompatActivity;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

public class AddMedicineActivity extends AppCompatActivity {

    private TextInputEditText editTextMedicineName, editTextDosage;
    private Button buttonTimePicker, buttonSave;
    private TextView textViewSelectedTime;
    private RadioGroup radioGroupFrequency;
    private RadioButton radioDaily, radioWeekly;
    private View layoutDaysOfWeek;
    private CheckBox checkMonday, checkTuesday, checkWednesday, checkThursday, checkFriday, checkSaturday, checkSunday;

    private int selectedHour = -1;
    private int selectedMinute = -1;
    private DatabaseHelper databaseHelper;
    private Medicine existingMedicine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        initViews();

        // Check if editing existing medicine
        checkForEditMode();

        // Set up listeners
        setupListeners();
    }

    private void initViews() {
        editTextMedicineName = findViewById(R.id.editTextMedicineName);
        editTextDosage = findViewById(R.id.editTextDosage);
        buttonTimePicker = findViewById(R.id.buttonTimePicker);
        buttonSave = findViewById(R.id.buttonSave);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        radioGroupFrequency = findViewById(R.id.radioGroupFrequency);
        radioDaily = findViewById(R.id.radioDaily);
        radioWeekly = findViewById(R.id.radioWeekly);
        layoutDaysOfWeek = findViewById(R.id.layoutDaysOfWeek);

        // Initialize day checkboxes
        checkMonday = findViewById(R.id.checkMonday);
        checkTuesday = findViewById(R.id.checkTuesday);
        checkWednesday = findViewById(R.id.checkWednesday);
        checkThursday = findViewById(R.id.checkThursday);
        checkFriday = findViewById(R.id.checkFriday);
        checkSaturday = findViewById(R.id.checkSaturday);
        checkSunday = findViewById(R.id.checkSunday);
    }

    private void checkForEditMode() {
        if (getIntent().hasExtra("medicine")) {
            existingMedicine = (Medicine) getIntent().getSerializableExtra("medicine");
            if (existingMedicine != null) {
                populateFields();
            }
        }
    }

    private void populateFields() {
        editTextMedicineName.setText(existingMedicine.getName());
        editTextDosage.setText(existingMedicine.getDosage());

        // Set time
        selectedHour = existingMedicine.getHour();
        selectedMinute = existingMedicine.getMinute();
        updateTimeDisplay();

        // Set frequency
        if (existingMedicine.getFrequency().equals("daily")) {
            radioDaily.setChecked(true);
            layoutDaysOfWeek.setVisibility(View.GONE);
        } else {
            radioWeekly.setChecked(true);
            layoutDaysOfWeek.setVisibility(View.VISIBLE);

            // Set selected days
            Set<String> days = existingMedicine.getDaysOfWeek();
            if (days != null) {
                checkMonday.setChecked(days.contains("monday"));
                checkTuesday.setChecked(days.contains("tuesday"));
                checkWednesday.setChecked(days.contains("wednesday"));
                checkThursday.setChecked(days.contains("thursday"));
                checkFriday.setChecked(days.contains("friday"));
                checkSaturday.setChecked(days.contains("saturday"));
                checkSunday.setChecked(days.contains("sunday"));
            }
        }
    }

    private void setupListeners() {
        // Time picker button
        buttonTimePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        // Frequency radio group
        radioGroupFrequency.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radioDaily) {
                    layoutDaysOfWeek.setVisibility(View.GONE);
                } else {
                    layoutDaysOfWeek.setVisibility(View.VISIBLE);
                }
            }
        });

        // Save button
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMedicine();
            }
        });
    }

    private void showTimePicker() {
        final Calendar calendar = Calendar.getInstance();
        int hour = selectedHour != -1 ? selectedHour : calendar.get(Calendar.HOUR_OF_DAY);
        int minute = selectedMinute != -1 ? selectedMinute : calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        selectedHour = hourOfDay;
                        selectedMinute = minute;
                        updateTimeDisplay();
                    }
                },
                hour,
                minute,
                false
        );

        timePickerDialog.show();
    }

    private void updateTimeDisplay() {
        if (selectedHour != -1 && selectedMinute != -1) {
            String timeString = String.format("%02d:%02d", selectedHour, selectedMinute);
            textViewSelectedTime.setText("Selected Time: " + timeString);
        }
    }

    private void saveMedicine() {
        String name = editTextMedicineName.getText().toString().trim();
        String dosage = editTextDosage.getText().toString().trim();

        // Validate inputs
        if (name.isEmpty()) {
            editTextMedicineName.setError("Please enter medicine name");
            return;
        }

        if (dosage.isEmpty()) {
            editTextDosage.setError("Please enter dosage");
            return;
        }

        if (selectedHour == -1 || selectedMinute == -1) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get frequency
        String frequency = radioDaily.isChecked() ? "daily" : "weekly";

        // Get selected days for weekly frequency
        Set<String> daysOfWeek = new HashSet<>();
        if (frequency.equals("weekly")) {
            if (checkMonday.isChecked()) daysOfWeek.add("monday");
            if (checkTuesday.isChecked()) daysOfWeek.add("tuesday");
            if (checkWednesday.isChecked()) daysOfWeek.add("wednesday");
            if (checkThursday.isChecked()) daysOfWeek.add("thursday");
            if (checkFriday.isChecked()) daysOfWeek.add("friday");
            if (checkSaturday.isChecked()) daysOfWeek.add("saturday");
            if (checkSunday.isChecked()) daysOfWeek.add("sunday");

            if (daysOfWeek.isEmpty()) {
                Toast.makeText(this, "Please select at least one day", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Create medicine object
        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setDosage(dosage);
        medicine.setHour(selectedHour);
        medicine.setMinute(selectedMinute);
        medicine.setFrequency(frequency);
        medicine.setDaysOfWeek(daysOfWeek);

        // Save to database
        long result;
        if (existingMedicine != null) {
            medicine.setId(existingMedicine.getId());
            result = databaseHelper.updateMedicine(medicine);
        } else {
            result = databaseHelper.addMedicine(medicine);
        }

        if (result != -1) {
            Intent resultIntent = new Intent();
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Failed to save medicine", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}