package com.zuoye.myapplication;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zuoye.myapplication.entity.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskDeleteListener {
        void onDelete(Task task);
    }

    private List<Task> taskList;
    private Context context;
    private OnTaskDeleteListener deleteListener;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskDeleteListener deleteListener) {
        this.context = context;
        this.taskList = taskList;
        this.deleteListener = deleteListener;
    }

    public void setTasks(List<Task> tasks) {
        this.taskList = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDuration.setText(task.getDurationMinutes() + " 分钟");
        
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (deleteListener != null) {
                    deleteListener.onDelete(task);
                }
            }
        });

        if (task.isCompleted()) {
            holder.btnStart.setText("已完成");
            holder.btnStart.setEnabled(false);
            holder.btnStart.setBackgroundColor(0xFFCCCCCC);
        } else {
            holder.btnStart.setText("开始");
            holder.btnStart.setEnabled(true);
            holder.btnStart.setBackgroundColor(0xFF4CAF50); // Green color
            holder.btnStart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, PomodoroActivity.class);
                    intent.putExtra("task_id", task.getId());
                    intent.putExtra("task_title", task.getTitle());
                    intent.putExtra("task_duration", task.getDurationMinutes());
                    context.startActivity(intent);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return taskList == null ? 0 : taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDuration;
        Button btnStart;
        TextView btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvDuration = itemView.findViewById(R.id.tv_item_duration);
            btnStart = itemView.findViewById(R.id.btn_item_start);
            btnDelete = itemView.findViewById(R.id.btn_item_delete);
        }
    }
}
