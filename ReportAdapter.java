package com.example.attendancemanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {

    private final List<ClassReportItem> list;

    public ReportAdapter(List<ClassReportItem> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.b9_item_report_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ClassReportItem item = list.get(position);
        holder.tvRoll.setText(item.getRollNo());
        holder.tvName.setText(item.getName());
        holder.tvPresent.setText(String.valueOf(item.getPresentDays()));
        holder.tvAbsent.setText(String.valueOf(item.getAbsentDays()));
        holder.tvPercentage.setText(String.format(Locale.getDefault(), "%.2f%%", item.getPercentage()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvRoll, tvName, tvPresent, tvAbsent, tvPercentage;
        VH(@NonNull View itemView) {
            super(itemView);
            tvRoll = itemView.findViewById(R.id.tv_roll);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPresent = itemView.findViewById(R.id.tv_present);
            tvAbsent = itemView.findViewById(R.id.tv_absent);
            tvPercentage = itemView.findViewById(R.id.tv_percentage);
        }
    }
}
