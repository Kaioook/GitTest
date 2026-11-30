package com.example.gittest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class MeasurementAdapter extends RecyclerView.Adapter<MeasurementAdapter.MeasurementViewHolder> {
    private List<Measurement> measurements = new ArrayList<>();
    public MeasurementAdapter() {

    }
    public void updateData(List<Measurement> newMeasurements) {
        measurements.clear();
        measurements.addAll(newMeasurements);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public MeasurementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_measurement, parent, false);
        return new MeasurementViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull MeasurementViewHolder holder, int position) {
        Measurement measurement = measurements.get(position);
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        String date = formatter.format(new Date((measurement.getTimestamp())));
        holder.txtDate.setText(date);
        holder.txtValue.setText("Wilgotność: " + measurement.getValue() + " %");
    }
    @Override
    public int getItemCount() {
        return measurements.size();
    }
    static class MeasurementViewHolder extends RecyclerView.ViewHolder {
        TextView txtDate;
        TextView txtValue;
        public MeasurementViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtValue = itemView.findViewById(R.id.txtValue);
        }
    }
}
