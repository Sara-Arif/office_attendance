package com.example.verify;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AllStaffAttendanceAdapter extends RecyclerView.Adapter<AllStaffAttendanceAdapter.ViewHolder> {

    private final List<StaffAttendanceModel> attendanceList;

    public AllStaffAttendanceAdapter(List<StaffAttendanceModel> attendanceList) {
        this.attendanceList = attendanceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_all_staff_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StaffAttendanceModel model = attendanceList.get(position);

        // Bind all fields including StaffId
        holder.tvStaffId.setText(String.valueOf(model.getStaffId()));
        holder.tvStaffName.setText(model.getStaffName());
        holder.tvDate.setText(model.getDate());
        holder.tvPunchIn.setText(model.getPunchInTime());
        holder.tvPunchOut.setText(model.getPunchOutTime());
        holder.tvLate.setText(model.getLateDurationFormatted());
        holder.tvStatus.setText(model.getStatus());
        holder.tvCompany.setText(model.getCompanyName());
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    // Single ViewHolder with all fields
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStaffId, tvStaffName, tvDate, tvPunchIn, tvPunchOut, tvLate, tvStatus, tvCompany;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStaffId = itemView.findViewById(R.id.tvStaffId);
            tvStaffName = itemView.findViewById(R.id.tvStaffName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvPunchIn = itemView.findViewById(R.id.tvPunchIn);
            tvPunchOut = itemView.findViewById(R.id.tvPunchOut);
            tvLate = itemView.findViewById(R.id.tvLate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCompany = itemView.findViewById(R.id.tvCompany);
        }
    }
}
