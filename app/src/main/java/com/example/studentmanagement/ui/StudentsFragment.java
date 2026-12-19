package com.example.studentmanagement.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.model.Course;
import com.example.studentmanagement.model.Grade;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.AuthManager;

import java.util.List;
import java.util.Locale;

/** Register, search, inspect, edit and delete students. */
public class StudentsFragment extends Fragment {

    private static final String ARG_OPEN_FORM = "open_form";

    private SmsRepository repository;
    private AuthManager auth;
    private StudentAdapter adapter;
    private View emptyView;
    private TextView emptyTitle;
    private TextView emptySubtitle;
    private EditText searchInput;

    /** Creates the screen, optionally opening the registration form immediately. */
    public static StudentsFragment newInstance(boolean openForm) {
        StudentsFragment fragment = new StudentsFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_OPEN_FORM, openForm);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_students, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = SmsRepository.getInstance(requireContext());
        auth = AuthManager.getInstance(requireContext());

        searchInput = view.findViewById(R.id.search_input);
        emptyView = view.findViewById(R.id.empty_view);
        emptyTitle = view.findViewById(R.id.empty_title);
        emptySubtitle = view.findViewById(R.id.empty_subtitle);

        RecyclerView list = view.findViewById(R.id.student_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StudentAdapter(this::showProfile);
        list.setAdapter(adapter);

        view.findViewById(R.id.add_student).setVisibility(
                auth.canManageStudents() ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.add_student).setOnClickListener(v -> showForm(null));
        searchInput.addTextChangedListener(new UiUtils.SimpleTextWatcher(this::refresh));
        refresh();

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_OPEN_FORM) && auth.canManageStudents()) {
            showForm(null);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            refresh();
        }
    }

    private void refresh() {
        List<Student> students = repository.searchStudents(searchInput.getText().toString());
        adapter.setItems(students);
        boolean searching = !searchInput.getText().toString().trim().isEmpty();
        if (searching) {
            emptyTitle.setText(R.string.no_matching_students);
            emptySubtitle.setVisibility(View.GONE);
        } else {
            emptyTitle.setText(R.string.no_students_title);
            emptySubtitle.setText(auth.canManageStudents()
                    ? R.string.no_students_subtitle
                    : R.string.no_students_readonly);
            emptySubtitle.setVisibility(View.VISIBLE);
        }
        emptyView.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showProfile(Student student) {
        Student fresh = repository.findStudent(student.getId());
        if (fresh == null) {
            refresh();
            return;
        }

        View profile = getLayoutInflater().inflate(R.layout.dialog_student_profile, null);
        TextView avatar = profile.findViewById(R.id.profile_avatar);
        TextView name = profile.findViewById(R.id.profile_name);
        TextView subtitle = profile.findViewById(R.id.profile_subtitle);
        TextView average = profile.findViewById(R.id.profile_average);
        TextView gpa = profile.findViewById(R.id.profile_gpa);
        TextView letter = profile.findViewById(R.id.profile_letter);
        TextView email = profile.findViewById(R.id.profile_email);
        TextView phone = profile.findViewById(R.id.profile_phone);
        LinearLayout transcript = profile.findViewById(R.id.transcript_container);

        avatar.setText(UiUtils.initials(fresh.getName()));
        avatar.setBackgroundTintList(ColorStateList.valueOf(
                UiUtils.avatarColor(requireContext(), fresh.getId())));
        name.setText(fresh.getName());
        subtitle.setText(fresh.getId() + " · " + fresh.getDepartment() + " · "
                + getString(R.string.year_format, fresh.getYearOfStudy()));

        List<Grade> grades = repository.getGradesForStudent(fresh.getId());
        double averageValue = repository.getStudentAverage(fresh.getId());
        average.setText(grades.isEmpty()
                ? getString(R.string.hero_placeholder)
                : String.format(Locale.ROOT, "%.1f", averageValue));
        gpa.setText(grades.isEmpty()
                ? getString(R.string.hero_placeholder)
                : String.format(Locale.ROOT, "%.2f", repository.getStudentGpa(fresh.getId())));
        letter.setText(grades.isEmpty()
                ? getString(R.string.hero_placeholder)
                : Grade.letterGrade(averageValue));
        email.setText(fresh.getEmail().isEmpty() ? "–" : fresh.getEmail());
        phone.setText(fresh.getPhone().isEmpty() ? "–" : fresh.getPhone());

        if (grades.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.no_grades_recorded);
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            empty.setPadding(0, UiUtils.dp(requireContext(), 8),
                    0, UiUtils.dp(requireContext(), 8));
            transcript.addView(empty);
        } else {
            for (Grade grade : grades) {
                View row = getLayoutInflater().inflate(R.layout.item_transcript_row, transcript, false);
                Course course = repository.findCourse(grade.getCourseCode());
                ((TextView) row.findViewById(R.id.transcript_course))
                        .setText(course == null ? grade.getCourseCode() : course.getTitle());
                ((TextView) row.findViewById(R.id.transcript_code))
                        .setText(grade.getCourseCode() + " · " + grade.getSemester());
                ((TextView) row.findViewById(R.id.transcript_score))
                        .setText(String.format(Locale.ROOT, "%.1f (%s)",
                                grade.getScore(), grade.getLetterGrade()));
                transcript.addView(row);
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext()).setView(profile);
        if (auth.canManageStudents()) {
            builder.setPositiveButton(R.string.edit, (d, which) -> showForm(fresh))
                    .setNeutralButton(R.string.delete, (d, which) -> confirmDelete(fresh));
        }
        builder.setNegativeButton(R.string.close, null);
        AlertDialog dialog = builder.create();
        dialog.show();
        if (auth.canManageStudents()) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.danger));
        }
    }

    private void confirmDelete(Student student) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_student)
                .setMessage(getString(R.string.delete_student_message, student.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try {
                        repository.deleteStudent(student.getId());
                        refresh();
                    } catch (RuntimeException e) {
                        Toast.makeText(requireContext(), e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showForm(@Nullable Student existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_student, null);
        EditText idField = form.findViewById(R.id.field_student_id);
        EditText nameField = form.findViewById(R.id.field_name);
        EditText emailField = form.findViewById(R.id.field_email);
        EditText phoneField = form.findViewById(R.id.field_phone);
        EditText departmentField = form.findViewById(R.id.field_department);
        EditText yearField = form.findViewById(R.id.field_year);

        if (existing != null) {
            idField.setText(existing.getId());
            idField.setEnabled(false);
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            departmentField.setText(existing.getDepartment());
            yearField.setText(String.valueOf(existing.getYearOfStudy()));
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? R.string.register_student : R.string.edit_student)
                .setView(form)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    try {
                        String id = UiUtils.text(idField);
                        String name = UiUtils.text(nameField);
                        String email = UiUtils.text(emailField);
                        String phone = UiUtils.text(phoneField);
                        String department = UiUtils.text(departmentField);
                        int year = UiUtils.intValue(yearField, getString(R.string.year_of_study));

                        if (existing == null) {
                            repository.registerStudent(
                                    new Student(id, name, email, phone, department, year));
                        } else {
                            repository.updateStudent(existing.getId(), name, email, phone,
                                    department, year, null);
                        }
                        refresh();
                        dialog.dismiss();
                    } catch (RuntimeException e) {
                        Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }));
        dialog.show();
    }
}
