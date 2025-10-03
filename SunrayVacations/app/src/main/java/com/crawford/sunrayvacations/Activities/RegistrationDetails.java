package com.crawford.sunrayvacations.Activities;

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

public class    RegistrationDetails extends AppCompatActivity {

    private EditText emailInput, usernameInput, passwordInput, retypeInput;
    private Button registerButton;
    private Repository repository;

    private void attemptRegistration() {
        String email = emailInput.getText().toString().trim();
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String retype = retypeInput.getText().toString();

        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Please fill in all fields");
            }
            return;
        } else if (!password.equals(retype)) {
            Toast.makeText(this, "Entered passwords do not match", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Entered passwords do not match");
            }
            return;
        } else if (!AuthUtils.isValidEmail(email)) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Invalid email format");
            }
            return;
        } else if (!AuthUtils.isValidUsername(username)) {
            Toast.makeText(this, "Username must be at least 4 characters long", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Username must be at least 4 characters long");
            }
            return;
        } else if (!AuthUtils.isValidPassword(password)) {
            Toast.makeText(this, "Password must be 8 characters long, contain upper/lowcase, numbers, and a special character", Toast.LENGTH_LONG).show();
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("Password must be 8 characters long, contain upper/lowcase, numbers, and a special character");
            }
            return;
        }
        new Thread(() -> {
            if (repository.getUserByUsername(username) != null) {
                runOnUiThread(() -> Toast.makeText(this, "Username already exists", Toast.LENGTH_LONG).show());
                if (BuildConfig.DEBUG_MODE) {
                    TestFeedbackManager.setToast("Username already exists");
                }
                return;
            }

            String salt = HashUtils.generateSalt();
            String hash = HashUtils.hashPassword(password, salt);

            User newUser = new User();
            newUser.setEmail(email);
            newUser.setUsername(username);
            newUser.setSalt(salt);
            newUser.setHashedPassword(hash);
            repository.insertUser(newUser);
            runOnUiThread(() -> Toast.makeText(this, "User registered successfully", Toast.LENGTH_LONG).show());
            if (BuildConfig.DEBUG_MODE) {
                TestFeedbackManager.setToast("User registered successfully");
            }
            finish();
        }).start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration_details);

        Toolbar toolbar = findViewById(R.id.registrationDetailsToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Register");
        }

        repository = new Repository(getApplication());

        emailInput = findViewById(R.id.registrationEmailInput);
        usernameInput = findViewById(R.id.registrationUserInput);
        passwordInput = findViewById(R.id.registrationPasswordInput);
        retypeInput = findViewById(R.id.registrationRetypeInput);
        registerButton = findViewById(R.id.registrationButton);

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegistration();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.registration_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.registrationDropdown) {
            attemptRegistration();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
