package com.example.enhancementmodule.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.enhancementmodule.R;
import com.example.enhancementmodule.adapters.makeAppointmentAdapter;
import com.example.enhancementmodule.firebase.AppointmentData;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class SearchLecturerActivity extends AppCompatActivity {
    private EditText searchEditText;
    private RecyclerView recyclerViewLecturers;
    private FirebaseFirestore db;
    private makeAppointmentAdapter adapter;
    private List<AppointmentData> dataList = new ArrayList<>();

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_lecturer1);

        searchEditText = findViewById(R.id.searchSlots);
        recyclerViewLecturers = findViewById(R.id.recyclerViewLecturers);

        db = FirebaseFirestore.getInstance();


        recyclerViewLecturers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new makeAppointmentAdapter(this, dataList, db);
        recyclerViewLecturers.setAdapter(adapter);

        loadLecturers("");

        searchEditText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (searchEditText.getRight() - searchEditText.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                    String searchText = searchEditText.getText().toString();
                    loadLecturers(searchText);
                    return true;
                }
            }
            return false;
        });

        // Find the button by its ID
        Button requestAnotherTimeButton = findViewById(R.id.btn_request_another_time);

        requestAnotherTimeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to start the requestAppointment activity
                Intent intent = new Intent(SearchLecturerActivity.this, requestAppointment.class);
                // Start the new activity
                startActivity(intent);
            }
        });

    }


    private void loadLecturers(String searchText) {
        db.collection("Request_appointments")
                .whereEqualTo("available", 1)
                .orderBy("time")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        // Handle the error...
                        return;
                    }

                    dataList.clear();
                    for (QueryDocumentSnapshot document : snapshots) {
                        AppointmentData data = document.toObject(AppointmentData.class);
                        if (searchText.isEmpty() || data.getLecturerName().toLowerCase().contains(searchText.toLowerCase())) {
                            dataList.add(data);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }


}
