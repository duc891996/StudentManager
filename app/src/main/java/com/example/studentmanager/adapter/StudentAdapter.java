package com.example.studentmanager.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanager.R;
import com.example.studentmanager.model.Student;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onItemClick(Student student);
        void onEditClick(Student student);
        void onDeleteClick(Student student);
    }

    private final Context context;
    private List<Student> studentList;
    private final OnStudentActionListener listener;

    public StudentAdapter(Context context, List<Student> studentList, OnStudentActionListener listener) {
        this.context = context;
        this.studentList = studentList != null ? studentList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Student> newList) {
        this.studentList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvStudentName;
        private final TextView tvStudentRank;
        private final TextView tvStudentId;
        private final TextView tvStudentClass;
        private final TextView tvStudentDob;
        private final TextView tvStudentGpa;
        private final MaterialButton btnEditStudent;
        private final MaterialButton btnDeleteStudent;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentRank = itemView.findViewById(R.id.tvStudentRank);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            tvStudentClass = itemView.findViewById(R.id.tvStudentClass);
            tvStudentDob = itemView.findViewById(R.id.tvStudentDob);
            tvStudentGpa = itemView.findViewById(R.id.tvStudentGpa);
            btnEditStudent = itemView.findViewById(R.id.btnEditStudent);
            btnDeleteStudent = itemView.findViewById(R.id.btnDeleteStudent);
        }

        public void bind(final Student student) {
            tvStudentName.setText(student.getName());
            tvStudentId.setText("Mã SV: " + student.getStudentId());
            tvStudentClass.setText("Lớp: " + student.getStudentClass());
            tvStudentDob.setText("Ngày sinh: " + student.getDob());
            tvStudentGpa.setText("Điểm TB: " + String.format(Locale.getDefault(), "%.1f", student.getGpa()));
            
            tvStudentRank.setText(student.getRank());
            int colorRes = student.getRankColorResId();
            int color = ContextCompat.getColor(context, colorRes);
            ViewCompat.setBackgroundTintList(tvStudentRank, ColorStateList.valueOf(color));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(student);
                }
            });

            btnEditStudent.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(student);
                }
            });

            btnDeleteStudent.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(student);
                }
            });
        }
    }
}
