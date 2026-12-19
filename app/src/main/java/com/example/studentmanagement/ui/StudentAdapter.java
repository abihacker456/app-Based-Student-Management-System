package com.example.studentmanagement.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.model.Student;

import java.util.ArrayList;
import java.util.List;

/** Shows the student list. */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentHolder> {

    public interface OnStudentClick {
        void onClick(Student student);
    }

    private final List<Student> items = new ArrayList<>();
    private final OnStudentClick listener;

    public StudentAdapter(OnStudentClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Student> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentHolder holder, int position) {
        Student student = items.get(position);
        Context context = holder.itemView.getContext();

        holder.avatar.setText(UiUtils.initials(student.getName()));
        holder.avatar.setBackgroundTintList(ColorStateList.valueOf(
                UiUtils.avatarColor(context, student.getId())));
        holder.name.setText(student.getName());

        String contact = student.getEmail().isEmpty() ? student.getPhone() : student.getEmail();
        holder.details.setText(contact.isEmpty()
                ? student.getId()
                : student.getId() + " · " + contact);

        holder.department.setText(student.getDepartment());
        holder.year.setText(context.getString(R.string.year_format, student.getYearOfStudy()));
        holder.itemView.setOnClickListener(v -> listener.onClick(student));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StudentHolder extends RecyclerView.ViewHolder {
        final TextView avatar;
        final TextView name;
        final TextView details;
        final TextView department;
        final TextView year;

        StudentHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.student_avatar);
            name = itemView.findViewById(R.id.student_name);
            details = itemView.findViewById(R.id.student_details);
            department = itemView.findViewById(R.id.student_department);
            year = itemView.findViewById(R.id.student_year);
        }
    }
}
