package com.crawford.sunrayvacations.Activities;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.app.DatePickerDialog;
import java.util.Calendar;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.crawford.sunrayvacations.Adapters.ExcursionAdapter;
import com.crawford.sunrayvacations.BuildConfig;
import com.crawford.sunrayvacations.Database.Repository;
import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.R;
import com.crawford.sunrayvacations.Utility.TestFeedbackManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class VacationDetails extends AppCompatActivity {

    private EditText titleInput, hotelInput, startInput, endInput;
    private Repository repository;
    private CheckBox alertStartCheckbox, alertEndCheckbox;
    private int vacationID = -1;
    private RecyclerView excursionRecyclerView;
    private ExcursionAdapter excursionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        Toolbar toolbar = findViewById(R.id.vacationDetailsToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Vacation Details");
        }

        titleInput = findViewById(R.id.vacationTitleInput);
        startInput = findViewById(R.id.vacationStartInput);
        hotelInput = findViewById(R.id.vacationHotelInput);
        endInput = findViewById(R.id.vacationEndInput);
        startInput.setOnClickListener(view -> showDatePickerDialog(startInput));
        endInput.setOnClickListener(view -> showDatePickerDialog(endInput));
        alertStartCheckbox = findViewById(R.id.alertStartCheckbox);
        alertEndCheckbox = findViewById(R.id.alertEndCheckbox);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            vacationID = extras.getInt("vacationID", -1);
            titleInput.setText(extras.getString("title", ""));
            hotelInput.setText(extras.getString("hotel", ""));
            startInput.setText(extras.getString("start", ""));
            endInput.setText(extras.getString("end", ""));
        }



        Button saveButton = findViewById(R.id.saveVacationButton);
        repository = new Repository(getApplication());


        excursionRecyclerView = findViewById(R.id.excursionRecyclerView);
        excursionAdapter = new ExcursionAdapter();
        excursionRecyclerView.setAdapter(excursionAdapter);
        excursionRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        saveButton.setOnClickListener(view -> saveVacation());

        FloatingActionButton addExcursionFab = findViewById(R.id.addExcursionFab);
        addExcursionFab.setOnClickListener(v -> {
            if (vacationID == -1) {
                Toast.makeText(this, "Please save the vacation before adding excursions", Toast.LENGTH_LONG).show();
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Please save the vacation before adding excursions");
                }
            } else {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacationID", vacationID);
                startActivity(intent);
            }
        });


    }

    private void saveVacation() {
        String title = titleInput.getText().toString();
        String hotel = hotelInput.getText().toString();
        String start = startInput.getText().toString();
        String end = endInput.getText().toString();

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        sdf.setLenient(false);

        if (title.isEmpty() || hotel.isEmpty() || start.isEmpty() || end.isEmpty()) {
            Toast toast = Toast.makeText(this, "All fields are required", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
            toast.show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("All fields are required");
            }
            return;
        }

        try {
            Date startDate = sdf.parse(start);
            Date endDate = sdf.parse(end);

            if (startDate == null || endDate == null || !endDate.after(startDate)) {
                Toast toast = Toast.makeText(this, "End date must be after start date", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
                toast.show();
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Please save the vacation before adding excursions");
                }
                return;
            }

            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userID = prefs.getInt("loggedInUserID", -1);

            if (vacationID == -1) {

                Vacation newVacation = new Vacation(title, hotel, start, end, userID);
                repository.insert(newVacation);
                runOnUiThread(() -> Toast.makeText(this, "Saved Vacation", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Saved Vacation");
                }
                if (alertStartCheckbox.isChecked()) setAlert(title, "starting", start);
                if (alertEndCheckbox.isChecked()) setAlert(title, "ending", end);

            } else {
                Vacation updatedVacation = new Vacation(vacationID, title, hotel, start, end, userID);
                repository.update(updatedVacation);
                runOnUiThread(() -> Toast.makeText(this, "Saved Vacation", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Saved Vacation");
                }
                if (alertStartCheckbox.isChecked()) setAlert(title, "starting", start);
                if (alertEndCheckbox.isChecked()) setAlert(title, "ending", end);

            }
            finish();


        } catch (ParseException e) {
            e.printStackTrace();
            Toast toast = Toast.makeText(this, "Invalid date format. Use MM/DD/YYYY", Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
            toast.show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Invalid date format. Use MM/DD/YYYY");
            }
        }
    }

    private void showDatePickerDialog(EditText targetEditText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(Locale.US, "%02d/%02d/%04d",
                            selectedMonth + 1, selectedDay, selectedYear);
                    targetEditText.setText(formattedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void setAlert(String title, String status, String dateString) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        try {
            Date date = sdf.parse(dateString);
            if (date != null) {
                long triggerTime = date.getTime();
                Intent intent = new Intent(this, AlertReceiver.class);
                intent.putExtra("message", title + " vacation " + status + " today (" + dateString + ")");


                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        title.hashCode() + status.hashCode(),
                        intent,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager != null &&
                        !alarmManager.canScheduleExactAlarms()) {
                    Intent permissionIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(permissionIntent);
                    return;
                }

                if (alarmManager != null) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        new Thread(() -> {
            List<Excursion> filteredExcursions = new ArrayList<>();
            for (Excursion e : repository.getAllExcursions()) {
                if (e.getVacationID() == vacationID) {
                    filteredExcursions.add(e);
                }
            }
            runOnUiThread(() -> excursionAdapter.setExcursions(filteredExcursions));
        }).start();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.vacation_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.saveVacation) {
            saveVacation();
            return true;
        } else if (id == R.id.deleteVacation) {
            if (getIntent().hasExtra("vacationID")) {
                int vacationID = getIntent().getIntExtra("vacationID", -1);
                new Thread(() -> {
                    for (Vacation v : repository.getAllVacations()) {
                        if (v.getVacationID() == vacationID) {
                            List<Excursion> excursions = repository.getExcursionsForVacation(v.getVacationID());
                            if (excursions != null && !excursions.isEmpty()) {
                                runOnUiThread(() -> {
                                    Toast toast = Toast.makeText(this, "Cannot delete vacation with active excursions", Toast.LENGTH_LONG);
                                    toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
                                    toast.show();
                                    if (BuildConfig.DEBUG_MODE) {
                                        TestFeedbackManager.setToast("Cannot delete vacation with active excursions");
                                    }
                                });
                            } else {
                                repository.delete(v);
                                runOnUiThread(() -> {
                                    Toast toast = Toast.makeText(this, v.getTitle() + " was deleted", Toast.LENGTH_LONG);
                                    toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
                                    toast.show();
                                    if (BuildConfig.DEBUG_MODE) {
                                        TestFeedbackManager.setToast("Vacation Was Deleted");
                                    }
                                    finish(); // Go back to list after deletion
                                });
                            }
                        }
                    }
                }).start();
            } else {
                Toast toast = Toast.makeText(this, "Cannot delete unsaved vacation", Toast.LENGTH_LONG);
                toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 200);
                toast.show();
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Cannot delete unsaved vacation");
                }
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
