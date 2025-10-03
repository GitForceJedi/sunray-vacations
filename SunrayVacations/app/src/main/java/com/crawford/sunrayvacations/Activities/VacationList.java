package com.crawford.sunrayvacations.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Collections;
import java.util.Comparator;
import androidx.appcompat.widget.Toolbar;

import com.crawford.sunrayvacations.Adapters.VacationAdapter;
import com.crawford.sunrayvacations.BuildConfig;
import com.crawford.sunrayvacations.Database.Repository;
import com.crawford.sunrayvacations.Entities.Vacation;
import com.crawford.sunrayvacations.R;
import com.crawford.sunrayvacations.Utility.ReportUtils;
import com.crawford.sunrayvacations.Utility.TestFeedbackManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class VacationList extends AppCompatActivity {
    private Repository repository;
    private VacationAdapter adapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        Toolbar toolbar = findViewById(R.id.vacationListToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository = new Repository(getApplication());

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        recyclerView = findViewById(R.id.vacationRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VacationAdapter(this, vacation -> {
            Intent intent = new Intent(VacationList.this, VacationDetails.class);
            intent.putExtra("vacationID", vacation.getVacationID());
            intent.putExtra("title", vacation.getTitle());
            intent.putExtra("hotel", vacation.getHotel());
            intent.putExtra("start", vacation.getStartDate());
            intent.putExtra("end", vacation.getEndDate());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        FloatingActionButton addFab = findViewById(R.id.addVacationFab);
        addFab.setOnClickListener(view -> {
            Intent intent = new Intent(VacationList.this, VacationDetails.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshVacationList();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.vacation_list_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.generate_report) {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("loggedInUserID", -1);
            ReportUtils.generateVacationCsv(this, userId);
            Toast.makeText(this, "Generate Csv selected", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Generate Csv selected");
            }
            return true;
        } else if (id == R.id.generate_readable) {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("loggedInUserID", -1);
            ReportUtils.generateVacationReport(this, userId);
            Toast.makeText(this, "Generate Report selected", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Generate Report selected");
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void refreshVacationList() {
        new Thread(() -> {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("loggedInUserID", -1);
            List<Vacation> userVacations = repository.getVacationsByUserID(userId);
            Collections.sort(userVacations, Comparator.comparing(Vacation::getStartDate));
            runOnUiThread(() -> adapter.setVacations(userVacations));
        }).start();
    }
}
