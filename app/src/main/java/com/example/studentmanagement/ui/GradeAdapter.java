package com.example.studentmanagement.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.model.Grade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shows the grades of the selected student. */
public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.GradeHolder> {

    public interface OnGradeClick {
        void onClick(Grade grade);
    }

    private final List<Grade> items = new ArrayList<>();
    private final OnGradeClick listener;

    public GradeAdapter(OnGradeClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Grade> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GradeHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grade, parent, false);
        return new GradeHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeHolder holder, int position) {
        Grade grade = items.get(position);
        UiUtils.applyLetterBadge(holder.letter, grade.getLetterGrade());
        holder.course.setText(grade.getCourseCode());
        holder.semester.setText(grade.getSemester());
        holder.score.setText(String.format(Locale.ROOT, "%.1f", grade.getScore()));
        holder.itemView.setOnClickListener(v -> listener.onClick(grade));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GradeHolder extends RecyclerView.ViewHolder {
        final TextView letter;
        final TextView course;
        final TextView semester;
        final TextView score;

        GradeHolder(@NonNull View itemView) {
            super(itemView);
            letter = itemView.findViewById(R.id.grade_letter);
            course = itemView.findViewById(R.id.grade_course);
            semester = itemView.findViewById(R.id.grade_semester);
            score = itemView.findViewById(R.id.grade_score);
        }
    }
}
