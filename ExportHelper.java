package com.example.attendancemanagementsystem;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Locale;

public class ExportHelper {

    public static File createPdf(Context ctx, String title, String subtitle, List<ClassReportItem> rows) {
        try {
            PdfDocument document = new PdfDocument();
            Paint paint = new Paint();
            Paint bold = new Paint();
            bold.setFakeBoldText(true);
            bold.setColor(Color.BLACK);
            paint.setColor(Color.BLACK);

            int pageWidth = 595;
            int pageHeight = 842;
            int marginTop = 50;
            int y = marginTop;

            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            // Title
            paint.setTextSize(18f);
            bold.setTextSize(18f);
            canvas.drawText(title, 20, y, bold);
            y += 25;
            paint.setTextSize(14f);
            canvas.drawText(subtitle, 20, y, paint);
            y += 25;

            // Column positions
            int xRoll = 20;
            int xName = 100;
            int xPresent = 350;
            int xAbsent = 420;
            int xPerc = 490;

            // Header
            paint.setTextSize(14f);
            bold.setTextSize(14f);
            canvas.drawText("Roll", xRoll, y, bold);
            canvas.drawText("Student", xName, y, bold);
            canvas.drawText("Present", xPresent, y, bold);
            canvas.drawText("Absent", xAbsent, y, bold);
            canvas.drawText("%", xPerc, y, bold);
            y += 20;

            boolean shade = false;

            for (ClassReportItem r : rows) {
                if (y > pageHeight - 60) {
                    document.finishPage(page);
                    pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, document.getPages().size() + 1).create();
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = marginTop;
                }

                // Alternating row shading
                if (shade) {
                    Paint bg = new Paint();
                    bg.setColor(Color.parseColor("#f0f0f0"));
                    canvas.drawRect(15, y - 14, pageWidth - 15, y + 4, bg);
                }
                shade = !shade;

                canvas.drawText(r.getRollNo(), xRoll, y, paint);
                canvas.drawText(r.getName(), xName, y, paint);
                canvas.drawText(String.valueOf(r.getPresentDays()), xPresent, y, paint);
                canvas.drawText(String.valueOf(r.getAbsentDays()), xAbsent, y, paint);
                canvas.drawText(String.format(Locale.getDefault(), "%.2f%%", r.getPercentage()), xPerc, y, paint);

                y += 20;
            }

            document.finishPage(page);

            File dir = new File(ctx.getExternalFilesDir(null), "reports");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "ClassReport_" + System.currentTimeMillis() + ".pdf");
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            document.close();
            fos.close();
            return file;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static File createCsv(Context ctx, String filename, String className, String startDate, String endDate, int workingDays, List<ClassReportItem> rows) {
        try {
            File dir = new File(ctx.getExternalFilesDir(null), "reports");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, filename);

            StringBuilder sb = new StringBuilder();
            sb.append("Class,").append(className).append("\n");
            sb.append("Period,").append(startDate).append(" to ").append(endDate).append("\n");
            sb.append("Working Days,").append(workingDays).append("\n\n");

            sb.append("Roll,Student,Present,Absent,Percentage\n");

            for (ClassReportItem r : rows) {
                sb.append("\"").append(r.getRollNo().replace("\"", "\"\"")).append("\",")
                        .append("\"").append(r.getName().replace("\"", "\"\"")).append("\",")
                        .append(r.getPresentDays()).append(",")
                        .append(r.getAbsentDays()).append(",")
                        .append(String.format(Locale.getDefault(), "%.2f%%", r.getPercentage()))
                        .append("\n");
            }

            FileOutputStream fos = new FileOutputStream(file);
            fos.write(sb.toString().getBytes());
            fos.close();

            return file;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void openFile(Context ctx, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".provider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String mime = "*/*";

            if (file.getName().toLowerCase().endsWith(".pdf")) mime = "application/pdf";
            if (file.getName().toLowerCase().endsWith(".csv")) mime = "text/csv";

            intent.setDataAndType(uri, mime);
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(ctx, "Error opening file", Toast.LENGTH_SHORT).show();
        }
    }
}
