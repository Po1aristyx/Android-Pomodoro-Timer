package com.zuoye.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.widget.TextView;
import com.zuoye.myapplication.db.AppDatabase;

public class StatsFragment extends Fragment {
    
    private TextView tvTotalMinutes;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        tvTotalMinutes = view.findViewById(R.id.tv_total_minutes);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            int total = AppDatabase.getDatabase(getContext()).taskDao().getTotalFocusMinutes();
            tvTotalMinutes.setText(total + " 分钟");
        }
    }
}
