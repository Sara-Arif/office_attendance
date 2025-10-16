package com.example.verify;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.ViewHolder> {

    private List<Staff> staffList;
    private Activity activity;  // Needed for starting activity from adapter
    private UrlSettings urlSettings;

    public StaffAdapter(Activity activity, List<Staff> staffList) {
        this.activity = activity;
        this.staffList = staffList;
        this.urlSettings = UrlSettings.getInstance(activity);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStaffId,tvStaffName, tvStaffEmail, tvStaffMobile, tvStaffAddress, tvStaffDOB, tvStaffGender;
        ImageView imgStaffPhoto;
        ImageButton btnEditStaff;
        Button btnShowAttendance;

        public ViewHolder(View view) {
            super(view);
            tvStaffId = view.findViewById(R.id.tvStaffId);   // <-- Add this

            tvStaffName = view.findViewById(R.id.tvStaffName);
            tvStaffEmail = view.findViewById(R.id.tvStaffEmail);
            tvStaffMobile = view.findViewById(R.id.tvStaffMobile);
            tvStaffAddress = view.findViewById(R.id.tvStaffAddress);
            tvStaffDOB = view.findViewById(R.id.tvStaffDOB);
            tvStaffGender = view.findViewById(R.id.tvStaffGender);
            imgStaffPhoto = view.findViewById(R.id.imgStaffPhoto);
            btnEditStaff = view.findViewById(R.id.btnEditStaff);
            btnShowAttendance = view.findViewById(R.id.btnShowAttendance);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.staff_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Staff staff = staffList.get(position);
        holder.tvStaffId.setText("Staff ID: " + staff.getStaffId());


        holder.tvStaffName.setText(staff.getName());
        holder.tvStaffEmail.setText(staff.getEmail());
        holder.tvStaffMobile.setText(staff.getMobile());
        holder.tvStaffAddress.setText(staff.getAddress());
        holder.tvStaffDOB.setText(staff.getDob());
        holder.tvStaffGender.setText(staff.getGender());

        String imageUrl = urlSettings.getStaffImageUrl(staff.getImagePath());
        Glide.with(holder.imgStaffPhoto.getContext())
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .signature(new ObjectKey(String.valueOf(System.currentTimeMillis())))
                .into(holder.imgStaffPhoto);

        holder.btnEditStaff.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, EditStaffActivity.class);
            intent.putExtra("staffId", staff.getStaffId());
            intent.putExtra("name", staff.getName());
            intent.putExtra("email", staff.getEmail());
            intent.putExtra("mobile", staff.getMobile());
            intent.putExtra("address", staff.getAddress());
            intent.putExtra("dob", staff.getDob());
            intent.putExtra("gender", staff.getGender());
            intent.putExtra("companyId", staff.getCompanyId());
            intent.putExtra("imagePath", staff.getImagePath());

            if (context instanceof StaffRegisterActivity) {
                ((StaffRegisterActivity) context).startActivityForResult(intent, 101);
            }
        });

        holder.btnShowAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(activity, AttendanceHistoryActivityyy.class);
            intent.putExtra("staffId", staff.getStaffId());
            activity.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return staffList.size();
    }
}
