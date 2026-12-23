package com.example.enhancementmodule.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.adapters.LecturerRequestAppointmentAdapter;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class LecturerRequestAppointmentActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private LecturerRequestAppointmentAdapter adapter;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lecturer_request_appointment);

        preferenceManager = new PreferenceManager(getApplicationContext());
        recyclerView = findViewById(R.id.lecturer_request_appointment_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();

        loadRequestAppointments();
    }

    private void loadRequestAppointments() {
        String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);

            db.collection("Request_appointments")
                    .whereEqualTo("available", 2)
                    .whereEqualTo("lecturerId", lecturerId)
                    .orderBy("time")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            List<AppointmentData> appointmentDataList = new ArrayList<>();
                            for (QueryDocumentSnapshot documentSnapshot : querySnapshot) {
                                AppointmentData appointmentData = documentSnapshot.toObject(AppointmentData.class);
                                appointmentData.setDocumentId(documentSnapshot.getId());
                                appointmentDataList.add(appointmentData);
                            }
                            adapter = new LecturerRequestAppointmentAdapter(this, appointmentDataList, db);
                            recyclerView.setAdapter(adapter);
                        } else {
                            Toast.makeText(this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
                        }
                    });
    }
}