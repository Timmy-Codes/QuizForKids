package com.timmycodes.quizforkids;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

public class AnimalsActivity extends AppCompatActivity
{
    // TO DO:
    // Animate transitions between questions and then also at and gor final result (play triumphant sound and conffetti?)

    public static final String EXTRA_USERNAME = "current_user";
    public static final String EXTRA_STARTTIME = "start time";
    String quizCategory = "Animal Quiz";
    DatabaseHelper db;
    Button btnNextQuestion, btnPrevQuestion, btnSubmitAnswers;
    ImageView ivAnimalPic;
    TextView tvAnimalQuestion;
    EditText etAnswerInput;
    String currentUser, userEmail, startDateTime, resultMessage;
    int qCount = 1, numCorrect, numIncorrect;
    //array of question objects
    Question[] questions = {
            new Question("What type of animal is this?", R.drawable.cat_pic, "cat"),
            new Question("What type of animal is this?", R.drawable.frog_pic, "frog"),
            new Question("What type of animal is this?", R.drawable.kangaroo_pic, "kangaroo"),
            new Question("What type of animal is this?", R.drawable.koala_pic, "koala"),
            new Question("What type of animal is this?", R.drawable.bee_pic, "bee"),
            new Question("What type of animal is this?", R.drawable.lion_pic, "lion"),
            new Question("What type of animal is this?", R.drawable.duck_pic, "duck"),
            new Question("What type of animal is this?", R.drawable.dog_pic, "dog"),
            new Question("What type of animal is this?", R.drawable.turtle_pic, "turtle"),
            new Question("What type of animal is this?", R.drawable.rabbit_pic, "rabbit")
    };
    String [] userInputs = new String[4];
    //ArrayList to hold randomly generated question numbers
    String [] qNumArray;
    Cursor questionCursor, userCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_animals);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentUser = Objects.requireNonNull(getIntent().getExtras()).getString(EXTRA_USERNAME);
        startDateTime = Objects.requireNonNull(getIntent().getExtras().getString(EXTRA_STARTTIME));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
        actionBar.setTitle(quizCategory);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);

        btnNextQuestion = findViewById(R.id.btnNextQuestion);
        btnPrevQuestion = findViewById(R.id.btnPrevQuestion);
        btnNextQuestion.setOnClickListener(onClickListener);
        btnPrevQuestion.setOnClickListener(onClickListener);
        btnPrevQuestion.setVisibility(View.GONE);
        btnSubmitAnswers = findViewById(R.id.btnSubmitAnswers);
        btnSubmitAnswers.setOnClickListener(onClickListener);
        btnSubmitAnswers.setVisibility(View.GONE);

        tvAnimalQuestion = findViewById(R.id.tvAnimalQuestion);
        ivAnimalPic = findViewById(R.id.ivAnimalPic);
        etAnswerInput = findViewById(R.id.etAnswerInput);

        //load quizzes into database on first run
        db = new DatabaseHelper(AnimalsActivity.this);

        //check if questions already loaded in DB
        if (!db.animalQsExist())
        {
            //loop through animal question array and add data to DB
            for (Question question : questions)
            {
                db.insertAnimalData(question);
            }
        }
        //generate the array of 4 random question numbers
        qNumArray = Question.genQuestionNums();

        //load random question set into cursor
        questionCursor = db.getAnimalQuestionSet(qNumArray);

        //load first question
        loadQuestion(questionCursor);

        userCursor = db.getUser(currentUser);
        //obtain email for results logging
        userEmail = userCursor.getString(0);
    }

    private void loadQuestion(@NonNull Cursor questionCursor) {
        tvAnimalQuestion.setText(questionCursor.getString(1));
        ivAnimalPic.setImageResource(questionCursor.getInt(2));
    }

    public View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(@NonNull View v) {
            if (v.getId() == btnNextQuestion.getId())
            {
                //submit current edit text input to answers array
                userInputs[qCount - 1] = etAnswerInput.getText().toString();
                etAnswerInput.setText("");

                //load next question
                qCount++;
                //if answer exists load into edit text
                etAnswerInput.setText(userInputs[qCount - 1]);

                //move cursor to next question
                questionCursor.moveToNext();

                //call load question function
                loadQuestion(questionCursor);

            }
            else if (v.getId() == btnPrevQuestion.getId())
            {
                //submit current edit text input to answers array
                userInputs[qCount - 1] = etAnswerInput.getText().toString();
                etAnswerInput.setText("");

                //load previous question
                qCount--;
                //if answer exists load into edit text
                etAnswerInput.setText(userInputs[qCount - 1]);

                //move cursor to previous question
                questionCursor.moveToPrevious();

                //call load question function
                loadQuestion(questionCursor);

            } else if (v.getId() == btnSubmitAnswers.getId())
            {
                //submit current edit text input to answers array
                userInputs[qCount - 1] = etAnswerInput.getText().toString();
                etAnswerInput.setText("");

                //if answers are not all filled in show warning with negative and positive
                //showMessage("Submit Answers?", "Are you sure, as you have not answered all question!?");
                // create dialog builder to confirm answer submission - (see Home Activity -> change password dialog)

                //check answers in the input array match/correct
                questionCursor.moveToFirst();

                for(String answer : userInputs)
                {
                    if (answer.toLowerCase().equals(questionCursor.getString(3)))
                    {
                        numCorrect++;
                    }
                    else {

                        numIncorrect++;
                    }
                    questionCursor.moveToNext();
                }
                int currentTotal = (numCorrect*3) - (numIncorrect); // tally total points

                //get user total points across all attempts -> returns 0 if no previous attempts
                int overallTotal = db.getTotalPoints(userEmail);

                //add current attempt
                int newTotal = overallTotal + currentTotal;

                //add quiz attempt to DB RESULTS TABLE -> area, timestamp, points
                db.insertResult(userEmail, quizCategory, startDateTime, currentTotal);

                resultMessage = "Well done, " + currentUser + ", you have finished the \"Animals\" quiz with\n" +
                        numCorrect + " correct and " + numIncorrect + " incorrect answers or\n" +
                        currentTotal + " points for this attempt.\n\n Overall you have " + newTotal + " points.";

                //go to new activity -> displays trophy image and message with button to exit and return to home menu
                // add animation here - confetti??
                Intent intent = new Intent(AnimalsActivity.this, FinshedActivity.class);
                intent.putExtra(FinshedActivity.EXTRA_USERNAME, currentUser);
                intent.putExtra(FinshedActivity.EXTRA_FINAL_MESSAGE, resultMessage);
                startActivity(intent);

            }


            //last question hide next button, first question hide prev button, else show both
            if (qCount == qNumArray.length)
            {
                btnNextQuestion.setVisibility(View.GONE);
                btnPrevQuestion.setVisibility(View.VISIBLE);
                btnSubmitAnswers.setVisibility(View.VISIBLE);
            }
            else if (qCount == 1)
            {
                btnPrevQuestion.setVisibility(View.GONE);
                btnNextQuestion.setVisibility(View.VISIBLE);
            }
            else
            {
                btnNextQuestion.setVisibility(View.VISIBLE);
                btnPrevQuestion.setVisibility(View.VISIBLE);
            }
        }
    };

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item)
    {
        if (item.getItemId() == android.R.id.home) {
            Intent intent = new Intent(AnimalsActivity.this, HomeActivity.class);
            intent.putExtra(HomeActivity.EXTRA_USERNAME, currentUser);
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }

}