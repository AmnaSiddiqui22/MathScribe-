package com.example.mathscribe;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private DrawingView drawingView;
    private File drawingDirectory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        setContentView(R.layout.activity_main);

        drawingView = findViewById(R.id.drawing_view);

        drawingDirectory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Drawings");
        if (!drawingDirectory.exists()) {
            drawingDirectory.mkdirs();
        }

        Button btnClear = findViewById(R.id.btn_clear);
        Button btnUndo = findViewById(R.id.btn_undo);
        Button btnEraser = findViewById(R.id.btn_eraser);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnMyFiles = findViewById(R.id.btn_my_files);
        Button btnLogout = findViewById(R.id.btn_logout); // 🔴 New logout button

        btnClear.setOnClickListener(v -> drawingView.clear());
        btnUndo.setOnClickListener(v -> drawingView.undo());
        btnEraser.setOnClickListener(v -> drawingView.setEraserMode(true));
        btnSave.setOnClickListener(v -> showSaveDialog());
        btnMyFiles.setOnClickListener(v -> showSavedFiles());

        // 🔒 Logout functionality
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clear back stack
            startActivity(intent);
            finish();
        });

        setUpColorPicker();
    }

    private void showSaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Save Drawing");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String fileName = input.getText().toString();
            if (!fileName.isEmpty()) {
                saveDrawing(fileName);
            } else {
                Toast.makeText(this, "File name cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void saveDrawing(String fileName) {
        File file = new File(drawingDirectory, fileName + ".png");

        try (FileOutputStream out = new FileOutputStream(file)) {
            Bitmap bitmap = drawingView.getBitmap();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            Toast.makeText(this, "Drawing saved as " + fileName, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Failed to save drawing!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void showSavedFiles() {
        File[] files = drawingDirectory.listFiles();
        if (files == null || files.length == 0) {
            Toast.makeText(this, "No saved files found!", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] fileNames = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            fileNames[i] = files[i].getName().replace(".png", "");
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Saved Files");
        builder.setItems(fileNames, (dialog, which) -> openDrawing(fileNames[which]));
        builder.show();
    }

    private void openDrawing(String fileName) {
        File file = new File(drawingDirectory, fileName + ".png");
        if (file.exists()) {
            DrawingView.setBitmapFromPath(this, drawingView, file.getAbsolutePath());
        } else {
            Toast.makeText(this, "File not found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void setUpColorPicker() {
        LinearLayout colorPicker = findViewById(R.id.color_picker);
        for (int i = 0; i < colorPicker.getChildCount(); i++) {
            View colorView = colorPicker.getChildAt(i);
            colorView.setOnClickListener(view -> {
                drawingView.setEraserMode(false);
                String colorTag = (String) view.getTag();
                if (colorTag != null) {
                    int color = android.graphics.Color.parseColor(colorTag);
                    drawingView.setPaintColor(color);
                }
            });
        }
    }
}
