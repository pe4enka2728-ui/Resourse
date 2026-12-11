package com.example.svet;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;

    private static final int RED = 0;
    private static final int YELLOW = 1;
    private static final int GREEN = 2;

    private static final int[] COLOR_NAMES = {R.string.red, R.string.yellow, R.string.green};
    private static final int[] COLORS = {R.color.redColor, R.color.yellowColor, R.color.greenColor};

    private TextView countdownLabel;
    private Button autoButton;
    private Button[] manualButtons;
    private ColorStateList defaultButtonTint;
    private ColorStateList defaultButtonTextColors;
    private CountDownTimer timer;
    private long cycleDuration;
    private long tickInterval;
    private long phaseEndsAt;
    private int manualColor = RED;
    private int autoColor = RED;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textViewInfo);

        Button yellowButton = findViewById(R.id.button_yellow);
        yellowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                myTextView.setText(R.string.yellow);
                myConstraintLayout.setBackgroundColor(ContextCompat
                        .getColor(MainActivity.this, R.color.yellowColor));
                manualColor = YELLOW;
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(myConstraintLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupAutoMode(yellowButton, savedInstanceState);
    }

    public void onGreenButtonClick(View view) {
        myTextView.setText(R.string.green);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.greenColor));
        manualColor = GREEN;
    }

    public void onRedButtonClick(View view) {
        myTextView.setText(R.string.red);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.redColor));
        manualColor = RED;
    }

    private void setupAutoMode(Button yellowButton, Bundle savedInstanceState) {
        countdownLabel = findViewById(R.id.countdown);
        autoButton = findViewById(R.id.button_auto);
        Button redButton = findViewById(R.id.button_red);
        Button greenButton = findViewById(R.id.button_green);
        manualButtons = new Button[] {redButton, yellowButton, greenButton};
        defaultButtonTint = redButton.getBackgroundTintList();
        defaultButtonTextColors = redButton.getTextColors();

        tickInterval = getResources().getInteger(R.integer.countdown_tick_millis);
        cycleDuration = getResources().getInteger(R.integer.countdown_seconds) * tickInterval;

        autoButton.setOnClickListener(view -> {
            if (timer == null) {
                autoColor = RED;
                startPhase(cycleDuration);
            } else {
                stopAuto();
            }
        });

        if (savedInstanceState != null) {
            manualColor = savedInstanceState.getInt("manualColor", RED);
            long savedDeadline = savedInstanceState.getLong("phaseEndsAt");
            if (savedDeadline > 0) {
                autoColor = savedInstanceState.getInt("autoColor", RED);
                startPhase(Math.max(1, savedDeadline - SystemClock.elapsedRealtime()));
                return;
            }
        }
        showManualScreen();
    }

    private void showManualScreen() {
        myTextView.setText(COLOR_NAMES[manualColor]);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, COLORS[manualColor]));
        showCountdown(cycleDuration);
    }

    private void startPhase(long remainingMillis) {
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.autoBackground));
        autoButton.setText(R.string.stop);
        myTextView.setText(COLOR_NAMES[autoColor]);
        ColorStateList tint = ColorStateList.valueOf(ContextCompat.getColor(this, COLORS[autoColor]));
        int textColor = ContextCompat.getColor(this, R.color.black);
        for (Button button : manualButtons) {
            button.setEnabled(false);
            button.setTextColor(textColor);
            button.setBackgroundTintList(tint);
        }

        showCountdown(remainingMillis);
        phaseEndsAt = SystemClock.elapsedRealtime() + remainingMillis;
        timer = new CountDownTimer(remainingMillis, tickInterval) {
            @Override
            public void onTick(long millisUntilFinished) {
                showCountdown(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                autoColor = (autoColor + 1) % COLORS.length;
                startPhase(cycleDuration);
            }
        }.start();
    }

    private void showCountdown(long remainingMillis) {
        long seconds = (remainingMillis + tickInterval - 1) / tickInterval;
        countdownLabel.setText(getString(R.string.countdown_format, seconds));
    }

    private void stopAuto() {
        timer.cancel();
        timer = null;
        phaseEndsAt = 0;
        for (Button button : manualButtons) {
            button.setBackgroundTintList(defaultButtonTint);
            button.setTextColor(defaultButtonTextColors);
            button.setEnabled(true);
        }
        autoButton.setText(R.string.auto);
        showManualScreen();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("manualColor", manualColor);
        outState.putInt("autoColor", autoColor);
        outState.putLong("phaseEndsAt", phaseEndsAt);
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }
}
