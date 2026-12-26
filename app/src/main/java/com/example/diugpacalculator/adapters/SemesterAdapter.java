package com.example.diugpacalculator.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.GpaCalculator;

import java.util.ArrayList;
import java.util.List;

public class SemesterAdapter extends RecyclerView.Adapter<SemesterAdapter.Holder> {

    public interface Listener {
        void onOpen(Semester semester);
    }

    private final List<Semester> semesters = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final Listener listener;

    public SemesterAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Semester> newSemesters, List<Course> allCourses) {
        semesters.clear();
        if (newSemesters != null) {
            semesters.addAll(newSemesters);
        }
        courses.clear();
        if (allCourses != null) {
            courses.addAll(allCourses);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_semester, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Semester semester = semesters.get(position);
        List<Course> own = new ArrayList<>();
        for (Course course : courses) {
            if (course.semesterId == semester.semesterId) {
                own.add(course);
            }
        }
        Context context = holder.itemView.getContext();
        holder.name.setText(semester.semesterName);
        holder.info.setText(context.getString(R.string.semester_info, own.size(),
                GpaCalculator.formatCredits(GpaCalculator.totalCredits(own))));
        holder.gpa.setText(GpaCalculator.format(GpaCalculator.calculateGpa(own)));
        holder.itemView.setOnClickListener(v -> listener.onOpen(semester));
    }

    @Override
    public int getItemCount() {
        return semesters.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView info;
        final TextView gpa;

        Holder(View view) {
            super(view);
            name = view.findViewById(R.id.textSemesterName);
            info = view.findViewById(R.id.textSemesterInfo);
            gpa = view.findViewById(R.id.textSemesterGpa);
        }
    }
}
