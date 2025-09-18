package com.example.medicinereminder;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity implements MedicineAdapter.OnMedicineListener {

    private static final int REQUEST_CODE_ADD_MEDICINE = 1;
    private static final int NOTIFICATION_PERMISSION_CODE = 100;
    private static final String CHANNEL_ID = "medicine_reminder_channel";

    private RecyclerView recyclerView;
    private MedicineAdapter medicineAdapter;
    private List<Medicine> medicineList;
    private TextView emptyStateText;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        emptyStateText = findViewById(R.id.emptyStateText);
        FloatingActionButton fabAddMedicine = findViewById(R.id.fabAddMedicine);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        medicineList = new ArrayList<>();
        medicineAdapter = new MedicineAdapter(medicineList, this);
        recyclerView.setAdapter(medicineAdapter);

        // Create notification channel
        createNotificationChannel();

        // Request notification permission
        requestNotificationPermission();

        // Load medicines from database
        loadMedicines();

        // Set click listener for FAB
        fabAddMedicine.setOnClickListener(v -> openAddMedicineActivity(null));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Medicine Reminders";
            String description = "Channel for medicine reminder notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    private void loadMedicines() {
        medicineList.clear();
        medicineList.addAll(databaseHelper.getAllMedicines());
        medicineAdapter.notifyDataSetChanged();

        if (medicineList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void scheduleReminder(Medicine medicine) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("medicine_name", medicine.getName());
        intent.putExtra("medicine_dosage", medicine.getDosage());
        intent.putExtra("medicine_id", medicine.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                medicine.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, medicine.getHour());
        calendar.set(Calendar.MINUTE, medicine.getMinute());
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        }
    }

    private void cancelReminder(int medicineId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                medicineId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
        pendingIntent.cancel();
    }

    private void openAddMedicineActivity(Medicine medicine) {
        Intent intent = new Intent(this, AddMedicineActivity.class);
        if (medicine != null) {
            intent.putExtra("medicine", medicine);
        }
        startActivityForResult(intent, REQUEST_CODE_ADD_MEDICINE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_ADD_MEDICINE && resultCode == RESULT_OK) {
            // Reload medicines from database
            loadMedicines();

            // Schedule alarms for all medicines
            for (Medicine medicine : medicineList) {
                scheduleReminder(medicine);
            }

            Toast.makeText(this, "Medicine saved successfully!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onDeleteClick(int position) {
        Medicine medicine = medicineList.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Delete Medicine")
                .setMessage("Are you sure you want to delete " + medicine.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteMedicine(position, medicine))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMedicine(int position, Medicine medicine) {
        cancelReminder(medicine.getId());
        databaseHelper.deleteMedicine(medicine.getId());
        medicineList.remove(position);
        medicineAdapter.notifyItemRemoved(position);

        if (medicineList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }

        Toast.makeText(this, medicine.getName() + " deleted", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEditClick(int position) {
        Medicine medicine = medicineList.get(position);
        openAddMedicineActivity(medicine);
    }

    @Override
    protected void onDestroy() {
        databaseHelper.close();
        super.onDestroy();
    }
}
