package com.example.enhancementmodule.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.R;
import com.example.enhancementmodule.adapters.requestAppointmentAdapter;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AppointmentsActivity extends AppCompatActivity {

    private PreferenceManager preferenceManager;
    private List<AppointmentData> dataList = new ArrayList<>();
    private LinearLayoutManager linearLayoutManager;
    private FirebaseFirestore db;
    private requestAppointmentAdapter adapter;
    private RecyclerView appointView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_appointments);
        preferenceManager = new PreferenceManager(getApplicationContext());
        db = FirebaseFirestore.getInstance();
        appointView = findViewById(R.id.manageList);

        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        appointView.setItemAnimator(itemAnimator);

        linearLayoutManager = new LinearLayoutManager(AppointmentsActivity.this);
        adapter = new requestAppointmentAdapter(AppointmentsActivity.this, dataList, db);

        appointView.setLayoutManager(linearLayoutManager);
        appointView.setAdapter(adapter);

        // Declare KEY_USER_ID = studentId and KEY_ROLE
        String userRole = preferenceManager.getString(Constants.KEY_ROLE);

        // Fetch appointments based on user role
        if ("student".equals(userRole)) {
            String studentId = preferenceManager.getString(Constants.KEY_USER_ID);
            // Fetch upcoming appointments for students
            fetchStudentAppointments(studentId);
        } else if ("lecturer".equals(userRole)) {
            String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);
            // Fetch appointments for lecturers
            fetchLecturerAppointments(lecturerId);
        }

        // You can add more conditions for other roles if needed
    }

    private void fetchStudentAppointments(String studentId) {
        // Fetch upcoming appointments for students
        db.collection("Request_appointments")
                .whereEqualTo("available", 0)
                .whereEqualTo("studentId", studentId)
                .orderBy("time")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    handleSnapshot(queryDocumentSnapshots, e);
                });
    }

    private void fetchLecturerAppointments(String lecturerId) {
        // Fetch appointments for lecturers
        // Implement the logic to fetch appointments for lecturers based on their ID or other criteria
        // You can add your logic here
        db.collection("Request_appointments")
                .whereEqualTo("available", 0)
                .whereEqualTo("lecturerId", lecturerId)
                .orderBy("time")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    handleSnapshot(queryDocumentSnapshots, e);
                });
    }

    private void handleSnapshot(QuerySnapshot queryDocumentSnapshots, Exception e) {
        if (e != null) {
            Toast.makeText(AppointmentsActivity.this, "Error listening for data changes", Toast.LENGTH_SHORT).show();
            return;
        }

        dataList.clear(); // Clear existing data before adding
        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
            AppointmentData data = document.toObject(AppointmentData.class);
            data.setDocumentId(document.getId()); // Set the document ID
            dataList.add(data);
        }
        adapter.notifyDataSetChanged();

        if (dataList.isEmpty()) {
            Toast.makeText(AppointmentsActivity.this, "List is empty!", Toast.LENGTH_SHORT).show();
        }
    }
}
