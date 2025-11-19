import java.util.*;

public class Movie {
    private String title;
    private List<ShowTime> showTimes = new ArrayList<>();

    public Movie(String title) {
        this.title = title;
    }

    public void addShowTime(ShowTime st) {
        showTimes.add(st);
    }

    public String getTitle() { return title; }
    public List<ShowTime> getShowTimes() { return showTimes; }
}
