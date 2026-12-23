package com.example.enhancementmodule.adapters;

import android.app.Activity;
import android.app.AlertDialog;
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

import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.activities.AppointmentsActivity;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class makeAppointmentAdapter extends RecyclerView.Adapter<makeAppointmentAdapter.ViewHolder> {
    private List<AppointmentData> dataList;
    private Activity context;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    public makeAppointmentAdapter(Activity context, List<AppointmentData> dataList, FirebaseFirestore firestore) {
        this.context = context;
        this.dataList = dataList;
        this.db = firestore;

        // Initialize PreferenceManager
        this.preferenceManager = new PreferenceManager(context);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.make_appointment_item, parent, false);
       return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentData data = dataList.get(position);
        holder.lectureName.setText(data.getLecturerName());
        holder.timeSlot.setText(data.getTime());

        holder.bookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int position = holder.getAdapterPosition();
                AppointmentData selectedAppointment = dataList.get(position);
                if (selectedAppointment.getAvailable() == 1) {
                    String id = selectedAppointment.getDocumentId();
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle("Confirm appointment");
                    builder.setMessage("Are you sure you want to book this appointment?");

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
                }
                else {
                    Toast.makeText(context, "This time has been scheduled please choose another one.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }



    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView lectureName, timeSlot;
        Button bookButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            lectureName = itemView.findViewById(R.id.lecName_stuts);
            timeSlot = itemView.findViewById(R.id.timeSlot_status);
            bookButton = itemView.findViewById(R.id.bookButton);
        }
    }


    /*private void confirmAppointment(String appointmentID){
        db.collection("Request_appointments")
                .document(appointmentID)
                .update("available",0)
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
    }*/

    private void confirmAppointment(String appointmentID) {
        // Get the student's ID and name from preferenceManager
        String studentId = preferenceManager.getString(Constants.KEY_USER_ID);
        String studentName = preferenceManager.getString(Constants.KEY_NAME);

        // Update the appointment document with student information
        db.collection("Request_appointments")
                .document(appointmentID)
                .update("available", 0,   // Set available to 0
                        "studentId", studentId,
                        "studentName", studentName)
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