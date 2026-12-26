package com.example.diugpacalculator.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.utils.GpaCalculator;
import com.example.diugpacalculator.utils.GradeScale;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.Holder> {

    public interface Listener {
        void onEdit(Course course);

        void onDelete(Course course);
    }

    private final List<Course> courses = new ArrayList<>();
    private final Listener listener; // null = read-only list

    public CourseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setCourses(List<Course> newCourses) {
        courses.clear();
        if (newCourses != null) {
            courses.addAll(newCourses);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Course course = courses.get(position);
        holder.name.setText(course.courseName);
        String gradeInfo = GradeScale.isValid(course.grade)
                ? holder.itemView.getContext().getString(R.string.course_grade_info,
                course.grade, GpaCalculator.format(course.gradePoint))
                : holder.itemView.getContext().getString(R.string.course_gpa_info,
                GpaCalculator.format(course.gradePoint));
        holder.info.setText(holder.itemView.getContext().getString(R.string.course_info,
                GpaCalculator.formatCredits(course.creditHours), gradeInfo));
        holder.grade.setText(GpaCalculator.format(course.gradePoint));

        int actionsVisibility = listener == null ? View.GONE : View.VISIBLE;
        holder.actions.setVisibility(actionsVisibility);
        if (listener != null) {
            holder.edit.setOnClickListener(v -> listener.onEdit(course));
            holder.delete.setOnClickListener(v -> listener.onDelete(course));
        }
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView info;
        final TextView grade;
        final View actions;
        final View edit;
        final View delete;

        Holder(View view) {
            super(view);
            name = view.findViewById(R.id.textCourseName);
            info = view.findViewById(R.id.textCourseInfo);
            grade = view.findViewById(R.id.textGrade);
            actions = view.findViewById(R.id.layoutActions);
            edit = view.findViewById(R.id.buttonEdit);
            delete = view.findViewById(R.id.buttonDelete);
        }
    }
}
