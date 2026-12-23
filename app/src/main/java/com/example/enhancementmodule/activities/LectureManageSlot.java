package com.example.enhancementmodule.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.adapters.LectureManageSlotAdapter;
import com.example.enhancementmodule.adapters.requestAppointmentAdapter;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.example.enhancementmodule.utilities.Constants;
import com.example.enhancementmodule.utilities.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LectureManageSlot extends AppCompatActivity {
    private PreferenceManager preferenceManager;
    List<AppointmentData> dataList = new ArrayList<>();
    LinearLayoutManager linearLayoutManager;
    FirebaseFirestore db;
    LectureManageSlotAdapter adapter;
    RecyclerView appointView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecture_manage_slot);
        preferenceManager = new PreferenceManager(getApplicationContext());
        db = FirebaseFirestore.getInstance();
        appointView = findViewById(R.id.manageList);

        linearLayoutManager = new LinearLayoutManager(LectureManageSlot.this);
        adapter = new LectureManageSlotAdapter(LectureManageSlot.this, dataList, db);

        appointView.setLayoutManager(linearLayoutManager);
        appointView.setAdapter(adapter);

        String lecturerId = preferenceManager.getString(Constants.KEY_USER_ID);

        fetchLecturerAppointments(lecturerId);

    }

    private void fetchLecturerAppointments(String lecturerId) {

        db.collection("Request_appointments")
                .whereIn("available", Arrays.asList(0, 1))
                .whereEqualTo("lecturerId",lecturerId)
                .orderBy("time")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(LectureManageSlot.this, "Error listening for data changes", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(LectureManageSlot.this, "List is empty!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}