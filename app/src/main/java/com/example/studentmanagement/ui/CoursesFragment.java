package com.example.studentmanagement.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.example.studentmanagement.service.AuthManager;

import java.util.List;

/** Add, search, edit and delete courses. */
public class CoursesFragment extends Fragment {

    private static final String ARG_OPEN_FORM = "open_form";

    private SmsRepository repository;
    private AuthManager auth;
    private CourseAdapter adapter;
    private View emptyView;
    private TextView emptyTitle;
    private TextView emptySubtitle;
    private EditText searchInput;

    /** Creates the screen, optionally opening the add form immediately. */
    public static CoursesFragment newInstance(boolean openForm) {
        CoursesFragment fragment = new CoursesFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_OPEN_FORM, openForm);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = SmsRepository.getInstance(requireContext());
        auth = AuthManager.getInstance(requireContext());

        searchInput = view.findViewById(R.id.search_input);
        emptyView = view.findViewById(R.id.empty_view);
        emptyTitle = view.findViewById(R.id.empty_title);
        emptySubtitle = view.findViewById(R.id.empty_subtitle);

        RecyclerView list = view.findViewById(R.id.course_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CourseAdapter(this::showOptions);
        list.setAdapter(adapter);

        view.findViewById(R.id.add_course).setVisibility(
                auth.canManageCourses() ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.add_course).setOnClickListener(v -> showForm(null));
        searchInput.addTextChangedListener(new UiUtils.SimpleTextWatcher(this::refresh));
        refresh();

        Bundle args = getArguments();
        if (args != null && args.getBoolean(ARG_OPEN_FORM) && auth.canManageCourses()) {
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
        List<Course> courses = repository.searchCourses(searchInput.getText().toString());
        adapter.setItems(courses);
        boolean searching = !searchInput.getText().toString().trim().isEmpty();
        if (searching) {
            emptyTitle.setText(R.string.no_matching_courses);
            emptySubtitle.setVisibility(View.GONE);
        } else {
            emptyTitle.setText(R.string.no_courses_title);
            emptySubtitle.setText(auth.canManageCourses()
                    ? R.string.no_courses_subtitle
                    : R.string.no_courses_readonly);
            emptySubtitle.setVisibility(View.VISIBLE);
        }
        emptyView.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showOptions(Course course) {
        if (!auth.canManageCourses()) {
            String instructor = course.getInstructor().isEmpty()
                    ? getString(R.string.no_instructor)
                    : course.getInstructor();
            new AlertDialog.Builder(requireContext())
                    .setTitle(course.getCode() + " · " + course.getTitle())
                    .setMessage(getString(R.string.credits_format, course.getCredits())
                            + "\n" + instructor)
                    .setPositiveButton(R.string.close, null)
                    .show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(course.getCode() + " · " + course.getTitle())
                .setItems(new String[]{getString(R.string.edit), getString(R.string.delete)},
                        (dialog, which) -> {
                            if (which == 0) {
                                showForm(course);
                            } else {
                                confirmDelete(course);
                            }
                        })
                .show();
    }

    private void confirmDelete(Course course) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_course)
                .setMessage(getString(R.string.delete_course_message,
                        course.getCode() + " · " + course.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try {
                        repository.deleteCourse(course.getCode());
                        refresh();
                    } catch (RuntimeException e) {
                        Toast.makeText(requireContext(), e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showForm(@Nullable Course existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_course, null);
        EditText codeField = form.findViewById(R.id.field_course_code);
        EditText titleField = form.findViewById(R.id.field_course_title);
        EditText creditsField = form.findViewById(R.id.field_credits);
        EditText instructorField = form.findViewById(R.id.field_instructor);

        if (existing != null) {
            codeField.setText(existing.getCode());
            codeField.setEnabled(false);
            titleField.setText(existing.getTitle());
            creditsField.setText(String.valueOf(existing.getCredits()));
            instructorField.setText(existing.getInstructor());
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? R.string.add_course : R.string.edit_course)
                .setView(form)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    try {
                        String code = UiUtils.text(codeField);
                        String title = UiUtils.text(titleField);
                        int credits = UiUtils.intValue(creditsField, getString(R.string.credits));
                        String instructor = UiUtils.text(instructorField);

                        if (existing == null) {
                            repository.registerCourse(new Course(code, title, credits, instructor));
                        } else {
                            repository.updateCourse(existing.getCode(), title, credits, instructor);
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
