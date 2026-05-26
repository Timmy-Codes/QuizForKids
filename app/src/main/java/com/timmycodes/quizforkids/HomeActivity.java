package com.timmycodes.quizforkids;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

public class HomeActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "current_user";
    CharSequence pageTitle = "Quiz Menu";
    DatabaseHelper db;
    CardView btnAnimalsQuiz, btnCartoonQuiz;
    Button btnPastAttempts, btnQuizRules, btnChangePassword, btnLogOut, btnMostRecent, btnCategory, btnExit;
    Cursor userCursor;
    String currentUser, userEmail;
    EditText etCurrentPass, etNewPass, etConfirmPass;
    TextView tvCancel, tvOK, tvPassNotMatch, tvResultsTitle, tvResultsMessage;

    // Try to use a Bundle to pass start time and user to quiz activity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentUser = Objects.requireNonNull(getIntent().getExtras()).getString(EXTRA_USERNAME);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
        actionBar.setTitle(pageTitle);

        btnAnimalsQuiz = findViewById(R.id.animalCard);
        btnAnimalsQuiz.setOnClickListener(onClickListener);
        btnCartoonQuiz = findViewById(R.id.cartoonCard);
        btnCartoonQuiz.setOnClickListener(onClickListener);
        btnQuizRules = findViewById(R.id.btnQuizRules);
        btnQuizRules.setOnClickListener(onClickListener);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnChangePassword.setOnClickListener(onClickListener);
        btnLogOut = findViewById(R.id.btnLogOut);
        btnLogOut.setOnClickListener(onClickListener);

        btnPastAttempts = findViewById(R.id.btnPastAttempts);
        btnPastAttempts.setOnClickListener(onClickListener);

        db = new DatabaseHelper(HomeActivity.this); //used to retrieve results

        userCursor = db.getUser(currentUser);
        //obtain email for results logging
        userEmail = userCursor.getString(0);
    }

    public View.OnClickListener onClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            if (v.getId() == btnAnimalsQuiz.getId())
            {
                //get quiz start timestamp and store in currentDateTime variable
                String startTime = getStartTime();

                //start the animal quiz activity
                Intent intent = new Intent(HomeActivity.this, AnimalsActivity.class);
                intent.putExtra(AnimalsActivity.EXTRA_USERNAME, currentUser);
                intent.putExtra(AnimalsActivity.EXTRA_STARTTIME, startTime);
                startActivity(intent);
            }
            else if (v.getId() == btnCartoonQuiz.getId())
            {
                //move to the cartoon quiz activity
                //get quiz start timestamp and store in currentDateTime variable
                String startTime = getStartTime();

                //start the animal quiz activity
                Intent intent = new Intent(HomeActivity.this, CartoonsActivity.class);
                intent.putExtra(AnimalsActivity.EXTRA_USERNAME, currentUser);
                intent.putExtra(AnimalsActivity.EXTRA_STARTTIME, startTime);
                startActivity(intent);

            }
            else if (v.getId() == btnPastAttempts.getId())
            {
                viewPastAttempts();
            }
            else if (v.getId() == btnQuizRules.getId())
            {
                //show the quiz instructions as dialog with following text
                Intent intent = new Intent(HomeActivity.this, RulesActivity.class);
                intent.putExtra(RulesActivity.EXTRA_USERNAME, currentUser);
                startActivity(intent);
            }
            else if (v.getId() == btnChangePassword.getId())
            {
                //use a dialog with custom layout
                changePasswordDialog();
            }
            else if (v.getId() == btnLogOut.getId())
            {
                Intent intent = new Intent(HomeActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        }
    };

    public void viewPastAttempts()
    {
        Cursor cursor = db.getResults(userEmail);

        int userTotal = db.getTotalPoints(userEmail);

        //if no records -> show message
        if (cursor.getCount() == 0)
        {
            showMessage("Error", "No record found");
            return;
        }

        //build string of DB records iterating over cursor
        StringBuilder buffer = new StringBuilder();
        while (cursor.moveToNext()) //while records exist
        {
            //add content to string buffer
            buffer.append(cursor.getString(1) + "\n");
            buffer.append("Attempt started on: " + cursor.getString(2) + "\n");
            buffer.append("Points earned: " + cursor.getString(3) + "\n\n");
        }

        cursor.close();
        //display the resulting string buffer
        showMessage("Hi " + currentUser + ", you have earned " + userTotal + " points in the following attempts:", buffer.toString());
    }

    int sortCount = 1;
    public void showMessage(String title, String msg)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        //create LayoutInflater object
        LayoutInflater inflater = getLayoutInflater();

        //inflate current view
        View view = inflater.inflate(R.layout.past_attempts, null);
        //get UI references in View
        tvResultsTitle = view.findViewById(R.id.tvResultsTitle);
        tvResultsMessage = view.findViewById(R.id.tvResultsMessage);
        tvResultsMessage.setMovementMethod(new ScrollingMovementMethod());
        btnMostRecent = view.findViewById(R.id.btnMostRecent);
        btnCategory = view.findViewById(R.id.btnCategory);
        btnExit = view.findViewById(R.id.btnExit);

        builder.setCancelable(false);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.show();

        tvResultsTitle.setText(title);
        tvResultsMessage.setText(msg);

        btnMostRecent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Cursor cursor = db.getResultsTimeDesc(userEmail);

                //build string of DB records iterating over cursor
                StringBuilder buffer = new StringBuilder();
                while (cursor.moveToNext()) //while records exist
                {
                    //add content to string buffer
                    buffer.append(cursor.getString(1) + "\n");
                    buffer.append("Attempt started on: " + cursor.getString(2) + "\n");
                    buffer.append("Points earned: " + cursor.getString(3) + "\n\n");
                }
                //set the text views with results
                tvResultsMessage.setText(buffer.toString());

                cursor.close();
            }
        });

        btnCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Cursor cursor = db.getResultsCatAnimals(userEmail);
                //build string of DB records iterating over cursor
                StringBuilder buffer = new StringBuilder();
                while (cursor.moveToNext()) //while records exist
                {
                    //add content to string buffer
                    buffer.append(cursor.getString(1) + "\n");
                    buffer.append("Attempt started on: " + cursor.getString(2) + "\n");
                    buffer.append("Points earned: " + cursor.getString(3) + "\n\n");
                }
                //set the text views with results
                tvResultsMessage.setText(buffer.toString());

                cursor.close();
            }
        });

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

    }

    public String getStartTime()
    {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatDateTime = new SimpleDateFormat("dd-MM-yy hh:mm", Locale.ENGLISH);

        return formatDateTime.format(calendar.getTime());
    }

    public Boolean changePasswordDialog()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        //create LayoutInflater object
        LayoutInflater inflater = getLayoutInflater();

        //inflate current view
        View view = inflater.inflate(R.layout.change_password, null);

        //get UI references in View
        etCurrentPass = view.findViewById(R.id.etCurrentPass);
        etNewPass = view.findViewById(R.id.etNewPass);
        etConfirmPass = view.findViewById(R.id.etConfirmPass);
        tvCancel = view.findViewById(R.id.tvCancel);
        tvOK = view.findViewById(R.id.tvOK);
        tvPassNotMatch = view.findViewById(R.id.tvPassNotMatch);

        builder.setView(view);
        builder.setCancelable(false);

        AlertDialog dialog = builder.create();
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        dialog.show();

        etConfirmPass.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                String password = etNewPass.getText().toString();
                String cpassword = etConfirmPass.getText().toString();
                if (editable.length() > 0 && password.length() > 0) {

                    if(!cpassword.equals(password)){
                        tvPassNotMatch.setText("Passwords do not match!");
                    }
                    else
                    {
                        tvPassNotMatch.setText("");
                    }
                }
            }
        });

        tvOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oldPassword = etCurrentPass.getText().toString();
                String password = etNewPass.getText().toString();
                String confirmPassword = etConfirmPass.getText().toString();

                userCursor = db.getUser(currentUser); //get most current details from DB

                if (!userCursor.getString(2).equals(oldPassword))
                {
                    Toast.makeText(HomeActivity.this, "Incorrect current password!", Toast.LENGTH_SHORT).show();
                }
                else if (!password.equals(confirmPassword))
                {
                    Toast.makeText(HomeActivity.this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    if (db.changeUserPassword(currentUser, password))
                    {
                        Toast.makeText(HomeActivity.this, "Password changed successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                }
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        return true;
    }
/*
    //add menu to action/toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    //function to handle toolbar menu events (clicks)
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item)
    {
        //CODE HERE FOR ON CLICKS
        return true;
    }
*/

}