package com.timmycodes.quizforkids;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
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

public class CartoonsActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "current_user";
    public static final String EXTRA_STARTTIME = "start time";
    String quizCategory = "Cartoon Quiz";
    DatabaseHelper db;
    Button btnOptionA, btnOptionB, btnOptionC, btnNextQuestion, btnPrevQuestion, btnSubmitAnswers;
    ImageView ivCartoonPic;
    TextView tvCartoonQuestion;
    String currentUser, userEmail, startDateTime, resultMessage;
    int qCount = 0, numCorrect, numIncorrect;
    //array of question objects
    Question[] questions = {
            new Question("What is the name of the father from the Simpsons cartoon?", R.drawable.simpsons, "Peter Simpson", "Flanders Simpson", "Homer Simpson", "Homer Simpson"),
            new Question("What is the name of the cat from the Tom and Jerry cartoon?", R.drawable.tom_and_jerry, "Jerry", "Tom", "Mickey", "Tom"),
            new Question("In the Bluey cartoon, what is the name of Bluey's best friend?", R.drawable.bluey_pic, "Chloe", "Fido", "Rusty", "Chloe"),
            new Question("In the Trolls series, who is the boyfriend of Queen Poppy?", R.drawable.branchandpoppy, "Guy Diamond", "Cooper", "Branch", "Branch"),
            new Question("What is the name of the youngest sibling in CoComelon?", R.drawable.cocomelon, "YoYo", "JJ", "TomTom", "JJ"),
            new Question("Who is Sponge Bob Square Pants' best friend?", R.drawable.spongebob, "Patrick Star", "Squidward", "Mr. Krabs", "Patrick Star"),
            new Question("What is the name of the female character with glasses from Scooby Doo?", R.drawable.scoobydoo, "Selma", "Velma", "Thelma", "Velma"),
            new Question("What is the name of the black duck from Looney Tunes?", R.drawable.looneytunes, "Donald", "Daisey", "Daffy","Daffy"),
            new Question("Who is Wile E. Coyote always trying to catch?", R.drawable.wiley_coyote, "Roadrunner", "Bugs Bunny", "Tassie Devil", "Roadrunner"),
            new Question("Which cartoon character eats spinach to become strong?", R.drawable.popeye, "Bananaman","Popeye", "Roger Ramjet", "Popeye")
    };
    String [] userInputs = new String[4];
    //ArrayList to hold randomly generated question numbers
    String [] qNumArray;
    Cursor questionCursor, userCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cartoons);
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

        ivCartoonPic = findViewById(R.id.ivCartoonPic);
        tvCartoonQuestion = findViewById(R.id.tvCartoonQuestion);
        btnOptionA = findViewById(R.id.btnOptionA);
        btnOptionB = findViewById(R.id.btnOptionB);
        btnOptionC = findViewById(R.id.btnOptionC);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);
        btnPrevQuestion = findViewById(R.id.btnPrevQuestion);
        btnSubmitAnswers = findViewById(R.id.btnSubmitAnswers);

        //set on click listeners
        btnOptionA.setOnClickListener(onClickListener);
        btnOptionB.setOnClickListener(onClickListener);
        btnOptionC.setOnClickListener(onClickListener);

        btnNextQuestion.setOnClickListener(onClickListener);
        btnPrevQuestion.setOnClickListener(onClickListener);
        btnSubmitAnswers.setOnClickListener(onClickListener);

        btnPrevQuestion.setVisibility(View.GONE);
        btnSubmitAnswers.setVisibility(View.GONE);

        //load quizzes into database on first run
        db = new DatabaseHelper(CartoonsActivity.this);

        //check if questions already loaded in DB
        if (!db.cartoonQsExist())
        {
            //loop through cartoon question array and add data to DB
            for (Question question : questions)
            {
                db.insertCartoonData(question);
            }
        }

        //generate the array of 4 random question numbers
        qNumArray = Question.genQuestionNums();

        //load random question set into cursor
        questionCursor = db.getCartoonQuestionSet(qNumArray);

        //load first question
        loadQuestion(questionCursor);

        userCursor = db.getUser(currentUser);
        //obtain email for results logging
        userEmail = userCursor.getString(0);

    }

    public View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (v.getId() == btnOptionA.getId())
            {
                //reset other buttons to white
                btnOptionB.setBackgroundColor(Color.WHITE);
                btnOptionC.setBackgroundColor(Color.WHITE);

                //change the color of button and text
                btnOptionA.setBackgroundColor(Color.CYAN);

                //add the string answer to userInputs array
                userInputs[qCount] = questionCursor.getString(3);
            }
            else if (v.getId() == btnOptionB.getId())
            {
                //reset other buttons to white
                btnOptionA.setBackgroundColor(Color.WHITE);
                btnOptionC.setBackgroundColor(Color.WHITE);

                //change the color of button and text
                btnOptionB.setBackgroundColor(Color.CYAN);

                //add the string answer to userInputs array
                userInputs[qCount] = questionCursor.getString(4);
            }
            else if (v.getId() == btnOptionC.getId())
            {
                //reset other buttons to white
                btnOptionA.setBackgroundColor(Color.WHITE);
                btnOptionB.setBackgroundColor(Color.WHITE);

                //change the color of button and text
                btnOptionC.setBackgroundColor(Color.CYAN);

                //add the string answer to userInputs array
                userInputs[qCount] = questionCursor.getString(5);
            }
            else if (v.getId() == btnNextQuestion.getId())
            {
                //reset all buttons to white
                btnOptionA.setBackgroundColor(Color.WHITE);
                btnOptionB.setBackgroundColor(Color.WHITE);
                btnOptionC.setBackgroundColor(Color.WHITE);

                //move up in user input array
                qCount++;

                //move cursor to next question
                questionCursor.moveToNext();

                //load question
                loadQuestion(questionCursor);

                //if answer exists highlight the respective button selected
                if (userInputs[qCount] != null)
                {
                    //3, 4, 5 are options 1, 2, 3 respectively
                    if (userInputs[qCount].equals(questionCursor.getString(3)))
                    {
                        btnOptionA.setBackgroundColor(Color.CYAN);
                    }
                    else if (userInputs[qCount].equals(questionCursor.getString(4)))
                    {
                        btnOptionB.setBackgroundColor(Color.CYAN);
                    }
                    else
                    {
                        btnOptionC.setBackgroundColor(Color.CYAN);
                    }
                }

            }
            else if (v.getId() == btnPrevQuestion.getId())
            {
                //reset all buttons to white
                btnOptionA.setBackgroundColor(Color.WHITE);
                btnOptionB.setBackgroundColor(Color.WHITE);
                btnOptionC.setBackgroundColor(Color.WHITE);

                //move down in user input array
                qCount--;

                //move cursor to previous question
                questionCursor.moveToPrevious();

                //load question
                loadQuestion(questionCursor);

                //if answer exists highlight the respective button selected
                if (userInputs[qCount] != null)
                {
                    //3, 4, 5 are options 1, 2, 3 respectively
                    if (userInputs[qCount].equals(questionCursor.getString(3)))
                    {
                        btnOptionA.setBackgroundColor(Color.CYAN);
                    }
                    else if (userInputs[qCount].equals(questionCursor.getString(4)))
                    {
                        btnOptionB.setBackgroundColor(Color.CYAN);
                    }
                    else
                    {
                        btnOptionC.setBackgroundColor(Color.CYAN);
                    }
                }

            } else if (v.getId() == btnSubmitAnswers.getId())
            {
                //if answers are not all filled in show warning with negative and positive
                //showMessage("Submit Answers?", "Are you sure, as you have not answered all question!?");
                // create dialog builder to confirm answer submission - (see Home Activity -> change password dialog)

                //check answers in the input array match/correct
                questionCursor.moveToFirst();

                for(String answer : userInputs)
                {
                    if (answer.equals(questionCursor.getString(6)))
                    {
                        numCorrect++;
                    }
                    else
                    {
                        numIncorrect++;
                    }
                    questionCursor.moveToNext();
                }
                int currentTotal = (numCorrect*3) - (numIncorrect);

                //get user total points across all attempts -> returns 0 if no previous attempts
                int overallTotal = db.getTotalPoints(userEmail);

                //add current attempt
                int newTotal = overallTotal + currentTotal;

                //add quiz attempt to DB RESULTS TABLE -> area, timestamp, points
                db.insertResult(userEmail, quizCategory, startDateTime, currentTotal);

                resultMessage = "Well done, " + currentUser + ", you have finished the \"Cartoons\" quiz with\n" +
                        numCorrect + " correct and " + numIncorrect + " incorrect answers or\n" +
                        currentTotal + " points for this attempt.\n\n Overall you have " + newTotal + " points.";

                //go to new activity -> displays trophy image and message with button to exit and return to home menu
                Intent intent = new Intent(CartoonsActivity.this, FinshedActivity.class);
                intent.putExtra(FinshedActivity.EXTRA_USERNAME, currentUser);
                intent.putExtra(FinshedActivity.EXTRA_FINAL_MESSAGE, resultMessage);
                startActivity(intent);
            }

            //last question hide next button, first question hide prev button, else show both
            if ((qCount + 1) == qNumArray.length)
            {
                btnNextQuestion.setVisibility(View.GONE);
                btnPrevQuestion.setVisibility(View.VISIBLE);
                btnSubmitAnswers.setVisibility(View.VISIBLE);
            }
            else if (qCount == 0)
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

    //loads question from DB/Cursor into view objects
    private void loadQuestion(@NonNull Cursor questionCursor) {
        tvCartoonQuestion.setText(questionCursor.getString(1));
        ivCartoonPic.setImageResource(questionCursor.getInt(2));
        //options are column indices: 3, 4, and 5
        btnOptionA.setText(questionCursor.getString(3));
        btnOptionB.setText(questionCursor.getString(4));
        btnOptionC.setText(questionCursor.getString(5));
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item)
    {
        if (item.getItemId() == android.R.id.home) {
            Intent intent = new Intent(CartoonsActivity.this, HomeActivity.class);
            intent.putExtra(HomeActivity.EXTRA_USERNAME, currentUser);
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }

}