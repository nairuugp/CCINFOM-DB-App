package ui;

public class Choice {

    private final int id;
    private final String label;
    private final Object data;

    public Choice(int id, String label) {
        this(id, label, null);
    }

    public Choice(int id, String label, Object data) {
        this.id = id;
        this.label = label;
        this.data = data;
    }

    public int getId() {
        return id;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return label;
    }
}
