package com.example.studentmanager.model;

import com.example.studentmanager.R;
import java.io.Serializable;

public class Student implements Serializable {
    private int id;
    private String studentId;
    private String name;
    private String dob;
    private String studentClass;
    private double gpa;

    public Student() {
    }

    public Student(int id, String studentId, String name, String dob, String studentClass, double gpa) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.dob = dob;
        this.studentClass = studentClass;
        this.gpa = gpa;
    }

    public Student(String studentId, String name, String dob, String studentClass, double gpa) {
        this.studentId = studentId;
        this.name = name;
        this.dob = dob;
        this.studentClass = studentClass;
        this.gpa = gpa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getStudentClass() {
        return studentClass;
    }

    public void setStudentClass(String studentClass) {
        this.studentClass = studentClass;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public String getRank() {
        if (gpa >= 9.0) {
            return "Xuất sắc";
        } else if (gpa >= 8.0) {
            return "Giỏi";
        } else if (gpa >= 6.5) {
            return "Khá";
        } else if (gpa >= 5.0) {
            return "Trung bình";
        } else {
            return "Yếu";
        }
    }

    public int getRankColorResId() {
        if (gpa >= 9.0) {
            return R.color.grade_excellent;
        } else if (gpa >= 8.0) {
            return R.color.grade_good;
        } else if (gpa >= 6.5) {
            return R.color.grade_fair;
        } else if (gpa >= 5.0) {
            return R.color.grade_average;
        } else {
            return R.color.grade_poor;
        }
    }
}
