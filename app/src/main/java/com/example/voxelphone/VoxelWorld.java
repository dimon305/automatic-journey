package com.example.voxelphone;

public final class VoxelWorld {
    public static final int SIZE = 8;
    public static final int MAX_HEIGHT = 5;

    private final int[][] heights = new int[SIZE][SIZE];

    public VoxelWorld() {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                int distance = Math.abs(x - 3) + Math.abs(y - 3);
                heights[x][y] = distance <= 1 ? 3 : distance <= 3 ? 2 : 1;
            }
        }
    }

    public int getHeight(int x, int y) {
        return heights[x][y];
    }

    public boolean breakBlock(int x, int y) {
        if (!isInside(x, y) || heights[x][y] == 0) {
            return false;
        }
        heights[x][y]--;
        return true;
    }

    public boolean placeBlock(int x, int y) {
        if (!isInside(x, y) || heights[x][y] >= MAX_HEIGHT) {
            return false;
        }
        heights[x][y]++;
        return true;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }
}
