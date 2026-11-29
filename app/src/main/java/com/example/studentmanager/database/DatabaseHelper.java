package com.example.studentmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentmanager.model.Student;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_manager.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_STUDENTS = "students";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_STUDENT_ID = "student_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DOB = "dob";
    public static final String COLUMN_CLASS = "class_name";
    public static final String COLUMN_GPA = "gpa";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_STUDENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_STUDENT_ID + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_DOB + " TEXT, " +
                    COLUMN_CLASS + " TEXT, " +
                    COLUMN_GPA + " REAL" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }

    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, student.getStudentId());
        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_DOB, student.getDob());
        values.put(COLUMN_CLASS, student.getStudentClass());
        values.put(COLUMN_GPA, student.getGpa());

        long result = db.insert(TABLE_STUDENTS, null, values);
        db.close();
        return result;
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STUDENT_ID, student.getStudentId());
        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_DOB, student.getDob());
        values.put(COLUMN_CLASS, student.getStudentClass());
        values.put(COLUMN_GPA, student.getGpa());

        int rows = db.update(TABLE_STUDENTS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())});
        db.close();
        return rows;
    }

    public int deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_STUDENTS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENTS, null, null);
        db.close();
    }

    public Student getStudentById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Student student = null;
        if (cursor != null && cursor.moveToFirst()) {
            student = cursorToStudent(cursor);
            cursor.close();
        }
        db.close();
        return student;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, null, null, null, null, COLUMN_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursorToStudent(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<Student> searchAndFilterStudents(String keyword, String className) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selection = new StringBuilder();
        List<String> selectionArgs = new ArrayList<>();

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasClassFilter = className != null && !className.trim().isEmpty() && !className.equalsIgnoreCase("Tất cả các lớp");

        if (hasKeyword) {
            selection.append("(").append(COLUMN_STUDENT_ID).append(" LIKE ? OR ").append(COLUMN_NAME).append(" LIKE ?)");
            String queryArg = "%" + keyword.trim() + "%";
            selectionArgs.add(queryArg);
            selectionArgs.add(queryArg);
        }

        if (hasClassFilter) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }
            selection.append(COLUMN_CLASS).append(" = ?");
            selectionArgs.add(className.trim());
        }

        String selStr = selection.length() > 0 ? selection.toString() : null;
        String[] selArgs = selectionArgs.isEmpty() ? null : selectionArgs.toArray(new String[0]);

        Cursor cursor = db.query(TABLE_STUDENTS, null, selStr, selArgs, null, null, COLUMN_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursorToStudent(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<String> getAllClasses() {
        List<String> classList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(true, TABLE_STUDENTS, new String[]{COLUMN_CLASS},
                null, null, null, null, COLUMN_CLASS + " ASC", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int colIndex = cursor.getColumnIndex(COLUMN_CLASS);
                if (colIndex != -1) {
                    String className = cursor.getString(colIndex);
                    if (className != null && !className.trim().isEmpty()) {
                        classList.add(className);
                    }
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return classList;
    }

    public boolean isStudentIdExists(String studentId, int excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_STUDENT_ID + " = ? AND " + COLUMN_ID + " != ?";
        String[] selectionArgs = new String[]{studentId, String.valueOf(excludeId)};

        Cursor cursor = db.query(TABLE_STUDENTS, new String[]{COLUMN_ID}, selection, selectionArgs, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return exists;
    }

    public void addSampleDataIfEmpty() {
        if (getStudentCount() == 0) {
            addStudent(new Student("SV001", "Nguyễn Văn An", "15/03/2002", "CNTT K64", 9.2));
            addStudent(new Student("SV002", "Trần Thị Bình", "20/07/2002", "CNTT K64", 8.4));
            addStudent(new Student("SV003", "Lê Hoàng Cường", "10/11/2001", "KTPM K65", 7.6));
            addStudent(new Student("SV004", "Phạm Minh Dung", "05/01/2003", "KTPM K65", 6.8));
            addStudent(new Student("SV005", "Vũ Anh Đức", "12/09/2002", "HTTT K64", 4.5));
            addStudent(new Student("SV006", "Đỗ Mai Hương", "18/04/2002", "HTTT K64", 8.8));
        }
    }

    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    private Student cursorToStudent(Cursor cursor) {
        int idIndex = cursor.getColumnIndex(COLUMN_ID);
        int studentIdIndex = cursor.getColumnIndex(COLUMN_STUDENT_ID);
        int nameIndex = cursor.getColumnIndex(COLUMN_NAME);
        int dobIndex = cursor.getColumnIndex(COLUMN_DOB);
        int classIndex = cursor.getColumnIndex(COLUMN_CLASS);
        int gpaIndex = cursor.getColumnIndex(COLUMN_GPA);

        int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
        String studentId = studentIdIndex != -1 ? cursor.getString(studentIdIndex) : "";
        String name = nameIndex != -1 ? cursor.getString(nameIndex) : "";
        String dob = dobIndex != -1 ? cursor.getString(dobIndex) : "";
        String studentClass = classIndex != -1 ? cursor.getString(classIndex) : "";
        double gpa = gpaIndex != -1 ? cursor.getDouble(gpaIndex) : 0.0;

        return new Student(id, studentId, name, dob, studentClass, gpa);
    }
}
