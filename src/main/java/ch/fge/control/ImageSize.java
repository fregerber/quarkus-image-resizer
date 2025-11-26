package ch.fge.control;

public enum ImageSize {
    SMALL(100, 50),
    MEDIUM(200, 100),
    LARGE(400, 200);

    private final int width;
    private final int height;

    ImageSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
