package com.example.blooddonerfinderapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.models.Donor;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    public interface OnDonorClickListener {
        void onDonorClick(Donor donor);
        void onCallClick(Donor donor);
    }

    private Context context;
    private List<Donor> donorList;
    private OnDonorClickListener listener;

    public DonorAdapter(Context context, List<Donor> donorList, OnDonorClickListener listener) {
        this.context = context;
        this.donorList = donorList != null ? donorList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Donor> newDonors) {
        this.donorList = newDonors != null ? newDonors : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_donor_card, parent, false);
        return new DonorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Donor donor = donorList.get(position);
        holder.tvBloodGroup.setText(donor.getBloodGroup());
        holder.tvName.setText(donor.getName());
        holder.tvCity.setText("City: " + donor.getCity());
        holder.tvAge.setText("Age: " + donor.getAge());
        
        String avail = donor.getAvailability();
        holder.tvAvailability.setText(avail);
        if ("Available".equalsIgnoreCase(avail)) {
            holder.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.status_available));
        } else {
            holder.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.status_unavailable));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDonorClick(donor);
        });

        holder.btnCall.setOnClickListener(v -> {
            if (listener != null) listener.onCallClick(donor);
        });
    }

    @Override
    public int getItemCount() {
        return donorList.size();
    }

    static class DonorViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodGroup, tvName, tvCity, tvAge, tvAvailability;
        MaterialButton btnCall;

        public DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBloodGroup = itemView.findViewById(R.id.tv_blood_group);
            tvName = itemView.findViewById(R.id.tv_donor_name);
            tvCity = itemView.findViewById(R.id.tv_donor_city);
            tvAge = itemView.findViewById(R.id.tv_donor_age);
            tvAvailability = itemView.findViewById(R.id.tv_donor_availability);
            btnCall = itemView.findViewById(R.id.btn_call_donor);
        }
    }
}