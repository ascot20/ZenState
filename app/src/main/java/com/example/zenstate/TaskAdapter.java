package com.example.zenstate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<Map.Entry<String, Boolean>> tasksList;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView taskName;
        CheckBox taskCheckBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            taskName = itemView.findViewById(R.id.task_name);
            taskCheckBox = itemView.findViewById(R.id.task_checkbox);
        }
    }

    public TaskAdapter(Streak streak) {
        this.tasksList = new ArrayList<>(streak.getTasks().entrySet());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent,
                false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskAdapter.ViewHolder holder, int position) {
        Map.Entry<String, Boolean> task = tasksList.get(position);
        holder.taskName.setText(task.getKey());
        holder.taskCheckBox.setChecked(task.getValue());

        holder.taskCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                task.setValue(isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasksList.size();
    }
}
