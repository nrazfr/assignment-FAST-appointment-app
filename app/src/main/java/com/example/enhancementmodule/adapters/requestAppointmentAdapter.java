package com.example.enhancementmodule.adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class requestAppointmentAdapter extends RecyclerView.Adapter<requestAppointmentAdapter.ViewHolder> {

    private PreferenceManager preferenceManager;
    private List<AppointmentData> dataList;
    private Activity context;
    private FirebaseFirestore db;
    private String userRole;


    public requestAppointmentAdapter(Activity context, List<AppointmentData> dataList, FirebaseFirestore firestore) {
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

        if (userRole.equals("lecturer")) {
            holder.apptName.setText(data.getStudentName());
        } else if (userRole.equals("student"))
        holder.apptName.setText(data.getLecturerName());

        holder.timeSlot.setText(data.getTime());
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
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Cancel appointment");
            builder.setMessage("Are you sure you want to cancel this appointment?");

            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    deleteAppointmentFromFirestore(id);
                    Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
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

            return true;
        }

        private void deleteAppointmentFromFirestore(String appointmentId) {
            db.collection("Request_appointments")
                    .document(appointmentId)
                    .delete()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (int i = 0; i < dataList.size(); i++) {
                                if (dataList.get(i).getDocumentId().equals(appointmentId)) {
                                    dataList.remove(i);
                                    notifyItemRemoved(i);
                                    break;
                                }
                            }
                            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        }

    }
}