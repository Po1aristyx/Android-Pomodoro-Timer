package com.zuoye.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zuoye.myapplication.db.AppDatabase;
import com.zuoye.myapplication.entity.Task;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle;
    private EditText etTaskDuration;
    private Button btnSaveTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTaskTitle = findViewById(R.id.et_task_title);
        etTaskDuration = findViewById(R.id.et_task_duration);
        btnSaveTask = findViewById(R.id.btn_save_task);

        btnSaveTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTaskTitle.getText().toString().trim();
                String durationStr = etTaskDuration.getText().toString().trim();

                if (TextUtils.isEmpty(title) || TextUtils.isEmpty(durationStr)) {
                    Toast.makeText(AddTaskActivity.this, "请填写完整信息", Toast.LENGTH_SHORT).show();
                    return;
                }

                int duration = Integer.parseInt(durationStr);
                
                // 保存到数据库
                Task task = new Task(title, duration);
                AppDatabase.getDatabase(AddTaskActivity.this).taskDao().insert(task);

                Toast.makeText(AddTaskActivity.this, "保存成功", Toast.LENGTH_SHORT).show();
                finish(); // 关闭当前页面，返回上一页
            }
        });
    }
}
