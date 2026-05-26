package com.timmycodes.quizforkids;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

public class FinshedActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "current_user";
    public static final String EXTRA_FINAL_MESSAGE = "final message";

    String title = "Quiz Complete", finalMessage, currentUser;
    Button btnFinish;
    TextView tvFinalMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_finshed);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
        actionBar.setTitle(title);

        currentUser = Objects.requireNonNull(getIntent().getExtras()).getString(EXTRA_USERNAME);

        //get UI references
        btnFinish = findViewById(R.id.btnFinish);
        tvFinalMessage = findViewById(R.id.tvFinalMessage);

        //get final message from intent
        finalMessage = Objects.requireNonNull(getIntent().getExtras().getString(EXTRA_FINAL_MESSAGE));

        //display the final message
        tvFinalMessage.setText(finalMessage);

        btnFinish.setOnClickListener(onClickListener);
    }

    public View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if(v.getId() == btnFinish.getId())
            {
                //return to home menu
                Intent intent = new Intent(FinshedActivity.this, HomeActivity.class);
                intent.putExtra(HomeActivity.EXTRA_USERNAME, currentUser);
                startActivity(intent);
            }
        }
    };

}