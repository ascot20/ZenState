package com.example.zenstate;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StreakAdapter extends RecyclerView.Adapter<StreakAdapter.ViewHolder> {
    private List<Streak> streaks;

    //provide reference to the view
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private View cellView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cellView = itemView.findViewById(R.id.streak_cell);
        }
    }

    public StreakAdapter(List<Streak> streaks) {
        this.streaks = streaks;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_streak, parent,
                false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        //get streak and bind the data to the view
        Streak streak = streaks.get(position);
        int color = getColorForStreak(streak.getOffTimeMinutes(), streak.getTotalDuration());
        holder.cellView.setBackgroundColor(color);
    }

    @Override
    public int getItemCount() {
        return streaks.size();
    }

    private int getColorForStreak(int offTime, int TotalDuration) {
        if(TotalDuration == 0){
            return Color.parseColor("#E3E1EC");
        }else if (offTime >= TotalDuration / 2) {
            return Color.parseColor("#515B92");
        } else if (offTime > 0) {
            return Color.parseColor("#BAC3FF");
        } else {
            return Color.parseColor("#E3E1EC");
        }
    }
}
