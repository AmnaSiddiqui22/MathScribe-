package com.example.mathscribe;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.util.ArrayList;

public class DrawingView extends View {
    private Paint currentPaint; // Paint for drawing
    private Path currentPath; // Current path being drawn
    private ArrayList<DrawnPath> drawnPaths = new ArrayList<>(); // List of drawn paths
    private boolean isEraser = false; // Flag to check if eraser mode is active
    private Bitmap backgroundBitmap; // For loading an existing drawing

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaint();
    }

    private void initPaint() {
        currentPaint = new Paint();
        currentPaint.setColor(0xFF000000); // Default color: Black
        currentPaint.setStyle(Paint.Style.STROKE);
        currentPaint.setStrokeWidth(8); // Default stroke width
        currentPaint.setAntiAlias(true);
        currentPaint.setDither(true);
        currentPath = new Path();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw the background bitmap if loaded
        if (backgroundBitmap != null) {
            canvas.drawBitmap(backgroundBitmap, 0, 0, null);
        }

        // Draw all saved paths
        for (DrawnPath dp : drawnPaths) {
            canvas.drawPath(dp.path, dp.paint);
        }

        // Draw the current path
        canvas.drawPath(currentPath, currentPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                currentPath.moveTo(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                currentPath.lineTo(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                // Save the current path and its paint to the list
                drawnPaths.add(new DrawnPath(currentPath, new Paint(currentPaint)));
                currentPath = new Path(); // Reset for the next drawing
                invalidate();
                break;
        }
        return true;
    }

    public void clear() {
        drawnPaths.clear();
        backgroundBitmap = null; // Clear background bitmap
        invalidate();
    }

    public void undo() {
        if (!drawnPaths.isEmpty()) {
            drawnPaths.remove(drawnPaths.size() - 1);
            invalidate();
        }
    }

    // Method to set the paint color
    public void setPaintColor(int color) {
        currentPaint.setColor(color);
        currentPaint.setStrokeWidth(isEraser ? 40 : 8); // Adjust stroke width based on mode
    }

    // Enable or disable eraser mode
    public void setEraserMode(boolean eraserMode) {
        isEraser = eraserMode;
        if (isEraser) {
            currentPaint.setColor(0xFFFFFFFF); // White color for erasing
            currentPaint.setStrokeWidth(40); // Larger stroke for erasing
        } else {
            currentPaint.setStrokeWidth(8); // Default stroke width
        }
    }

    // Inner class to hold a path and its corresponding paint
    private static class DrawnPath {
        Path path;
        Paint paint;

        DrawnPath(Path path, Paint paint) {
            this.path = path;
            this.paint = paint;
        }
    }

    // Method to get the current drawing as a bitmap
    public Bitmap getBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        draw(canvas); // Render the view onto the canvas
        return bitmap;
    }

    // Static method to load a bitmap into the DrawingView
    public static void setBitmapFromPath(Context context, DrawingView drawingView, String path) {
        Bitmap bitmap = BitmapFactory.decodeFile(path);
        if (bitmap != null) {
            // Make the bitmap mutable
            Bitmap mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);

            // Set the mutable bitmap as the background
            drawingView.setBackgroundBitmap(mutableBitmap);
        } else {
            Toast.makeText(context, "Failed to load drawing!", Toast.LENGTH_SHORT).show();
        }
    }

    // Method to set a bitmap as the background
    public void setBackgroundBitmap(Bitmap bitmap) {
        backgroundBitmap = bitmap;
        invalidate(); // Refresh the view to display the new background
    }
}
