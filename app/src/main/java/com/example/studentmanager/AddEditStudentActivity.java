package com.example.studentmanager;

import android.app.DatePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.example.studentmanager.database.DatabaseHelper;
import com.example.studentmanager.model.Student;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class AddEditStudentActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT = "extra_student";

    private MaterialToolbar toolbar;
    private TextInputLayout tilStudentId, tilFullName, tilDob, tilClass, tilGpa;
    private TextInputEditText etStudentId, etFullName, etDob, etClass, etGpa;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private Student currentStudent = null;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        dbHelper = new DatabaseHelper(this);

        initViews();
        checkIntentData();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarAddEdit);
        tilStudentId = findViewById(R.id.tilStudentId);
        tilFullName = findViewById(R.id.tilFullName);
        tilDob = findViewById(R.id.tilDob);
        tilClass = findViewById(R.id.tilClass);
        tilGpa = findViewById(R.id.tilGpa);

        etStudentId = findViewById(R.id.etStudentId);
        etFullName = findViewById(R.id.etFullName);
        etDob = findViewById(R.id.etDob);
        etClass = findViewById(R.id.etClass);
        etGpa = findViewById(R.id.etGpa);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void checkIntentData() {
        if (getIntent().hasExtra(EXTRA_STUDENT)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                currentStudent = IntentCompat.getSerializableExtra(getIntent(), EXTRA_STUDENT, Student.class);
            } else {
                currentStudent = (Student) getIntent().getSerializableExtra(EXTRA_STUDENT);
            }
            if (currentStudent != null) {
                isEditMode = true;
                toolbar.setTitle(R.string.title_edit_student);
                etStudentId.setText(currentStudent.getStudentId());
                etFullName.setText(currentStudent.getName());
                etDob.setText(currentStudent.getDob());
                etClass.setText(currentStudent.getStudentClass());
                etGpa.setText(String.valueOf(currentStudent.getGpa()));
            }
        } else {
            isEditMode = false;
            toolbar.setTitle(R.string.title_add_student);
        }
    }

    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());

        etDob.setOnClickListener(v -> showDatePickerDialog());
        tilDob.setEndIconOnClickListener(v -> showDatePickerDialog());

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int initialYear = calendar.get(Calendar.YEAR) - 20;
        int initialMonth = calendar.get(Calendar.MONTH);
        int initialDay = calendar.get(Calendar.DAY_OF_MONTH);

        Editable dobText = etDob.getText();
        if (dobText != null && !dobText.toString().isEmpty()) {
            try {
                String[] parts = dobText.toString().split("/");
                if (parts.length == 3) {
                    initialDay = Integer.parseInt(parts[0]);
                    initialMonth = Integer.parseInt(parts[1]) - 1;
                    initialYear = Integer.parseInt(parts[2]);
                }
            } catch (Exception ignored) {
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(java.util.Locale.getDefault(),
                            "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    etDob.setText(formattedDate);
                    tilDob.setError(null);
                }, initialYear, initialMonth, initialDay);

        datePickerDialog.show();
    }

    private void saveStudent() {
        clearErrors();

        String studentId = getTextString(etStudentId);
        String fullName = getTextString(etFullName);
        String dob = getTextString(etDob);
        String className = getTextString(etClass);
        String gpaStr = getTextString(etGpa);

        boolean isValid = true;

        if (studentId.isEmpty()) {
            tilStudentId.setError(getString(R.string.err_empty_student_id));
            isValid = false;
        } else {
            int excludeId = isEditMode && currentStudent != null ? currentStudent.getId() : -1;
            if (dbHelper.isStudentIdExists(studentId, excludeId)) {
                tilStudentId.setError(getString(R.string.err_duplicate_student_id));
                isValid = false;
            }
        }

        if (fullName.isEmpty()) {
            tilFullName.setError(getString(R.string.err_empty_name));
            isValid = false;
        }

        if (dob.isEmpty()) {
            tilDob.setError(getString(R.string.err_empty_dob));
            isValid = false;
        }

        if (className.isEmpty()) {
            tilClass.setError(getString(R.string.err_empty_class));
            isValid = false;
        }

        double gpa = 0.0;
        if (gpaStr.isEmpty()) {
            tilGpa.setError(getString(R.string.err_empty_gpa));
            isValid = false;
        } else {
            try {
                gpa = Double.parseDouble(gpaStr);
                if (gpa < 0.0 || gpa > 10.0) {
                    tilGpa.setError(getString(R.string.err_invalid_gpa));
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilGpa.setError(getString(R.string.err_invalid_gpa));
                isValid = false;
            }
        }

        if (!isValid) {
            return;
        }

        if (isEditMode && currentStudent != null) {
            currentStudent.setStudentId(studentId);
            currentStudent.setName(fullName);
            currentStudent.setDob(dob);
            currentStudent.setStudentClass(className);
            currentStudent.setGpa(gpa);

            int result = dbHelper.updateStudent(currentStudent);
            if (result > 0) {
                Toast.makeText(this, R.string.msg_edit_success, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        } else {
            Student newStudent = new Student(studentId, fullName, dob, className, gpa);
            long id = dbHelper.addStudent(newStudent);
            if (id > 0) {
                Toast.makeText(this, R.string.msg_add_success, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Thêm sinh viên thất bại", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getTextString(TextInputEditText editText) {
        return editText != null && editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void clearErrors() {
        tilStudentId.setError(null);
        tilFullName.setError(null);
        tilDob.setError(null);
        tilClass.setError(null);
        tilGpa.setError(null);
    }
}
