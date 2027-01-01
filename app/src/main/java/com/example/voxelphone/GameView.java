package com.example.voxelphone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

public final class GameView extends View {
    private static final int MODE_BREAK = 0;
    private static final int MODE_PLACE = 1;

    private final VoxelWorld world = new VoxelWorld();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF breakButton = new RectF();
    private final RectF placeButton = new RectF();
    private final RenderedColumn[] renderedColumns =
            new RenderedColumn[VoxelWorld.SIZE * VoxelWorld.SIZE];
    private final float density;
    private final int touchSlop;

    private float tileWidth;
    private float tileHeight;
    private float blockHeight;
    private float originX;
    private float originY;
    private int renderedCount;
    private int mode = MODE_BREAK;
    private float downX;
    private float downY;
    private boolean moved;

    public GameView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        updateMetrics(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        updateMetrics(getWidth(), getHeight());
        canvas.drawColor(Color.rgb(135, 206, 235));
        drawWorld(canvas);
        drawUi(canvas);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                moved = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                if (dx * dx + dy * dy > touchSlop * touchSlop) {
                    moved = true;
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!moved) {
                    performClick();
                    handleTap(event.getX(), event.getY());
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void updateMetrics(int width, int height) {
        float margin = 16 * density;
        float gap = 12 * density;
        float buttonHeight = 56 * density;
        breakButton.set(
                margin,
                height - margin - buttonHeight,
                width / 2f - gap / 2f,
                height - margin);
        placeButton.set(
                width / 2f + gap / 2f,
                height - margin - buttonHeight,
                width - margin,
                height - margin);
        tileWidth = Math.min(width / 9f, height / 8f);
        tileHeight = tileWidth / 2f;
        blockHeight = tileWidth / 3f;
        originX = width / 2f;
        originY = height * 0.27f;
    }

    private void drawWorld(Canvas canvas) {
        renderedCount = 0;
        int maxSum = (VoxelWorld.SIZE - 1) * 2;
        for (int sum = 0; sum <= maxSum; sum++) {
            for (int x = 0; x < VoxelWorld.SIZE; x++) {
                int y = sum - x;
                if (y < 0 || y >= VoxelWorld.SIZE) {
                    continue;
                }
                float screenX = originX + (x - y) * tileWidth / 2f;
                float baseY = originY + (x + y) * tileHeight / 2f;
                int height = world.getHeight(x, y);
                float topY = baseY - height * blockHeight;
                RenderedColumn column = new RenderedColumn(x, y, screenX, topY);
                renderedColumns[renderedCount++] = column;
                drawColumn(canvas, column, baseY, height);
            }
        }
    }

    private void drawColumn(Canvas canvas, RenderedColumn column, float baseY, int height) {
        float halfWidth = tileWidth / 2f;
        float halfHeight = tileHeight / 2f;
        float screenX = column.screenX;
        float topY = column.screenY;

        if (height == 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(55, 71, 45));
            diamondPath(screenX, baseY);
            canvas.drawPath(path, paint);
            return;
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(121, 85, 54));
        path.reset();
        path.moveTo(screenX - halfWidth, topY);
        path.lineTo(screenX, topY + halfHeight);
        path.lineTo(screenX, baseY + halfHeight);
        path.lineTo(screenX - halfWidth, baseY);
        path.close();
        canvas.drawPath(path, paint);

        paint.setColor(Color.rgb(98, 67, 43));
        path.reset();
        path.moveTo(screenX, topY + halfHeight);
        path.lineTo(screenX + halfWidth, topY);
        path.lineTo(screenX + halfWidth, baseY);
        path.lineTo(screenX, baseY + halfHeight);
        path.close();
        canvas.drawPath(path, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, density));
        paint.setColor(Color.rgb(82, 55, 35));
        for (int level = 1; level < height; level++) {
            float offset = level * blockHeight;
            canvas.drawLine(
                    screenX - halfWidth,
                    topY + offset,
                    screenX,
                    topY + halfHeight + offset,
                    paint);
            canvas.drawLine(
                    screenX,
                    topY + halfHeight + offset,
                    screenX + halfWidth,
                    topY + offset,
                    paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor((column.x + column.y) % 3 == 0
                ? Color.rgb(104, 169, 72)
                : Color.rgb(91, 150, 62));
        diamondPath(screenX, topY);
        canvas.drawPath(path, paint);
    }

    private void diamondPath(float screenX, float screenY) {
        float halfWidth = tileWidth / 2f;
        float halfHeight = tileHeight / 2f;
        path.reset();
        path.moveTo(screenX, screenY - halfHeight);
        path.lineTo(screenX + halfWidth, screenY);
        path.lineTo(screenX, screenY + halfHeight);
        path.lineTo(screenX - halfWidth, screenY);
        path.close();
    }

    private void drawUi(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(false);
        paint.setTextSize(18 * density);
        paint.setColor(Color.rgb(33, 50, 60));
        canvas.drawText(
                "Тапните по верхней грани блока",
                16 * density,
                32 * density,
                paint);

        String modeText = mode == MODE_BREAK ? "Режим: ломать" : "Режим: строить";
        canvas.drawText(
                modeText,
                16 * density,
                breakButton.top - 12 * density,
                paint);

        drawButton(canvas, breakButton, "Ломать", Color.rgb(178, 74, 60));
        drawButton(canvas, placeButton, "Строить", Color.rgb(74, 138, 74));
    }

    private void drawButton(Canvas canvas, RectF button, String text, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(button, 12 * density, 12 * density, paint);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(18 * density);
        float textY = button.centerY() - (paint.ascent() + paint.descent()) / 2f;
        canvas.drawText(text, button.centerX(), textY, paint);
        paint.setTextAlign(Paint.Align.LEFT);
    }

    private void handleTap(float x, float y) {
        if (breakButton.contains(x, y)) {
            mode = MODE_BREAK;
            invalidate();
            return;
        }
        if (placeButton.contains(x, y)) {
            mode = MODE_PLACE;
            invalidate();
            return;
        }
        for (int i = renderedCount - 1; i >= 0; i--) {
            RenderedColumn column = renderedColumns[i];
            if (isInsideDiamond(x, y, column)) {
                if (mode == MODE_BREAK) {
                    world.breakBlock(column.x, column.y);
                } else {
                    world.placeBlock(column.x, column.y);
                }
                invalidate();
                return;
            }
        }
    }

    private boolean isInsideDiamond(float x, float y, RenderedColumn column) {
        float halfWidth = tileWidth / 2f;
        float halfHeight = tileHeight / 2f;
        return Math.abs(x - column.screenX) / halfWidth
                + Math.abs(y - column.screenY) / halfHeight <= 1f;
    }

    private static final class RenderedColumn {
        final int x;
        final int y;
        final float screenX;
        final float screenY;

        RenderedColumn(int x, int y, float screenX, float screenY) {
            this.x = x;
            this.y = y;
            this.screenX = screenX;
            this.screenY = screenY;
        }
    }
}
