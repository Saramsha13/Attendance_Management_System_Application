package com.example.attendancemanagementsystem;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    private final Context context;
    private final List<StudentItem> studentList;
    private final String mode;
    private boolean selectAll = false;

    public StudentAdapter(Context context, List<StudentItem> studentList, String mode) {
        this.context = context;
        this.studentList = studentList;
        this.mode = mode;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout;
        switch (mode) {
            case "view":
                layout = R.layout.b4_item_student_row;
                break;
            case "attendance_view":
                layout = R.layout.b8_row_attendance_view;
                break;
            case "take_attendance":
                layout = R.layout.b3_attendance_row;
                break;
            case "update_attendance":
                layout = R.layout.b7_attendance_update_row;
                break;
            case "update":
                layout = R.layout.b5_student_update_row;
                break;
            default:
                layout = R.layout.a0__login_page;
                break;
        }
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentItem s = studentList.get(position);

        switch (mode) {
            // ====================================================
            // VIEW MODE
            // ====================================================
            case "view":
                holder.tvRoll.setText(s.getRoll());
                holder.tvName.setText(s.getName());
                holder.tvClass.setText(s.getClassName());
                break;

            // ====================================================
            // ATTENDANCE VIEW MODE
            // ====================================================
            case "attendance_view":
                holder.tvRoll.setText(s.getRoll());
                holder.tvName.setText(s.getName());
                holder.tvStatus.setText(s.isPresent() ? "Present" : "Absent");
                break;

            // ====================================================
            // TAKE ATTENDANCE MODE
            // ====================================================
            case "take_attendance":
                holder.tvRoll.setText(s.getRoll());
                holder.tvName.setText(s.getName());

                holder.chkPresent.setOnCheckedChangeListener(null);
                holder.chkPresent.setChecked(s.isPresent());
                holder.chkPresent.setOnCheckedChangeListener((buttonView, isChecked) -> s.setPresent(isChecked));
                break;

            // ====================================================
            // UPDATE ATTENDANCE MODE
            // ====================================================
            case "update_attendance":
                holder.tvRoll.setText(String.valueOf(s.getRoll()));
                holder.tvName.setText(s.getName());
                holder.chkPresent.setChecked(s.isPresent());
                holder.chkPresent.setVisibility(View.VISIBLE);
                holder.chkPresent.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    s.setPresent(isChecked);
                });
                break;

            // ====================================================
            // UPDATE MODE
            // ====================================================
            case "update":
                holder.chkSelect.setOnCheckedChangeListener(null);
                holder.chkSelect.setChecked(s.isSelected());
                holder.chkSelect.setOnCheckedChangeListener((buttonView, isChecked) -> s.setSelected(isChecked));

                holder.etRoll.setText(s.getRoll());
                holder.etName.setText(s.getName());
                holder.etClass.setText(s.getClassName());

                holder.etRoll.addTextChangedListener(new SimpleTextWatcher(text -> s.setRoll(text)));
                holder.etName.addTextChangedListener(new SimpleTextWatcher(text -> s.setName(text)));
                holder.etClass.addTextChangedListener(new SimpleTextWatcher(text -> s.setClassName(text)));
                break;

            default:
                holder.tvRoll.setText(s.getRoll());
                holder.tvName.setText(s.getName());
                break;
        }
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // ============================================================
    // METHODS USED FOR ALL MODES
    // ============================================================

    public void toggleAllSelect(boolean selectAll) {
        this.selectAll = selectAll;
        for (StudentItem s : studentList) s.setSelected(selectAll);
        notifyDataSetChanged();
    }

    // ============================================================
    // VIEW HOLDER CLASS
    // ============================================================
    public static class ViewHolder extends RecyclerView.ViewHolder {
        // View Mode
        TextView tvRoll, tvName, tvClass;
        // Attendance Mode
        CheckBox chkPresent, chkSelect;
        // Update Mode
        EditText etRoll, etName, etClass;
        TextView tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // View layout
            tvRoll = itemView.findViewById(R.id.tvRoll);
            tvName = itemView.findViewById(R.id.tvName);
            tvClass = itemView.findViewById(R.id.tvClass);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            // Attendance layout
            chkPresent = itemView.findViewById(R.id.chkPresent);

            // Update layout
            chkSelect = itemView.findViewById(R.id.chkSelect);
            etRoll = itemView.findViewById(R.id.etRoll);
            etName = itemView.findViewById(R.id.etName);
            etClass = itemView.findViewById(R.id.etClass);
        }
    }

    // ============================================================
    // SIMPLE TEXT WATCHER
    // ============================================================
    private static class SimpleTextWatcher implements TextWatcher {
        private final TextListener listener;
        public SimpleTextWatcher(TextListener listener) { this.listener = listener; }
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        @Override public void afterTextChanged(Editable s) { listener.onTextChanged(s.toString()); }
        interface TextListener { void onTextChanged(String text); }
    }
}
