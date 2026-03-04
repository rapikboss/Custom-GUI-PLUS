package rapik.customgui.hud.setting;

public class GridSetting extends Setting {
    public final int size;
    public boolean[][] grid;

    public GridSetting(String name, int size) {
        super(name);
        this.size = size;
        this.grid = new boolean[size][size];
    }

    public void setPixel(int x, int y, boolean value) {
        if (x >= 0 && x < size && y >= 0 && y < size) {
            grid[x][y] = value;
        }
    }

    public boolean getPixel(int x, int y) {
        if (x >= 0 && x < size && y >= 0 && y < size) {
            return grid[x][y];
        }
        return false;
    }

    public void clear() {
        this.grid = new boolean[size][size];
    }
}
