package com.timmycodes.quizforkids;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    private EditText username,password;
    private Button btnLogin, btnShowUsers;
    private DatabaseHelper db;
    private CharSequence pageTitle = "Login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //setup toolbar/action bar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
        actionBar.setTitle(pageTitle);
        actionBar.setDisplayHomeAsUpEnabled(true);

        //get UI references
        username = findViewById(R.id.etUsernameLogin);
        password = findViewById(R.id.etPasswordLogin);

        btnLogin = findViewById(R.id.btnLogin);
        btnShowUsers = findViewById(R.id.btnShowUsers);

        //create DB instance
        db = new DatabaseHelper(LoginActivity.this);

        //set listener for login button
        btnLogin.setOnClickListener(onClickListener);
        btnShowUsers.setOnClickListener(onClickListener);
    }

    public View.OnClickListener onClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {

            //REMOVE SHOW USERS AND IF CONDITIONAL AFTER DEBUGGING
            if (v.getId() == btnLogin.getId())
            {
                //obtain text inputs
                String user = username.getText().toString();
                String pass = password.getText().toString();

                //check all fields present
                if (user.isEmpty() || pass.isEmpty())
                {
                    Toast.makeText(LoginActivity.this, "Please complete all fields.", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    //check user and password exist in database/are correct
                    if (db.validateLogin(user, pass))
                    {
                        Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        //get user record and pass to next activity

                        db.close();
                        intent.putExtra(HomeActivity.EXTRA_USERNAME, user);
                        startActivity(intent);
                    }
                    else
                    {
                        Toast.makeText(LoginActivity.this, "Incorrect Username or Password.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
            else if (v.getId() == btnShowUsers.getId())
            {
                viewAll();
            }
        }
    };

    public void viewAll()
    {
        Cursor res = db.viewAllRecords();
        //if no records -> show message
        if (res.getCount() == 0)
        {
            showMessage("Error", "No record found");
            return;
        }
        //build string of DB records iterating over cursor "res"
        StringBuilder buffer = new StringBuilder();
        while (res.moveToNext()) //while records exist
        {
            //add content to string buffer
            buffer.append("EMAIL: " + res.getString(0) + "\n");
            buffer.append("USERNAME: " + res.getString(1) + "\n");
            buffer.append("PASSWORD: " + res.getString(2) + "\n\n");
        }
        //display the resulting string buffer
        showMessage("Current User(s):", buffer.toString());
    }
    public void showMessage(String title, String msg)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle(title);
        builder.setMessage(msg);

        builder.show();
    }

}