package com.example.verify;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<Attendance> attendanceList;

    public AttendanceAdapter(List<Attendance> attendanceList) {
        this.attendanceList = attendanceList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvPunchIn, tvPunchOut, tvLate, tvStatus;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvPunchIn = itemView.findViewById(R.id.tvPunchIn);
            tvPunchOut = itemView.findViewById(R.id.tvPunchOut);
            tvLate = itemView.findViewById(R.id.tvLate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }

    @Override
    public AttendanceAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.attendance_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Attendance att = attendanceList.get(position);

        holder.tvDate.setText(att.getDate());

        // Punch In
        if (att.getPunchIn() == null || att.getPunchIn().trim().isEmpty() || att.getPunchIn().equals("null")) {
            holder.tvPunchIn.setText("A");
            holder.tvPunchIn.setTextColor(Color.RED);
        } else {
            holder.tvPunchIn.setText(att.getPunchIn());
            holder.tvPunchIn.setTextColor(Color.parseColor("#4CAF50"));
        }

        // Punch Out
        if (att.getPunchOut() == null || att.getPunchOut().trim().isEmpty() || att.getPunchOut().equals("null")) {
            holder.tvPunchOut.setText("A");
            holder.tvPunchOut.setTextColor(Color.RED);
        } else {
            holder.tvPunchOut.setText(att.getPunchOut());
            holder.tvPunchOut.setTextColor(Color.parseColor("#F44336"));
        }

        // Late
        holder.tvLate.setText(att.getLate() == null || att.getLate().isEmpty() ? "-" : att.getLate());

        // Status
        if (att.getStatus() != null) {
            holder.tvStatus.setText(att.getStatus());
            if (att.getStatus().equalsIgnoreCase("Absent")) {
                holder.tvStatus.setTextColor(Color.RED);
            } else {
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            }
        } else {
            holder.tvStatus.setText("-");
        }
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }
}
