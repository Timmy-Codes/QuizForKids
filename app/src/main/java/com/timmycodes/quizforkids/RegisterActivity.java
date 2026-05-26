package com.timmycodes.quizforkids;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

public class RegisterActivity extends AppCompatActivity {

    private EditText username, email, password, confirm_password;
    private Button btnRegister, btnLoginHere;
    private DatabaseHelper db;
    private CharSequence pageTitle = "Registration";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
        actionBar.setTitle(pageTitle);

        //get Edit Text references
        username = findViewById(R.id.etUsername);
        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);
        confirm_password = findViewById(R.id.etConfirmPassword);

        //get button references
        btnRegister = findViewById(R.id.btnRegister);
        btnLoginHere = findViewById(R.id.btnLoginHere);

        //create database object
        db = new DatabaseHelper(RegisterActivity.this);

        //set on click listeners for button objects
        btnRegister.setOnClickListener(onClickListener);
        btnLoginHere.setOnClickListener(onClickListener);
    }

    private final View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (v.getId() == btnRegister.getId())
            {
                String user = username.getText().toString();
                String eAddress = email.getText().toString();
                String pass1 = password.getText().toString();
                String pass2 = confirm_password.getText().toString();

                //check all fields are entered -> request all fields be filled in
                if (user.isEmpty() || eAddress.isEmpty() || pass1.isEmpty() || pass2.isEmpty())
                {
                    Toast.makeText(RegisterActivity.this, "Please complete all fields", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    //check passwords are matching -> request passwords match
                    if (pass1.equals(pass2))
                    {
                        //check if user exists -> ask user to login
                        if (db.userExists(eAddress, user))
                        {
                            Toast.makeText(RegisterActivity.this, "User already exists.\nPlease login.", Toast.LENGTH_SHORT).show();
                        }
                        else
                        {
                            //if all fields correct and user is new -> add user to the database
                            Boolean userInserted = db.insertUser(user, eAddress, pass1);

                            if (userInserted)
                            {
                                Toast.makeText(RegisterActivity.this, "You are now registered!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                                db.close();
                                startActivity(intent);
                            }
                            else
                            {
                                Toast.makeText(RegisterActivity.this, "Registration failed.\nPlease check the credentials and try again.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                    else
                    {
                        Toast.makeText(RegisterActivity.this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
            else if (v.getId() == btnLoginHere.getId())
            {
                //move to the login activity
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        }
    };
}