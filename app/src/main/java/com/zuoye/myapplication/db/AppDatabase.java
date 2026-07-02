package com.zuoye.myapplication.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.zuoye.myapplication.dao.TaskDao;
import com.zuoye.myapplication.dao.UserDao;
import com.zuoye.myapplication.entity.Task;
import com.zuoye.myapplication.entity.User;

@Database(entities = {Task.class, User.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract TaskDao taskDao();
    public abstract UserDao userDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "smart_study_database")
                            .allowMainThreadQueries() // 为了简单起见，允许主线程查询（符合学生作业特征）
                            .fallbackToDestructiveMigration() // 升级版本时重建数据库
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
