package com.example.enhancementmodule.Useless;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.adapters.makeAppointmentAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class makeAppointmentActivity extends AppCompatActivity {

    // Assign variables
    List<AppointmentData> dataList = new ArrayList<>();
    LinearLayoutManager linearLayoutManager;
    FirebaseFirestore db;
    makeAppointmentAdapter adapter;
    RecyclerView appointView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_make_appointment_list);
        db = FirebaseFirestore.getInstance();
        appointView = findViewById(R.id.make_appointmentList);

        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        appointView.setItemAnimator(itemAnimator);

        linearLayoutManager = new LinearLayoutManager(makeAppointmentActivity.this);
        adapter = new makeAppointmentAdapter(makeAppointmentActivity.this, dataList, db);

        appointView.setLayoutManager(linearLayoutManager);
        appointView.setAdapter(adapter);

        String lecture = getIntent().getStringExtra("lecture");

        db.collection("Request_appointments")
                .whereEqualTo("lecture",lecture)
                .whereEqualTo("available", 1)
                .orderBy("time")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            dataList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                AppointmentData data = document.toObject(AppointmentData.class);
                                dataList.add(data);
                            }
                            adapter.notifyDataSetChanged();
                            if (dataList.isEmpty()) {
                                Toast.makeText(makeAppointmentActivity.this, "List is empty!", Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            Toast.makeText(makeAppointmentActivity.this, "Error getting documents", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        db.collection("Request_appointments")
                .whereEqualTo("lecture",lecture)
                .whereEqualTo("available", 1)
                .orderBy("time")
                .addSnapshotListener(this, (queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(makeAppointmentActivity.this, "Error listening for data changes"+ e.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (queryDocumentSnapshots != null) {
                        dataList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            AppointmentData data = document.toObject(AppointmentData.class);
                            dataList.add(data);
                        }
                        adapter.notifyDataSetChanged();
                        if (dataList.isEmpty()) {
                            Toast.makeText(makeAppointmentActivity.this, "List is empty!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}