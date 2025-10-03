package com.crawford.sunrayvacations.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.crawford.sunrayvacations.BuildConfig;
import com.crawford.sunrayvacations.Database.Repository;
import com.crawford.sunrayvacations.Entities.User;
import com.crawford.sunrayvacations.R;
import com.crawford.sunrayvacations.Utility.AuthUtils;
import com.crawford.sunrayvacations.Utility.HashUtils;
import com.crawford.sunrayvacations.Utility.TestFeedbackManager;

public class LoginDetails extends AppCompatActivity {

    private EditText usernameInput, passwordInput;
    private Button loginButton, registerButton;
    private Repository repository;

    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(LoginDetails.this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Please fill in all fields");
            }
            return;
        }else if (!AuthUtils.isValidUsername(username)) {
            Toast.makeText(LoginDetails.this, "Username must be at least 4 characters long", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Username must be at least 4 characters long");
            }
            return;
        } else if (!AuthUtils.isValidPassword(password)) {
            Toast.makeText(LoginDetails.this, "Password must be 8 characters long, contain upper/lowcase, numbers, and a special character", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Password must be 8 characters long, contain upper/lowcase, numbers, and a special character");
            }
            return;
        }
        new Thread(() -> {
            User user = repository.getUserByUsername(username);
            if (user == null) {
                runOnUiThread(() -> Toast.makeText(LoginDetails.this, "User not found", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("User not found");
                }
                return;
            }

            String hashAttempt = HashUtils.hashPassword(password, user.getSalt());
            if (hashAttempt.equals(user.getHashedPassword())) {
                SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                prefs.edit().putInt("loggedInUserID", user.getUserID()).apply();
                runOnUiThread(() -> Toast.makeText(LoginDetails.this, "Login successful", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Login successful");
                }
                Intent intent = new Intent(LoginDetails.this, VacationList.class);
                startActivity(intent);
                finish();
            } else {
                runOnUiThread(() -> Toast.makeText(LoginDetails.this, "Incorrect password", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Incorrect password");
                }
            }
        }).start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_details);

        Toolbar toolbar = findViewById(R.id.loginDetailsToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Login");
        }
        repository = new Repository(getApplication());

        usernameInput = findViewById(R.id.userNameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);


        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginDetails.this, RegistrationDetails.class);
                startActivity(intent);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.login_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.loginRegistration) {
            Intent intent = new Intent(this, RegistrationDetails.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}