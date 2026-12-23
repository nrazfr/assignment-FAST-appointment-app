package com.example.enhancementmodule.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class studentStatusAdapter extends RecyclerView.Adapter<studentStatusAdapter.ViewHolder> {

    private List<AppointmentData> dataList;
    private Context context;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    public studentStatusAdapter(Context context, List<AppointmentData> dataList, FirebaseFirestore db) {
        this.context = context;
        this.dataList = dataList;
        this.db = db;
        this.preferenceManager = new PreferenceManager(context);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public studentStatusAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.status_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentData data = dataList.get(position);
        holder.timeSlot.setText(data.getTime());
        holder.lectureName.setText(data.getLecturerName());
        if(data.getAvailable()==2) {
            holder.status.setText("Pending");
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFFE0"));
        }else if(data.getAvailable()==3){
            holder.status.setText("Rejected");
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFCCCC"));
        }
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView lectureName,timeSlot,studentName,status;
        CardView cardView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            lectureName = itemView.findViewById(R.id.lecName_stuts);
            timeSlot = itemView.findViewById(R.id.timeSlot_status);
            status = itemView.findViewById(R.id.status_text_view);
            cardView = itemView.findViewById(R.id.status_card);
        }
    }
}
