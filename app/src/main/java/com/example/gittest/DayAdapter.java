
package com.example.gittest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {

    private List<DailyStatistics> days;
    private int selectedPosition = 0;
    private OnDayClickListener listener;

    public interface OnDayClickListener {
        void onDayClick(DailyStatistics day);
    }

    public DayAdapter(List<DailyStatistics> days, OnDayClickListener listener) {
        this.days = days;
        this.listener = listener;
    }

    // Tworzenie pojedynczego elementu listy
    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day, parent, false);

        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DayViewHolder holder, int position) {

        DailyStatistics day = days.get(position);

        holder.txtDay.setText(day.getDate());

        holder.txtDay.setBackgroundColor(
                position == selectedPosition
                        ? 0xFFD0E8D0
                        : 0x00000000
        );

        holder.itemView.setOnClickListener(v -> {

            int previousPosition = selectedPosition;

            int newPosition = holder.getAdapterPosition();

            if (newPosition == RecyclerView.NO_POSITION) {
                return;
            }

            selectedPosition = newPosition;

            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onDayClick(days.get(selectedPosition));
            }
        });
    }
    @Override
    public int getItemCount() {
        return days.size();
    }
    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView txtDay;
        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDay = itemView.findViewById(R.id.txtDay);
        }
    }
}
