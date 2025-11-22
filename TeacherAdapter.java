package com.example.attendancemanagementsystem;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {

    private Context context;
    private List<TeacherItem> teacherList;

    public TeacherAdapter(Context context, List<TeacherItem> teacherList) {
        this.context = context;
        this.teacherList = teacherList;
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.b6_teacher_update_row, parent, false);
        return new TeacherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        TeacherItem teacher = teacherList.get(position);

        holder.chkSelect.setChecked(teacher.isSelected());
        holder.chkSelect.setOnCheckedChangeListener((buttonView, isChecked) -> teacher.setSelected(isChecked));

        // Prevent triggering TextWatcher while recycling views
        holder.etName.setText(teacher.getName());
        holder.etPassword.setText(teacher.getPassword());

        holder.etName.addTextChangedListener(new SimpleTextWatcher(text -> teacher.setName(text)));
        holder.etPassword.addTextChangedListener(new SimpleTextWatcher(text -> teacher.setPassword(text)));
    }

    @Override
    public int getItemCount() {
        return teacherList.size();
    }

    public static class TeacherViewHolder extends RecyclerView.ViewHolder {
        CheckBox chkSelect;
        EditText etName, etPassword;

        public TeacherViewHolder(@NonNull View itemView) {
            super(itemView);
            chkSelect = itemView.findViewById(R.id.chkSelect);
            etName = itemView.findViewById(R.id.etName);
            etPassword = itemView.findViewById(R.id.etPassword);
        }
    }

    // Simple TextWatcher helper to simplify code
    private static class SimpleTextWatcher implements TextWatcher {
        private final OnTextChanged listener;
        public SimpleTextWatcher(OnTextChanged listener) { this.listener = listener; }
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        public void onTextChanged(CharSequence s, int start, int before, int count) {}
        public void afterTextChanged(Editable s) { listener.onChange(s.toString()); }
        interface OnTextChanged { void onChange(String text); }
    }
}

