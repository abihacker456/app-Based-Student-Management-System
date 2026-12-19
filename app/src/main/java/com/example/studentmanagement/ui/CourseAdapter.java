package com.example.studentmanagement.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.model.Course;

import java.util.ArrayList;
import java.util.List;

/** Shows the course list. */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseHolder> {

    public interface OnCourseClick {
        void onClick(Course course);
    }

    private final List<Course> items = new ArrayList<>();
    private final OnCourseClick listener;

    public CourseAdapter(OnCourseClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Course> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseHolder holder, int position) {
        Course course = items.get(position);
        Context context = holder.itemView.getContext();

        holder.title.setText(course.getCode() + " · " + course.getTitle());
        String instructor = course.getInstructor().isEmpty()
                ? context.getString(R.string.no_instructor)
                : course.getInstructor();
        holder.details.setText(context.getString(R.string.credits_format, course.getCredits())
                + " · " + instructor);
        holder.itemView.setOnClickListener(v -> listener.onClick(course));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CourseHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView details;

        CourseHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.course_title);
            details = itemView.findViewById(R.id.course_details);
        }
    }
}
