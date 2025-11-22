package com.example.attendancemanagementsystem;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.se.omapi.Session;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class a0_menu extends LinearLayout {

    private TextView tvHome, tvLogout;
    SessionManager session;

    @SuppressLint("ClickableViewAccessibility")
    public a0_menu(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Inflate renamed layout
        LayoutInflater.from(context).inflate(R.layout.a0_menu, this, true);

        tvHome = findViewById(R.id.tvHome);
        tvLogout = findViewById(R.id.tvLogout);
        session = new SessionManager(this.getContext());
        String User_Name = session.getUserName();
        Activity activity = (Activity) context;
        String activityName = activity.getClass().getSimpleName();

        boolean isMainPage = activityName.equals("a2_admin_page") ||
                activityName.equals("a1_main_page");

        // Configure text and visibility
        if (activityName.equals("a2_admin_page")) {
            tvHome.setText("Hello, "+User_Name);
            tvLogout.setVisibility(VISIBLE);
        } else if (activityName.equals("a1_main_page")) {
            tvHome.setText("Hello, "+User_Name);
            tvLogout.setVisibility(VISIBLE);
        } else {
            tvHome.setText("Home");
            tvLogout.setVisibility(GONE);
        }

        // Disable interaction for main page greetings
        if (isMainPage) {
            tvHome.setEnabled(false);
            tvHome.setClickable(false);
        } else {
            tvHome.setOnClickListener(v -> {
                Intent intent;
                if(session.isAdmin()){
                    intent = new Intent(context, a2_admin_page.class);
                }
                else {
                    intent = new Intent(context, a1_main_page.class);
                }
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                context.startActivity(intent);
            });
        }

        // Logout logic
        tvLogout.setOnClickListener(v -> {
            Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(context, a0_login_page.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        });

        // Hover underline effect for Logout
        tvLogout.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_HOVER_ENTER:
                    tvLogout.setPaintFlags(tvLogout.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_HOVER_EXIT:
                    tvLogout.setPaintFlags(tvLogout.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
                    break;
            }
            return false;
        });
    }
}
