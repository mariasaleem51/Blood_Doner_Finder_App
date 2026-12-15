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
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.RequestViewHolder> {

    public interface OnBloodRequestClickListener {
        void onRequestClick(BloodRequest request);
        void onContactClick(BloodRequest request);
    }

    private Context context;
    private List<BloodRequest> requestList;
    private OnBloodRequestClickListener listener;

    public BloodRequestAdapter(Context context, List<BloodRequest> requestList, OnBloodRequestClickListener listener) {
        this.context = context;
        this.requestList = requestList != null ? requestList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<BloodRequest> newRequests) {
        this.requestList = newRequests != null ? newRequests : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_request_card, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        BloodRequest request = requestList.get(position);
        holder.tvBloodGroup.setText(request.getBloodGroup());
        holder.tvPatientName.setText(request.getPatientName());
        holder.tvHospitalCity.setText(request.getHospital() + ", " + request.getCity());
        holder.tvUnits.setText("Units Required: " + request.getUnits());
        holder.tvDescription.setText(request.getDescription());
        
        String status = request.getStatus();
        holder.tvStatus.setText(status);
        if ("FULFILLED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_fulfilled));
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_unavailable));
        } else {
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.primary));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRequestClick(request);
        });

        holder.btnContact.setOnClickListener(v -> {
            if (listener != null) listener.onContactClick(request);
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodGroup, tvPatientName, tvHospitalCity, tvUnits, tvDescription, tvStatus;
        MaterialButton btnContact;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBloodGroup = itemView.findViewById(R.id.tv_req_blood_group);
            tvPatientName = itemView.findViewById(R.id.tv_req_patient_name);
            tvHospitalCity = itemView.findViewById(R.id.tv_req_hospital_city);
            tvUnits = itemView.findViewById(R.id.tv_req_units);
            tvDescription = itemView.findViewById(R.id.tv_req_description);
            tvStatus = itemView.findViewById(R.id.tv_req_status);
            btnContact = itemView.findViewById(R.id.btn_req_contact);
        }
    }
}