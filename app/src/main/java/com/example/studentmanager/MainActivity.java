package com.example.studentmanager;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanager.adapter.StudentAdapter;
import com.example.studentmanager.database.DatabaseHelper;
import com.example.studentmanager.model.Student;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements StudentAdapter.OnStudentActionListener {

    private MaterialToolbar toolbar;
    private TextInputEditText etSearch;
    private Spinner spClassFilter;
    private TextView tvTotalCount;
    private RecyclerView rvStudents;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyMessage;
    private MaterialButton btnEmptyAddSample;
    private FloatingActionButton fabAddStudent;

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private List<Student> currentStudentList = new ArrayList<>();
    private List<String> classList = new ArrayList<>();
    private ArrayAdapter<String> classAdapter;

    private String selectedClassFilter = "Tất cả các lớp";
    private String currentSearchQuery = "";

    private ActivityResultLauncher<Intent> addEditStudentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        // Pre-populate sample data if database is empty on first launch
        dbHelper.addSampleDataIfEmpty();

        registerActivityResultLauncher();
        initViews();
        setupRecyclerView();
        setupSearchAndFilter();

        loadClassFilterSpinner();
        loadStudentData();
    }

    private void registerActivityResultLauncher() {
        addEditStudentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadClassFilterSpinner();
                        loadStudentData();
                    }
                }
        );
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etSearch = findViewById(R.id.etSearch);
        spClassFilter = findViewById(R.id.spClassFilter);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        rvStudents = findViewById(R.id.rvStudents);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnEmptyAddSample = findViewById(R.id.btnEmptyAddSample);
        fabAddStudent = findViewById(R.id.fabAddStudent);

        fabAddStudent.setOnClickListener(v -> openAddStudentActivity());

        btnEmptyAddSample.setOnClickListener(v -> {
            dbHelper.addSampleDataIfEmpty();
            loadClassFilterSpinner();
            loadStudentData();
        });
    }

    private void setupRecyclerView() {
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(this, currentStudentList, this);
        rvStudents.setAdapter(adapter);
    }

    private void setupSearchAndFilter() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s != null ? s.toString() : "";
                loadStudentData();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadClassFilterSpinner() {
        classList.clear();
        classList.add(getString(R.string.filter_all_classes));
        List<String> classesFromDb = dbHelper.getAllClasses();
        classList.addAll(classesFromDb);

        if (classAdapter == null) {
            classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spClassFilter.setAdapter(classAdapter);

            spClassFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    selectedClassFilter = classList.get(position);
                    loadStudentData();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } else {
            classAdapter.notifyDataSetChanged();
            // Preserve selection if possible
            int pos = classList.indexOf(selectedClassFilter);
            if (pos >= 0) {
                spClassFilter.setSelection(pos);
            } else {
                spClassFilter.setSelection(0);
                selectedClassFilter = classList.get(0);
            }
        }
    }

    private void loadStudentData() {
        currentStudentList = dbHelper.searchAndFilterStudents(currentSearchQuery, selectedClassFilter);
        adapter.updateList(currentStudentList);

        int count = currentStudentList.size();
        tvTotalCount.setText(getString(R.string.total_students, count));

        if (count == 0) {
            rvStudents.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            if (!currentSearchQuery.isEmpty() || !selectedClassFilter.equals(getString(R.string.filter_all_classes))) {
                tvEmptyMessage.setText(R.string.msg_no_search_result);
                btnEmptyAddSample.setVisibility(View.GONE);
            } else {
                tvEmptyMessage.setText(R.string.msg_empty_list);
                btnEmptyAddSample.setVisibility(View.VISIBLE);
            }
        } else {
            rvStudents.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void openAddStudentActivity() {
        Intent intent = new Intent(this, AddEditStudentActivity.class);
        addEditStudentLauncher.launch(intent);
    }

    @Override
    public void onItemClick(Student student) {
        showStudentDetailDialog(student);
    }

    @Override
    public void onEditClick(Student student) {
        Intent intent = new Intent(this, AddEditStudentActivity.class);
        intent.putExtra(AddEditStudentActivity.EXTRA_STUDENT, student);
        addEditStudentLauncher.launch(intent);
    }

    @Override
    public void onDeleteClick(Student student) {
        String msg = getString(R.string.msg_confirm_delete, student.getName(), student.getStudentId());
        new AlertDialog.Builder(this)
                .setTitle(R.string.title_confirm_delete)
                .setMessage(msg)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    int rows = dbHelper.deleteStudent(student.getId());
                    if (rows > 0) {
                        Toast.makeText(MainActivity.this, R.string.msg_delete_success, Toast.LENGTH_SHORT).show();
                        loadClassFilterSpinner();
                        loadStudentData();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void showStudentDetailDialog(Student student) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_student_detail);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvName = dialog.findViewById(R.id.tvDetailName);
        TextView tvRank = dialog.findViewById(R.id.tvDetailRank);
        TextView tvStudentId = dialog.findViewById(R.id.tvDetailStudentId);
        TextView tvDob = dialog.findViewById(R.id.tvDetailDob);
        TextView tvClass = dialog.findViewById(R.id.tvDetailClass);
        TextView tvGpa = dialog.findViewById(R.id.tvDetailGpa);
        MaterialButton btnClose = dialog.findViewById(R.id.btnDetailClose);
        MaterialButton btnEdit = dialog.findViewById(R.id.btnDetailEdit);

        tvName.setText(student.getName());
        tvStudentId.setText(student.getStudentId());
        tvDob.setText(student.getDob());
        tvClass.setText(student.getStudentClass());
        tvGpa.setText(String.format(Locale.getDefault(), "%.1f", student.getGpa()));

        tvRank.setText(student.getRank());
        int colorRes = student.getRankColorResId();
        int color = ContextCompat.getColor(this, colorRes);
        ViewCompat.setBackgroundTintList(tvRank, ColorStateList.valueOf(color));

        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            onEditClick(student);
        });

        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, R.string.btn_add_sample_data)
                .setIcon(android.R.drawable.ic_menu_add)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 1, R.string.btn_delete_all)
                .setIcon(android.R.drawable.ic_menu_delete)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) {
            dbHelper.addSampleDataIfEmpty();
            loadClassFilterSpinner();
            loadStudentData();
            Toast.makeText(this, "Đã thêm dữ liệu mẫu", Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == 2) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.title_confirm_delete)
                    .setMessage(R.string.msg_confirm_delete_all)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                        dbHelper.deleteAllStudents();
                        loadClassFilterSpinner();
                        loadStudentData();
                        Toast.makeText(MainActivity.this, "Đã xóa toàn bộ dữ liệu", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
