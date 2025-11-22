package com.example.attendancemanagementsystem;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

public class a9_class_report extends AppCompatActivity {

    private Spinner spinnerClass, spinnerDate;
    private Button btnGenerate, btnExport;
    private TextView tvWorkingDays, tvAvgPercentage;
    private RecyclerView rvReport;
    private ReportAdapter adapter;
    private List<ClassReportItem> reportList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    private Calendar startCal, endCal;
    private final SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a9_class_report);

        dbHelper = new DatabaseHelper();

        spinnerClass = findViewById(R.id.spinnerClass);
        spinnerDate = findViewById(R.id.spinnerDate);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnExport = findViewById(R.id.btnExport);
        tvWorkingDays = findViewById(R.id.tv_working_days);
        tvAvgPercentage = findViewById(R.id.tv_avg_percentage);
        rvReport = findViewById(R.id.recyclerReport);

        rvReport.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(reportList);
        rvReport.setAdapter(adapter);

        btnGenerate.setVisibility(View.VISIBLE);
        btnExport.setVisibility(View.VISIBLE);

        spinnerDate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                handleDateSelection();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnGenerate.setOnClickListener(v -> generateReport());
        btnExport.setOnClickListener(v -> showExportOptions());

        // ---------- SORTABLE HEADERS SETUP ----------
        boolean[] sortAsc = {true, true, true, true, true};

        TextView headerRoll = findViewById(R.id.tvHeaderRoll);
        TextView headerName = findViewById(R.id.tvHeaderName);
        TextView headerPresent = findViewById(R.id.tvHeaderPresent);
        TextView headerAbsent = findViewById(R.id.tvHeaderAbsent);
        TextView headerPercentage = findViewById(R.id.tvHeaderPercentage);

        View.OnClickListener sortClickListener = v -> {
            if (reportList.isEmpty()) return;
            int id = v.getId();

            if (id == R.id.tvHeaderRoll) {
                Collections.sort(reportList, (a, b) -> sortAsc[0] ?
                        compareAlphaNumeric(a.getRollNo(), b.getRollNo()) :
                        compareAlphaNumeric(b.getRollNo(), a.getRollNo()));
                sortAsc[0] = !sortAsc[0];
            } else if (id == R.id.tvHeaderName) {
                Collections.sort(reportList, (a, b) -> sortAsc[1] ?
                        compareAlphaNumeric(a.getName(), b.getName()) :
                        compareAlphaNumeric(b.getName(), a.getName()));
                sortAsc[1] = !sortAsc[1];
            } else if (id == R.id.tvHeaderPresent) {
                Collections.sort(reportList, (a, b) -> sortAsc[2] ?
                        Integer.compare(a.getPresentDays(), b.getPresentDays()) :
                        Integer.compare(b.getPresentDays(), a.getPresentDays()));
                sortAsc[2] = !sortAsc[2];
            } else if (id == R.id.tvHeaderAbsent) {
                Collections.sort(reportList, (a, b) -> sortAsc[3] ?
                        Integer.compare(a.getAbsentDays(), b.getAbsentDays()) :
                        Integer.compare(b.getAbsentDays(), a.getAbsentDays()));
                sortAsc[3] = !sortAsc[3];
            } else if (id == R.id.tvHeaderPercentage) {
                Collections.sort(reportList, (a, b) -> sortAsc[4] ?
                        Double.compare(a.getPercentage(), b.getPercentage()) :
                        Double.compare(b.getPercentage(), a.getPercentage()));
                sortAsc[4] = !sortAsc[4];
            }

            adapter.notifyDataSetChanged();
        };

        headerRoll.setOnClickListener(sortClickListener);
        headerName.setOnClickListener(sortClickListener);
        headerPresent.setOnClickListener(sortClickListener);
        headerAbsent.setOnClickListener(sortClickListener);
        headerPercentage.setOnClickListener(sortClickListener);

        loadClasses();
        setupDateSpinner();
    }

    // ------------------- ALPHANUMERIC COMPARATOR -------------------
    private int compareAlphaNumeric(String s1, String s2) {
        if (s1 == null) return -1;
        if (s2 == null) return 1;
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)|(\\D+)");
        java.util.regex.Matcher m1 = pattern.matcher(s1);
        java.util.regex.Matcher m2 = pattern.matcher(s2);

        while (m1.find() && m2.find()) {
            String part1 = m1.group();
            String part2 = m2.group();
            if (Character.isDigit(part1.charAt(0)) && Character.isDigit(part2.charAt(0))) {
                int diff = Integer.compare(Integer.parseInt(part1), Integer.parseInt(part2));
                if (diff != 0) return diff;
            } else {
                int diff = part1.compareToIgnoreCase(part2);
                if (diff != 0) return diff;
            }
        }
        return s1.length() - s2.length();
    }

    private void loadClasses() {
        dbHelper.getAllClasses(classes -> {
            if (classes == null) classes = new ArrayList<>();
            classes.add(0, "Select Class");
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerClass.setAdapter(adapter);
            spinnerClass.setSelection(0);
        });
    }

    private void setupDateSpinner() {
        List<String> options = Arrays.asList("Select Date Range", "This Month", "This Year", "Custom");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDate.setAdapter(adapter);
        spinnerDate.setSelection(0);
    }

    private void handleDateSelection() {
        String selection = spinnerDate.getSelectedItem().toString();
        Calendar now = Calendar.getInstance();

        switch (selection) {
            case "This Month":
                startCal = (Calendar) now.clone();
                startCal.set(Calendar.DAY_OF_MONTH, 1);
                endCal = (Calendar) now.clone();
                break;
            case "This Year":
                startCal = (Calendar) now.clone();
                startCal.set(Calendar.MONTH, Calendar.JANUARY);
                startCal.set(Calendar.DAY_OF_MONTH, 1);
                endCal = (Calendar) now.clone();
                break;
            case "Custom":
                showCustomDateDialog();
                break;
            default:
                startCal = null;
                endCal = null;
                break;
        }
    }

    private void showCustomDateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Date Range");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        Button btnStart = new Button(this);
        btnStart.setText("Select Start Date");
        Button btnEnd = new Button(this);
        btnEnd.setText("Select End Date");

        layout.addView(btnStart);
        layout.addView(btnEnd);

        builder.setView(layout);
        builder.setPositiveButton("Done", (dialog, which) -> { });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        AlertDialog dialog = builder.create();

        Calendar current = Calendar.getInstance();
        Calendar yearStart = Calendar.getInstance();
        yearStart.set(Calendar.MONTH, Calendar.JANUARY);
        yearStart.set(Calendar.DAY_OF_MONTH, 1);

        btnStart.setOnClickListener(v -> {
            DatePickerDialog dpStart = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                Calendar chosen = Calendar.getInstance();
                chosen.set(year, month, dayOfMonth);
                if (chosen.before(yearStart) || chosen.after(current)) {
                    Toast.makeText(this, "Start date must be within this year and not in future.", Toast.LENGTH_SHORT).show();
                    return;
                }
                startCal = chosen;
                btnStart.setText("Start: " + iso.format(startCal.getTime()));
            }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH));

            dpStart.getDatePicker().setMinDate(yearStart.getTimeInMillis());
            dpStart.getDatePicker().setMaxDate(current.getTimeInMillis());
            dpStart.show();
        });

        btnEnd.setOnClickListener(v -> {
            if (startCal == null) {
                Toast.makeText(this, "Please select Start Date first", Toast.LENGTH_SHORT).show();
                return;
            }
            DatePickerDialog dpEnd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                Calendar chosen = Calendar.getInstance();
                chosen.set(year, month, dayOfMonth);
                if (chosen.before(startCal) || chosen.after(current)) {
                    Toast.makeText(this, "End date must be after start date and not in future.", Toast.LENGTH_SHORT).show();
                    return;
                }
                endCal = chosen;
                btnEnd.setText("End: " + iso.format(endCal.getTime()));
            }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH));

            dpEnd.getDatePicker().setMinDate(startCal.getTimeInMillis());
            dpEnd.getDatePicker().setMaxDate(current.getTimeInMillis());
            dpEnd.show();
        });

        dialog.show();
    }

    private boolean areSelectionsValid() {
        if (spinnerClass.getSelectedItem() == null || spinnerClass.getSelectedItem().toString().equals("Select Class")) {
            Toast.makeText(this, "Please select a Class", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerDate.getSelectedItem() == null || startCal == null || endCal == null) {
            Toast.makeText(this, "Please select a Date range", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void generateReport() {
        if (!areSelectionsValid()) return;

        String className = spinnerClass.getSelectedItem().toString();
        String start = iso.format(startCal.getTime());
        String end = iso.format(endCal.getTime());

        dbHelper.getClassReport(className, start, end, report -> {
            reportList.clear();
            if (report != null) reportList.addAll(report);

            // ---------- CALCULATE WORKING DAYS ----------
            dbHelper.getWorkingDaysForClass(className, start, end, workingDays -> {
                tvWorkingDays.setText("Total Working Days: " + workingDays);

                // ---------- CALCULATE AVERAGE PERCENTAGE ----------
                double avg = 0;
                for (ClassReportItem i : reportList) avg += i.getPercentage();
                avg = reportList.isEmpty() ? 0 : avg / reportList.size();
                tvAvgPercentage.setText(String.format(Locale.getDefault(), "Average: %.2f%%", avg));

                // Make views visible
                adapter.notifyDataSetChanged();
                tvWorkingDays.setVisibility(View.VISIBLE);
                tvAvgPercentage.setVisibility(View.VISIBLE);
                rvReport.setVisibility(View.VISIBLE);
                findViewById(R.id.layoutHeaderRow).setVisibility(View.VISIBLE);
            });
        });
    }

    private void showExportOptions() {
        if (!areSelectionsValid() || reportList.isEmpty()) return;

        final String[] opts = {"Export as PDF", "Export as Excel (CSV)"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Export")
                .setItems(opts, (dialog, which) -> {
                    String className = spinnerClass.getSelectedItem().toString();
                    String start = iso.format(startCal.getTime());
                    String end = iso.format(endCal.getTime());

                    dbHelper.getWorkingDaysForClass(className, start, end, workingDays -> {
                        if (which == 0) { // PDF
                            File pdf = ExportHelper.createPdf(
                                    this,
                                    "Class Report - " + className,
                                    "Period: " + start + " to " + end + " | Working days: " + workingDays,
                                    reportList
                            );
                            if (pdf != null) ExportHelper.openFile(this, pdf);
                            else Toast.makeText(this, "PDF export failed", Toast.LENGTH_SHORT).show();
                        } else { // CSV
                            String filename = "ClassReport_" + className + "_" + System.currentTimeMillis() + ".csv";
                            File csv = ExportHelper.createCsv(
                                    this,
                                    filename,
                                    className,
                                    start,
                                    end,
                                    workingDays,
                                    reportList
                            );
                            if (csv != null) ExportHelper.openFile(this, csv);
                            else Toast.makeText(this, "CSV export failed", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).show();
    }
}
