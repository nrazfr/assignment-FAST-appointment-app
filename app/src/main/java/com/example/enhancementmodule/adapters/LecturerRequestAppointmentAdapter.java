package com.example.enhancementmodule.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.activities.AppointmentsActivity;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class LecturerRequestAppointmentAdapter extends RecyclerView.Adapter<LecturerRequestAppointmentAdapter.ViewHolder> {

    private List<AppointmentData> dataList;
    private Context context;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    public LecturerRequestAppointmentAdapter(Context context, List<AppointmentData> dataList, FirebaseFirestore db) {
        this.context = context;
        this.dataList = dataList;
        this.db = db;
        this.preferenceManager = new PreferenceManager(context);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.lecturer_request_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentData data = dataList.get(position);
        holder.timeSlot.setText(data.getTime());
        holder.studentName.setText(data.getStudentName());

        holder.acceptButton.setOnClickListener(v -> {
            int a = holder.getAdapterPosition();
            AppointmentData selectedAppointment = dataList.get(a);
            String id = selectedAppointment.getDocumentId();
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Confirm appointment");
            builder.setMessage("Accept this request?");
            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    confirmAppointment(id);
                    notifyDataSetChanged();
                }
            });
            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            AlertDialog dialog = builder.create();
            dialog.show();
        });

        holder.rejectButton.setOnClickListener(v -> {
            int b = holder.getAdapterPosition();
            AppointmentData selectedAppointment = dataList.get(b);
            String id = selectedAppointment.getDocumentId();
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Reject appointment");
            builder.setMessage("Reject this request?");
            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    rejectAppointment(id);
                    notifyDataSetChanged();
                }
            });
            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            AlertDialog dialog = builder.create();
            dialog.show();
        });
    }

    private void removeItem(int position) {
        dataList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount());
    }


    @Override
    public int getItemCount() {
        return dataList.size();
    }

    private void moveAppointment(AppointmentData data, boolean accepted, int position) {
        if (accepted) {
            db.collection("Request_appointments").add(data)
                    .addOnSuccessListener(documentReference -> {
                        db.collection("Request_appointments")
                                .document(data.getDocumentId())
                                .delete()
                                .addOnSuccessListener(aVoid -> removeItem(position))
                                .addOnFailureListener(e -> notifyItemChanged(position));
                    })
                    .addOnFailureListener(e -> notifyItemChanged(position));
        } else {
            db.collection("Request_appointments")
                    .document(data.getDocumentId())
                    .delete()
                    .addOnSuccessListener(aVoid -> removeItem(position))
                    .addOnFailureListener(e -> removeItem(position));
        }
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView lectureName,timeSlot,studentName; // TextView for the time slot
        Button acceptButton, rejectButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            timeSlot = itemView.findViewById(R.id.timeSlot_status);
            lectureName = itemView.findViewById(R.id.lecName_stuts);
            studentName = itemView.findViewById(R.id.studentName);
            acceptButton = itemView.findViewById(R.id.acceptButton);
            rejectButton = itemView.findViewById(R.id.rejectButton);
        }
    }

    private void confirmAppointment(String appointmentID) {
        // Get the student's ID and name from preferenceManager
        String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);

        // Update the appointment document with student information
        db.collection("Request_appointments")
                .document(appointmentID)
                .update("available", 0,   // Set available to 0
                        "lecturerId", lecturerId)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(context, "Successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(context, AppointmentsActivity.class);
                        context.startActivity(intent);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void rejectAppointment(String appointmentID){
        // Get the student's ID and name from preferenceManager
        String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);

        // Update the appointment document with student information
        db.collection("Request_appointments")
                .document(appointmentID)
                .update("available", 3,   // Set available to 0
                        "lecturerId", lecturerId)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(context, "Successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(context, AppointmentsActivity.class);
                        context.startActivity(intent);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}