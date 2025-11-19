public class ShowTime {
    private String time;
    private String screen;
    private double price;

    public ShowTime(String time, String screen, double price) {
        this.time = time;
        this.screen = screen;
        this.price = price;
    }

    public String getTime() { return time; }
    public String getScreen() { return screen; }
    public double getPrice() { return price; }
}
