package com.example.studentmanagement.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.studentmanagement.R;
import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.model.Grade;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.model.User;
import com.example.studentmanagement.service.AuthManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Overview of the whole system with live statistics and shortcuts. */
public class DashboardFragment extends Fragment {

    private SmsRepository repository;
    private AuthManager auth;
    private TextView heroAverage;
    private TextView heroLetter;
    private TextView heroGpa;
    private TextView heroGrades;
    private TextView statStudents;
    private TextView statCourses;
    private TextView topAvatar;
    private TextView topName;
    private TextView topDetails;
    private TextView topAverage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = SmsRepository.getInstance(requireContext());
        auth = AuthManager.getInstance(requireContext());

        heroAverage = view.findViewById(R.id.hero_average);
        heroLetter = view.findViewById(R.id.hero_letter);
        heroGpa = view.findViewById(R.id.hero_gpa);
        heroGrades = view.findViewById(R.id.hero_grades);
        statStudents = view.findViewById(R.id.stat_students);
        statCourses = view.findViewById(R.id.stat_courses);
        topAvatar = view.findViewById(R.id.top_avatar);
        topName = view.findViewById(R.id.top_name);
        topDetails = view.findViewById(R.id.top_details);
        topAverage = view.findViewById(R.id.top_average);

        TextView date = view.findViewById(R.id.dashboard_date);
        date.setText(new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
                .format(new Date()));

        User user = auth.getCurrentUser();
        if (user != null) {
            ((TextView) view.findViewById(R.id.welcome_text))
                    .setText(getString(R.string.welcome_user, user.getDisplayName()));
            ((TextView) view.findViewById(R.id.role_chip))
                    .setText(user.getRole().getLabel());
        }

        boolean anyQuickAction = auth.canManageStudents()
                || auth.canManageCourses()
                || auth.canRecordGrades();
        view.findViewById(R.id.quick_actions_title)
                .setVisibility(anyQuickAction ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.quick_add_student)
                .setVisibility(auth.canManageStudents() ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.quick_add_course)
                .setVisibility(auth.canManageCourses() ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.quick_record_grade)
                .setVisibility(auth.canRecordGrades() ? View.VISIBLE : View.GONE);

        view.findViewById(R.id.quick_add_student).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(1, true));
        view.findViewById(R.id.quick_add_course).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(2, true));
        view.findViewById(R.id.quick_record_grade).setOnClickListener(v ->
                ((MainActivity) requireActivity()).selectTab(3, true));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            refresh();
        }
    }

    private void refresh() {
        int studentCount = repository.getStudents().size();
        int courseCount = repository.getCourses().size();

        statStudents.setText(String.valueOf(studentCount));
        statCourses.setText(String.valueOf(courseCount));

        boolean studentView = auth.isStudent() && auth.getLinkedStudentId() != null;
        String scopeId = studentView ? auth.getLinkedStudentId() : null;

        ((TextView) requireView().findViewById(R.id.hero_label))
                .setText(studentView ? R.string.my_average : R.string.overall_average);

        int gradeCount = studentView
                ? repository.getGradesForStudent(scopeId).size()
                : repository.getGradeCount();
        double average = studentView
                ? repository.getStudentAverage(scopeId)
                : repository.getOverallAverage();
        double gpa = studentView
                ? repository.getStudentGpa(scopeId)
                : repository.getOverallGpa();

        if (gradeCount == 0) {
            heroAverage.setText(R.string.hero_placeholder);
            heroLetter.setText(R.string.hero_placeholder);
            heroGpa.setText("GPA –");
        } else {
            heroAverage.setText(String.format(Locale.ROOT, "%.1f", average));
            heroLetter.setText(Grade.letterGrade(average));
            heroGpa.setText(String.format(Locale.ROOT, "GPA %.2f", gpa));
        }
        heroGrades.setText(getString(R.string.grades_recorded, gradeCount));

        Student top;
        if (studentView) {
            ((TextView) requireView().findViewById(R.id.top_section_title))
                    .setText(R.string.my_progress);
            top = repository.findStudent(scopeId);
        } else {
            top = repository.getTopStudent();
        }

        if (top == null) {
            topAvatar.setText(R.string.hero_placeholder);
            topAvatar.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.text_secondary)));
            topName.setText(R.string.no_top_student);
            topDetails.setText(R.string.no_top_student_subtitle);
            topAverage.setText("");
        } else {
            topAvatar.setText(UiUtils.initials(top.getName()));
            topAvatar.setBackgroundTintList(ColorStateList.valueOf(
                    UiUtils.avatarColor(requireContext(), top.getId())));
            topName.setText(top.getName());
            topDetails.setText(top.getDepartment() + " · "
                    + getString(R.string.year_format, top.getYearOfStudy()));
            boolean hasGrades = !repository.getGradesForStudent(top.getId()).isEmpty();
            topAverage.setText(hasGrades
                    ? String.format(Locale.ROOT, "%.1f",
                            repository.getStudentAverage(top.getId()))
                    : "");
        }
    }
}
