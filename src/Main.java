import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TheatreService service = new TheatreService();

        System.out.println("Welcome to PLUSH CINEMAS, CHENNAI");
        service.start(sc);

        sc.close();
    }
}
