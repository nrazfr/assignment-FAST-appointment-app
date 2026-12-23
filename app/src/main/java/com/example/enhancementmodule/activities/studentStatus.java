package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.adapters.requestAppointmentAdapter;
import com.example.enhancementmodule.adapters.studentStatusAdapter;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class studentStatus extends AppCompatActivity {
    private PreferenceManager preferenceManager;
    List<AppointmentData> dataList = new ArrayList<>();
    LinearLayoutManager linearLayoutManager;
    FirebaseFirestore db;
    studentStatusAdapter adapter;
    RecyclerView appointView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_student_status);
        preferenceManager = new PreferenceManager(getApplicationContext());
        db = FirebaseFirestore.getInstance();
        appointView = findViewById(R.id.make_appointmentList);

        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        appointView.setItemAnimator(itemAnimator);

        linearLayoutManager = new LinearLayoutManager(studentStatus.this);
        adapter = new studentStatusAdapter(studentStatus.this, dataList, db);
        appointView.setLayoutManager(linearLayoutManager);
        appointView.setAdapter(adapter);

        String studentId = preferenceManager.getString(Constants.KEY_USER_ID);
        fetchStudentAppointments(studentId);
    }

    private void fetchStudentAppointments(String studentId) {
        // Fetch upcoming appointments for students
        db.collection("Request_appointments")
                .whereIn("available", Arrays.asList(2,3))
                .whereEqualTo("studentId", studentId)
                .orderBy("time")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(studentStatus.this, "Error listening for data changes", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(studentStatus.this, "List is empty!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}