package com.crawford.sunrayvacations.Activities;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.crawford.sunrayvacations.BuildConfig;
import com.crawford.sunrayvacations.Database.Repository;
import com.crawford.sunrayvacations.Entities.Excursion;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.R;
import com.crawford.sunrayvacations.Utility.TestFeedbackManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {

    private EditText excursionTitleInput, startInput, endInput;
    private Repository repository;
    private int vacationID;
    private CheckBox alertStartCheckbox, alertEndCheckbox;

    private int excursionID = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);

        Toolbar toolbar = findViewById(R.id.excursionDetailsToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Excursion Details");
        }

        excursionTitleInput = findViewById(R.id.excursionTitleInput);
        startInput = findViewById(R.id.excursionStartInput);
        endInput = findViewById(R.id.excursionEndInput);
        alertStartCheckbox = findViewById(R.id.alertStartCheckboxExcursion);
        alertEndCheckbox = findViewById(R.id.alertEndCheckboxExcursion);

        Button saveExcursionButton = findViewById(R.id.saveExcursionButton);

        repository = new Repository(getApplication());

        vacationID = getIntent().getIntExtra("vacationID", -1);
        excursionID = getIntent().getIntExtra("excursionID", -1);
        excursionTitleInput.setText(getIntent().getStringExtra("title"));
        startInput.setText(getIntent().getStringExtra("start"));
        endInput.setText(getIntent().getStringExtra("end"));


        startInput.setOnClickListener(v -> showDatePickerDialog(startInput));
        endInput.setOnClickListener(v -> showDatePickerDialog(endInput));


        saveExcursionButton.setOnClickListener(v -> saveExcursion());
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.excursion_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }else if (id == R.id.saveExcursion) {
            saveExcursion();
            return true;
        } else if (id == R.id.deleteExcursion) {
            deleteExcursion();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void saveExcursion() {
        String title = excursionTitleInput.getText().toString();
        String start = startInput.getText().toString().trim();
        String end = endInput.getText().toString().trim();

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        sdf.setLenient(false);

        if (title.isEmpty() || start.isEmpty() || end.isEmpty()) {
            Toast.makeText(this, "All Fields Required", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("All Fields Required");
            }
            return;
        }
        new Thread(() -> {
        try {
            Vacation vacation = repository.getVacationById(vacationID);
            Date startDate = sdf.parse(start);
            Date endDate = sdf.parse(end);

            if (startDate == null || endDate == null || excursionTitleInput == null) {
                runOnUiThread(() -> Toast.makeText(this, "All Fields Required", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("All Fields Required");
                }
                return;
            } else if (endDate.before(startDate)) {
                runOnUiThread(() -> Toast.makeText(this, "Excursion End Date must be after Excursion Start Date", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Excursion End Date must be after Excursion Start Date");
                }
                return;
            }

            if (vacation != null) {
                Date vacationStartDate = sdf.parse(vacation.getStartDate());
                Date vacationEndDate = sdf.parse(vacation.getEndDate());

                if (startDate.before(vacationStartDate)) {
                    runOnUiThread(() -> Toast.makeText(this, "Excursion Start Date must be after Vacation Start Date", Toast.LENGTH_LONG).show());
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion Start Date must be after Vacation Start Date");
                    }
                    return;
                } else if (startDate.after(vacationEndDate)) {
                    runOnUiThread(() -> Toast.makeText(this, "Excursion Start Date must be before Vacation End Date", Toast.LENGTH_LONG).show());
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion Start Date must be before Vacation End Date");
                    }
                    return;
                } else if (endDate.before(vacationStartDate)) {
                    runOnUiThread(() -> Toast.makeText(this, "Excursion End Date must be after Vacation Start Date", Toast.LENGTH_LONG).show());
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion End Date must be after Vacation Start Date");
                    }
                    return;
                } else if (endDate.after(vacationEndDate)) {
                    runOnUiThread(() -> Toast.makeText(this, "Excursion End Date must be before Vacation End Date", Toast.LENGTH_LONG).show());
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion End Date must be before Vacation End Date");
                    }
                    return;
                }
            }

            if (excursionID == -1) {
                Excursion excursion = new Excursion(vacationID, title, start, end);
                repository.insert(excursion);
                runOnUiThread(() -> Toast.makeText(this, "Saved Excursion", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Saved Excursion");
                }
                if (alertStartCheckbox.isChecked()) setAlert(title, "starting", start);
                if (alertEndCheckbox.isChecked()) setAlert(title, "ending", end);
            } else {
                Excursion excursion = new Excursion(excursionID, vacationID, title, start, end);
                repository.update(excursion);
                runOnUiThread(() -> Toast.makeText(this, "Saved Excursion", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Saved Excursion");
                }
                if (alertStartCheckbox.isChecked()) setAlert(title, "starting", start);
                if (alertEndCheckbox.isChecked()) setAlert(title, "ending", end);
            }
            finish();

        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid date format. Use MM/DD/YYYY", Toast.LENGTH_LONG).show();
        }
    }).start();
    }
    private void setAlert(String title, String status, String dateString) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        try {
            Date date = sdf.parse(dateString);
            if (date != null) {
                long triggerTime = date.getTime();
                Intent intent = new Intent(this, AlertReceiver.class);
                intent.putExtra("message", title + " excursion " + status + " today (" + dateString + ")");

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

    private void deleteExcursion() {
        if (excursionID != -1) {
            new Thread(() -> {
                Excursion e = repository.getExcursionById(excursionID);
                if (e != null) {
                    repository.delete(e);
                    runOnUiThread(() -> { Toast.makeText(this, e.getTitle() + " excursion removed from vacation", Toast.LENGTH_LONG).show();finish();});
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion removed from vacation");
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Excursion not found", Toast.LENGTH_LONG).show());
                    if (BuildConfig.DEBUG_MODE) {
                        TestFeedbackManager.setToast("Excursion not found");
                    }
                }
            }).start();
        } else {
            Toast.makeText(this, "Cannot remove an unsaved excursion", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Cannot remove an unsaved excursion");
            }
        }
    }
}
