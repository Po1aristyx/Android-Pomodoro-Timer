package com.zuoye.myapplication;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zuoye.myapplication.db.AppDatabase;
import com.zuoye.myapplication.entity.Task;

import java.util.List;

public class PomodoroActivity extends AppCompatActivity {

    private TextView tvTaskTitle;
    private TextView tvTimer;
    private TextView tvPomodoroState;
    private Button btnFinishEarly;
    
    private CountDownTimer countDownTimer;
    private int taskId;
    private long timeLeftInMillis;
    private boolean isResting = false;
    private final long REST_TIME_MILLIS = 5 * 60 * 1000L; // 5分钟休息

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        tvTaskTitle = findViewById(R.id.tv_pomodoro_task_title);
        tvPomodoroState = findViewById(R.id.tv_pomodoro_state);
        tvTimer = findViewById(R.id.tv_timer);
        btnFinishEarly = findViewById(R.id.btn_finish_early);

        taskId = getIntent().getIntExtra("task_id", -1);
        String taskTitle = getIntent().getStringExtra("task_title");
        int durationMinutes = getIntent().getIntExtra("task_duration", 25);

        tvTaskTitle.setText(taskTitle != null ? taskTitle : "专注任务");
        tvPomodoroState.setText("专注中");
        tvPomodoroState.setTextColor(0xFF4CAF50);
        
        timeLeftInMillis = durationMinutes * 60 * 1000L;
        updateCountDownText();

        startTimer();

        btnFinishEarly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                finish(); // 提前结束不计入完成
            }
        });
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                if (!isResting) {
                    // 专注结束，开始休息
                    isResting = true;
                    tvPomodoroState.setText("休息中");
                    tvPomodoroState.setTextColor(0xFF2196F3); // 蓝色
                    timeLeftInMillis = REST_TIME_MILLIS;
                    startTimer();
                } else {
                    // 休息结束，彻底完成
                    completeTask();
                }
            }
        }.start();
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String timeLeftFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeLeftFormatted);
    }
    
    private void completeTask() {
        if (taskId != -1) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    List<Task> tasks = AppDatabase.getDatabase(PomodoroActivity.this).taskDao().getAllTasks();
                    for (Task t : tasks) {
                        if (t.getId() == taskId) {
                            t.setCompleted(true);
                            AppDatabase.getDatabase(PomodoroActivity.this).taskDao().update(t);
                            break;
                        }
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(PomodoroActivity.this, "恭喜，番茄钟循环完成！", Toast.LENGTH_LONG).show();
                            finish();
                        }
                    });
                }
            }).start();
        } else {
            Toast.makeText(PomodoroActivity.this, "恭喜，番茄钟循环完成！", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
