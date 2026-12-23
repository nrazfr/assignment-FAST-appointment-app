package com.example.enhancementmodule.adapters;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.R;

import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class LectureManageSlotAdapter extends RecyclerView.Adapter<LectureManageSlotAdapter.ViewHolder> {
    private PreferenceManager preferenceManager;
    private List<AppointmentData> dataList;
    private Activity context;
    private FirebaseFirestore db;
    private String userRole;

    public LectureManageSlotAdapter(Activity context, List<AppointmentData> dataList, FirebaseFirestore firestore) {
        this.context = context;
        this.dataList = dataList;
        this.db = firestore;
        this.preferenceManager = new PreferenceManager(context);
        this.userRole = preferenceManager.getString(Constants.KEY_ROLE);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.appointment_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentData data = dataList.get(position);
        holder.timeSlot.setText(data.getTime());
        holder.apptName.setText(data.getStudentName());

    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {
        TextView apptName, timeSlot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            apptName = itemView.findViewById(R.id.appointmentName);
            timeSlot = itemView.findViewById(R.id.timeSlot_status);
            itemView.setOnLongClickListener(this);

        }

        @Override
        public boolean onLongClick(View view) {
            int position = getAdapterPosition();
            AppointmentData selectedAppointment = dataList.get(position);
            String id = selectedAppointment.getDocumentId();
            showTimePickerDialog(id);
            return true;
        }
    }

    private void showTimePickerDialog(String appointmentID) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog datePickerDialog = new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                // After the user has selected the date, show the TimePickerDialog
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                TimePickerDialog timePickerDialog = new TimePickerDialog(context, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        // Do something with the time chosen by the user
                        String dateTime = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", dayOfMonth) + " " + String.format("%02d", hourOfDay) + ":" + String.format("%02d", minute);

                        db.collection("Request_appointments")
                                .document(appointmentID)
                                .update("time", dateTime)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(context, "Successful", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                }, hour, minute, false);
                timePickerDialog.show();
            }
        }, year, month, day);
        datePickerDialog.show();
    }
}
