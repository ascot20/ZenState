package com.example.zenstate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddTaskAdapter extends RecyclerView.Adapter<AddTaskAdapter.ViewHolder> {
    private List<Map.Entry<String, Boolean>> tasksList;
    private Streak streak;
    private String selectedYear;
    private AuthHelper authHelper;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView taskName;
        ImageButton deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            taskName = itemView.findViewById(R.id.add_task_name);
            deleteButton = itemView.findViewById(R.id.task_delete);
        }
    }

    public AddTaskAdapter(Streak streak, String selectedYear) {
        if (streak.getTasks() != null) {
            this.tasksList = new ArrayList<>(streak.getTasks().entrySet());
        }

        this.streak = streak;
        this.selectedYear = selectedYear;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_add_task, parent,
                false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (tasksList != null) {
            Map.Entry<String, Boolean> task = tasksList.get(position);
            holder.taskName.setText(task.getKey());
            holder.deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int positionIndex = holder.getAdapterPosition();

                    if (positionIndex != RecyclerView.NO_POSITION) {
                        String taskKey = task.getKey();

                        tasksList.remove(positionIndex);
                        streak.getTasks().remove(taskKey);

                        notifyItemRemoved(positionIndex);
                        notifyItemChanged(positionIndex, tasksList.size());
                    }

                }
            });
        }


    }

    @Override
    public int getItemCount() {
        if (tasksList == null) {
            return 0;
        }
        return tasksList.size();
    }

    public void updateTaskList(Map<String, Boolean> tasks) {
        tasksList = new ArrayList<>(tasks.entrySet());
    }
}

