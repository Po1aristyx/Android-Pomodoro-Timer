package com.zuoye.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zuoye.myapplication.db.AppDatabase;
import com.zuoye.myapplication.entity.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.et_reg_username);
        etPassword = findViewById(R.id.et_reg_password);
        btnRegister = findViewById(R.id.btn_register_submit);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                    Toast.makeText(RegisterActivity.this, "用户名或密码不能为空！", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                AppDatabase db = AppDatabase.getDatabase(RegisterActivity.this);
                
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        User existUser = db.userDao().findByUsername(username);
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (existUser != null) {
                                    Toast.makeText(RegisterActivity.this, "用户名已存在！", Toast.LENGTH_SHORT).show();
                                } else {
                                    new Thread(new Runnable() {
                                        @Override
                                        public void run() {
                                            User newUser = new User(username, password);
                                            db.userDao().insert(newUser);
                                            
                                            runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    Toast.makeText(RegisterActivity.this, "注册成功，请登录！", Toast.LENGTH_SHORT).show();
                                                    finish(); // 返回登录页
                                                }
                                            });
                                        }
                                    }).start();
                                }
                            }
                        });
                    }
                }).start();
            }
        });
    }
}
