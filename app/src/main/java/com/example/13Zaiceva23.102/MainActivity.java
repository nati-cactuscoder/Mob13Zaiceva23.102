package com.example.pr13kablukovpr23102;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private ImageView car1, car2;
    private LinearLayout roadContainer;
    private Button btnStart, btnCar1, btnCar2;
    private TextView tvResult, tvCounter;
    private Switch switchGameMode;

    private boolean isStarted = false;
    private boolean isFinished = false;
    private boolean isSinglePlayer = true;

    private int clickCounter = 0;

    private int finishLineX = 0;

    private Handler handler = new Handler();
    private Runnable autoMoveRunnable;

    private static final int CAR_SPEED_PLAYER = 40;
    private static final int CAR_SPEED_AUTO = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRoad();
        setupListeners();
        setupAutoMove();
    }

    private void initViews() {
        try {
            car1 = findViewById(R.id.car1);
            car2 = findViewById(R.id.car2);
            roadContainer = findViewById(R.id.roadContainer);
            btnStart = findViewById(R.id.btnStart);
            btnCar1 = findViewById(R.id.btnCar1);
            btnCar2 = findViewById(R.id.btnCar2);
            tvResult = findViewById(R.id.tvResult);
            tvCounter = findViewById(R.id.tvCounter);
            switchGameMode = findViewById(R.id.switchGameMode);

            if (car1 == null) throw new Exception("car1 не найден");
            if (car2 == null) throw new Exception("car2 не найден");
            if (roadContainer == null) throw new Exception("roadContainer не найден");

        } catch (Exception e) {
            Toast.makeText(this, "Ошибка инициализации: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupRoad() {
        roadContainer.post(new Runnable() {
            @Override
            public void run() {
                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                roadContainer.getLayoutParams().width = screenWidth * 3;
                roadContainer.requestLayout();

                finishLineX = screenWidth - 40;
            }
        });
    }

    private void setupListeners() {
        if (switchGameMode != null) {
            switchGameMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                isSinglePlayer = isChecked;
                if (isSinglePlayer) {
                    if (btnCar2 != null) btnCar2.setVisibility(View.GONE);
                    if (tvResult != null) tvResult.setText("Режим одного игрока");
                } else {
                    if (btnCar2 != null) btnCar2.setVisibility(View.VISIBLE);
                    if (tvResult != null) tvResult.setText("Режим двух игроков");
                }
                resetGame();
            });
        }
    }

    private void setupAutoMove() {
        autoMoveRunnable = new Runnable() {
            @Override
            public void run() {
                if (isStarted && !isFinished && isSinglePlayer && car2 != null) {
                    float currentX = car2.getX();
                    car2.setX(currentX + CAR_SPEED_AUTO);

                    if (currentX + car2.getWidth() >= finishLineX) {
                        finishGame(false);
                    } else {
                        handler.postDelayed(this, 50);
                    }
                }
            }
        };
    }

    public void onStartClick(View view) {
        if (isFinished) {
            resetGame();
            return;
        }

        if (!isStarted) {
            startGame();
        } else {
            pauseGame();
        }
    }

    private void startGame() {
        isStarted = true;
        isFinished = false;
        if (btnStart != null) btnStart.setText("ПАУЗА");
        if (tvResult != null) tvResult.setText("ГОНКА!");
        clickCounter = 0;
        updateCounter();

        if (isSinglePlayer) {
            handler.post(autoMoveRunnable);
        }
    }

    private void pauseGame() {
        isStarted = false;
        if (btnStart != null) btnStart.setText("ПРОДОЛЖИТЬ");
        if (tvResult != null) tvResult.setText("ПАУЗА");
        handler.removeCallbacks(autoMoveRunnable);
    }

    private void resetGame() {
        isStarted = false;
        isFinished = false;

        if (car1 != null) car1.setX(50);
        if (car2 != null) car2.setX(50);

        if (btnStart != null) btnStart.setText("СТАРТ");
        if (tvResult != null) tvResult.setText(isSinglePlayer ? "Режим одного игрока" : "Режим двух игроков");

        clickCounter = 0;
        updateCounter();

        handler.removeCallbacks(autoMoveRunnable);
    }

    public void onCar1Click(View view) {
        if (isStarted && !isFinished && car1 != null) {
            float currentX = car1.getX();
            car1.setX(currentX + CAR_SPEED_PLAYER);

            clickCounter++;
            updateCounter();

            if (currentX + car1.getWidth() >= finishLineX) {
                finishGame(true);
            }
        }
    }

    public void onCar2Click(View view) {
        if (isStarted && !isFinished && !isSinglePlayer && car2 != null) {
            float currentX = car2.getX();
            car2.setX(currentX + CAR_SPEED_PLAYER);

            if (currentX + car2.getWidth() >= finishLineX) {
                finishGame(false);
            }
        }
    }

    private void finishGame(boolean car1Wins) {
        isFinished = true;
        isStarted = false;
        if (btnStart != null) btnStart.setText("ЗАНОВО");

        handler.removeCallbacks(autoMoveRunnable);

        if (isSinglePlayer) {
            if (car1Wins) {
                if (tvResult != null) tvResult.setText("ПОБЕДА!\nНажатий: " + clickCounter);
                Toast.makeText(this, "Вы победили! Нажатий: " + clickCounter, Toast.LENGTH_LONG).show();
            } else {
                if (tvResult != null) tvResult.setText("ПРОИГРЫШ!");
                Toast.makeText(this, "Фиолетовая машина победила", Toast.LENGTH_LONG).show();
            }
        } else {
            if (car1Wins) {
                if (tvResult != null) tvResult.setText("КРАСНАЯ МАШИНА\nПОБЕДИЛА!");
                Toast.makeText(this, "Полицейская машина победила!", Toast.LENGTH_LONG).show();
            } else {
                if (tvResult != null) tvResult.setText("ЖЕЛТАЯ МАШИНА\nПОБЕДИЛА!");
                Toast.makeText(this, "Фиолетовая машина победила!", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateCounter() {
        if (tvCounter != null) {
            tvCounter.setText("Нажатий: " + clickCounter);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isStarted) {
            pauseGame();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(autoMoveRunnable);
    }
}