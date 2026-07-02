package com.zuoye.myapplication;

import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zuoye.myapplication.db.AppDatabase;
import com.zuoye.myapplication.entity.Task;

public class FreeTimerActivity extends AppCompatActivity {

    private NumberPicker npStudyDuration;
    private NumberPicker npBreakDuration;
    private View pickerContainer;
    private TextView tvStatus;
    private TextView tvFreeTimer;
    private Button btnToggleTimer;
    private Button btnFinishTimer;

    private CountDownTimer countDownTimer;
    private boolean isRunning = false;
    private boolean isStudyPhase = true; // true=Study, false=Break
    
    private long timeLeftInMillis = 0;
    
    private int studyMinutes = 40;
    private int breakMinutes = 5;
    
    private int totalAccumulatedStudyMinutes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_free_timer);

        npStudyDuration = findViewById(R.id.np_study_duration);
        npBreakDuration = findViewById(R.id.np_break_duration);
        pickerContainer = findViewById(R.id.ll_picker_container);
        tvStatus = findViewById(R.id.tv_status);
        tvFreeTimer = findViewById(R.id.tv_free_timer);
        btnToggleTimer = findViewById(R.id.btn_toggle_timer);
        btnFinishTimer = findViewById(R.id.btn_finish_timer);

        npStudyDuration.setMinValue(1);
        npStudyDuration.setMaxValue(120);
        npStudyDuration.setValue(40); // 默认40分钟

        npBreakDuration.setMinValue(1);
        npBreakDuration.setMaxValue(60);
        npBreakDuration.setValue(5); // 默认5分钟

        btnToggleTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRunning) {
                    pauseTimer();
                } else {
                    if (timeLeftInMillis == 0) {
                        // 初始化时间
                        studyMinutes = npStudyDuration.getValue();
                        breakMinutes = npBreakDuration.getValue();
                        startNewPhase(true); // 始终从学习开始
                        pickerContainer.setVisibility(View.GONE);
                    } else {
                        // 恢复计时
                        resumeTimer();
                    }
                }
            }
        });

        btnFinishTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                
                if (totalAccumulatedStudyMinutes > 0) {
                    saveFreeTimeTask(totalAccumulatedStudyMinutes);
                } else {
                    finish(); 
                }
            }
        });
    }
    
    private void startNewPhase(boolean isStudy) {
        isStudyPhase = isStudy;
        if (isStudyPhase) {
            timeLeftInMillis = studyMinutes * 60 * 1000L;
            tvStatus.setText("📚 专注学习中...");
            tvStatus.setTextColor(0xFF4CAF50); // Green
            tvFreeTimer.setTextColor(0xFFFFFFFF);
        } else {
            timeLeftInMillis = breakMinutes * 60 * 1000L;
            tvStatus.setText("☕ 休息时间，放松一下");
            tvStatus.setTextColor(0xFF2196F3); // Blue
            tvFreeTimer.setTextColor(0xFF2196F3);
        }
        resumeTimer();
    }

    private void resumeTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                isRunning = false;
                playBeepSound();
                
                if (isStudyPhase) {
                    // 学习结束，累加时间，进入休息
                    totalAccumulatedStudyMinutes += studyMinutes;
                    startNewPhase(false);
                } else {
                    // 休息结束，进入下一次学习
                    startNewPhase(true);
                }
            }
        }.start();

        isRunning = true;
        btnToggleTimer.setText("暂停");
        btnToggleTimer.setBackgroundColor(0xFFFF9800); // Orange
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning = false;
        btnToggleTimer.setText("继续");
        btnToggleTimer.setBackgroundColor(0xFF4CAF50); // Green
    }

    private void updateTimerText() {
        int hours = (int) (timeLeftInMillis / 1000) / 3600;
        int minutes = (int) ((timeLeftInMillis / 1000) % 3600) / 60;
        int secs = (int) (timeLeftInMillis / 1000) % 60;

        String timeString;
        if (hours > 0) {
            timeString = String.format("%02d:%02d:%02d", hours, minutes, secs);
        } else {
            timeString = String.format("%02d:%02d", minutes, secs);
        }
        tvFreeTimer.setText(timeString);
    }
    
    private void playBeepSound() {
        try {
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            MediaPlayer mp = MediaPlayer.create(getApplicationContext(), notification);
            mp.start();
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mediaPlayer) {
                    mediaPlayer.release();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveFreeTimeTask(final int minutes) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Task freeTask = new Task("循环专注", minutes);
                freeTask.setCompleted(true);
                AppDatabase.getDatabase(FreeTimerActivity.this).taskDao().insert(freeTask);
                
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(FreeTimerActivity.this, "专注完成！已累计保存 " + minutes + " 分钟", Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
