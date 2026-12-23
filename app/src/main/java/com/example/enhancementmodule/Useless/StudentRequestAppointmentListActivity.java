package com.example.enhancementmodule.Useless;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.adapters.requestAppointmentAdapter;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class StudentRequestAppointmentListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private requestAppointmentAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_request_appointment_list);

        recyclerView = findViewById(R.id.student_request_appointment_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();

        loadRequestAppointments();
    }

    private void loadRequestAppointments() {
        db.collection("Request_appointments")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        List<AppointmentData> appointmentDataList = new ArrayList<>();
                        for (QueryDocumentSnapshot documentSnapshot : querySnapshot) {
                            AppointmentData appointmentData = documentSnapshot.toObject(AppointmentData.class);
                            appointmentDataList.add(appointmentData);
                        }
                        adapter = new requestAppointmentAdapter(StudentRequestAppointmentListActivity.this, appointmentDataList, db);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(StudentRequestAppointmentListActivity.this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


}

