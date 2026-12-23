package com.example.enhancementmodule.firebase;

public class AppointmentData {

    private String lecturerId;
    private String studentId;
    private String lecturerName;
    private String studentName;
    private String time;
    private String documentId;
    private int available;

    public AppointmentData(String lecturerId, String lecturerName, String time) {
        this.lecturerId = lecturerId;
        this.lecturerName = lecturerName;
        this.time = time;
    }

    public AppointmentData() {
    }

    // Getter and setter methods
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(String lecturerId) {
        this.lecturerId = lecturerId;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }
}
