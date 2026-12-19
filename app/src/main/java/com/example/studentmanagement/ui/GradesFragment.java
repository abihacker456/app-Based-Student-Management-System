package com.example.studentmanagement.ui;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Grade;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.AuthManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Shows a student's grades and average, and records new grades. */
public class GradesFragment extends Fragment {

    private static final String ARG_OPEN_FORM = "open_form";

    private SmsRepository repository;
    private AuthManager auth;
    private Spinner studentSpinner;
    private TextView averageValue;
    private TextView letterBadge;
    private TextView gpaValue;
    private TextView gradeCount;
    private LinearLayoutEmpty empty;
    private GradeAdapter adapter;

    private List<Student> studentItems = new ArrayList<>();
    private String selectedStudentId;

    /** Creates the screen, optionally opening the record-grade sheet immediately. */
    public static GradesFragment newInstance(boolean openForm) {
        GradesFragment fragment = new GradesFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_OPEN_FORM, openForm);
        fragment.setArguments(args);
        return fragment;
    }

    /** Small holder for the empty-state views. */
    private static class LinearLayoutEmpty {
        View container;
        TextView title;
        TextView subtitle;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_grades, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = SmsRepository.getInstance(requireContext());
        auth = AuthManager.getInstance(requireContext());

        studentSpinner = view.findViewById(R.id.student_spinner);
        averageValue = view.findViewById(R.id.average_value);
        letterBadge = view.findViewById(R.id.letter_badge);
        gpaValue = view.findViewById(R.id.gpa_value);
        gradeCount = view.findViewById(R.id.grade_count);

        empty = new LinearLayoutEmpty();
        empty.container = view.findViewById(R.id.empty_grades);
        empty.title = view.findViewById(R.id.empty_grades_title);
        empty.subtitle = view.findViewById(R.id.empty_grades_subtitle);

        RecyclerView list = view.findViewById(R.id.grade_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new GradeAdapter(grade -> {
            if (auth.canRecordGrades()) {
                confirmDelete(grade);
            }
        });
        list.setAdapter(adapter);

        studentSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View selected, int position, long id) {
                selectedStudentId = position < studentItems.size()
                        ? studentItems.get(position).getId() : null;
                refreshGrades();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedStudentId = null;
                refreshGrades();
            }
        });

        view.findViewById(R.id.add_grade).setVisibility(
                auth.canRecordGrades() ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.add_grade).setOnClickListener(v -> showRecordDialog());

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_OPEN_FORM) && auth.canRecordGrades()) {
            showRecordDialog();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            refreshStudents();
        }
    }

    private void refreshStudents() {
        List<Student> allStudents = repository.getStudents();
        studentItems = new ArrayList<>();
        if (auth.isStudent()) {
            // A student only sees their own record.
            String linked = auth.getLinkedStudentId();
            for (Student s : allStudents) {
                if (linked != null && s.getId().equals(linked)) {
                    studentItems.add(s);
                }
            }
            studentSpinner.setEnabled(false);
        } else {
            studentItems.addAll(allStudents);
            studentSpinner.setEnabled(true);
        }

        int selection = 0;
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < studentItems.size(); i++) {
            Student s = studentItems.get(i);
            labels.add(s.getId() + " - " + s.getName());
            if (s.getId().equals(selectedStudentId)) {
                selection = i;
            }
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, labels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        studentSpinner.setAdapter(spinnerAdapter);

        if (!studentItems.isEmpty()) {
            studentSpinner.setSelection(selection);
            selectedStudentId = studentItems.get(selection).getId();
        } else {
            selectedStudentId = null;
        }
        refreshGrades();
    }

    private void refreshGrades() {
        if (selectedStudentId == null) {
            adapter.setItems(Collections.emptyList());
            averageValue.setText(R.string.hero_placeholder);
            letterBadge.setText(R.string.hero_placeholder);
            gpaValue.setText("GPA –");
            gradeCount.setText("0");
            if (auth.isStudent()) {
                empty.title.setText(R.string.no_grades_title);
                empty.subtitle.setText(R.string.student_record_missing);
            } else {
                empty.title.setText(R.string.no_students_title);
                empty.subtitle.setText(R.string.add_student_course_first);
            }
            empty.container.setVisibility(View.VISIBLE);
            return;
        }

        List<Grade> grades = repository.getGradesForStudent(selectedStudentId);
        adapter.setItems(grades);
        gradeCount.setText(String.valueOf(grades.size()));

        if (grades.isEmpty()) {
            averageValue.setText(R.string.hero_placeholder);
            letterBadge.setText(R.string.hero_placeholder);
            gpaValue.setText("GPA –");
            empty.title.setText(R.string.no_grades_title);
            empty.subtitle.setText(auth.canRecordGrades()
                    ? R.string.no_grades_subtitle
                    : R.string.grades_readonly);
            empty.container.setVisibility(View.VISIBLE);
        } else {
            double average = repository.getStudentAverage(selectedStudentId);
            averageValue.setText(String.format(Locale.ROOT, "%.1f", average));
            letterBadge.setText(Grade.letterGrade(average));
            gpaValue.setText(String.format(Locale.ROOT, "GPA %.2f",
                    repository.getStudentGpa(selectedStudentId)));
            empty.container.setVisibility(View.GONE);
        }
    }

    private void confirmDelete(Grade grade) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_grade)
                .setMessage(getString(R.string.delete_grade_message, grade.getCourseCode()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try {
                        repository.deleteGrade(grade.getStudentId(), grade.getCourseCode());
                        refreshGrades();
                    } catch (RuntimeException e) {
                        Toast.makeText(requireContext(), e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showRecordDialog() {
        if (!auth.canRecordGrades()) {
            return;
        }
        final List<Student> students = repository.getStudents();
        final List<Course> courses = repository.getCourses();
        if (students.isEmpty() || courses.isEmpty()) {
            Toast.makeText(requireContext(), R.string.add_student_course_first,
                    Toast.LENGTH_LONG).show();
            return;
        }

        View form = getLayoutInflater().inflate(R.layout.dialog_record_grade, null);
        final Spinner recordStudent = form.findViewById(R.id.record_student_spinner);
        final Spinner recordCourse = form.findViewById(R.id.record_course_spinner);
        final EditText scoreInput = form.findViewById(R.id.record_score_input);
        final EditText semesterInput = form.findViewById(R.id.record_semester_input);
        final TextView courseHint = form.findViewById(R.id.record_course_hint);
        Button cancel = form.findViewById(R.id.record_cancel);
        Button save = form.findViewById(R.id.record_save);

        List<String> studentLabels = new ArrayList<>();
        int studentSelection = 0;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            studentLabels.add(s.getId() + " - " + s.getName());
            if (s.getId().equals(selectedStudentId)) {
                studentSelection = i;
            }
        }
        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, studentLabels);
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        recordStudent.setAdapter(studentAdapter);
        recordStudent.setSelection(studentSelection);

        List<String> courseLabels = new ArrayList<>();
        for (Course c : courses) {
            courseLabels.add(c.getCode() + " - " + c.getTitle());
        }
        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, courseLabels);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        recordCourse.setAdapter(courseAdapter);

        recordCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View selected, int position, long id) {
                String code = courses.get(position).getCode();
                if (repository.getGradesForCourse(code).isEmpty()) {
                    courseHint.setVisibility(View.GONE);
                } else {
                    courseHint.setText(getString(R.string.course_average,
                            repository.getCourseAverage(code)));
                    courseHint.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                courseHint.setVisibility(View.GONE);
            }
        });

        final Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(form);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(0.5f);
            window.setWindowAnimations(R.style.Animation_Sms_Sheet);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        cancel.setOnClickListener(v -> dialog.dismiss());
        save.setOnClickListener(v -> {
            try {
                int studentPosition = recordStudent.getSelectedItemPosition();
                int coursePosition = recordCourse.getSelectedItemPosition();
                if (studentPosition < 0 || coursePosition < 0) {
                    throw new IllegalArgumentException(
                            getString(R.string.add_student_course_first));
                }
                double score = UiUtils.doubleValue(scoreInput, "Score");
                repository.recordGrade(
                        students.get(studentPosition).getId(),
                        courses.get(coursePosition).getCode(),
                        score,
                        UiUtils.text(semesterInput));
                selectedStudentId = students.get(studentPosition).getId();
                dialog.dismiss();
                refreshStudents();
                Toast.makeText(requireContext(), R.string.grade_recorded, Toast.LENGTH_SHORT).show();
            } catch (RuntimeException e) {
                Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        dialog.show();
    }
}
