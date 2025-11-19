import java.util.*;

public class TheatreService {
    private List<Movie> movies = new ArrayList<>();
    private List<Booking> bookingHistory = new ArrayList<>();
    private int plushPoints = 0;

    public TheatreService() {
        movies = createMovieList();
    }

    public void start(Scanner sc) {
        while (true) {
            System.out.println("\n===== PLUSH CINEMAS BOOKING =====");
            System.out.println("1. Movies");
            System.out.println("2. Booking History");
            System.out.println("3. Plush Points");
            System.out.println("4. Log Out");
            System.out.print("Enter choice: ");
            int choice = safeIntInput(sc);
            sc.nextLine();

            switch (choice) {
                case 1: startBooking(sc); break;
                case 2: showBookingHistory(); break;
                case 3: managePlushPoints(sc); break;
                case 4:
                    System.out.println("👋 Exiting... Have a great day!");
                    return;
                default: System.out.println("❌ Invalid choice.");
            }
        }
    }

    public void startBooking(Scanner sc) {
        Movie selectedMovie = selectMovie(sc);
        if (selectedMovie == null) return;

        ShowTime selectedShowTime = selectShowTime(sc, selectedMovie);
        if (selectedShowTime == null) return;

        System.out.print("Enter number of tickets: ");
        int ticketCount = safeIntInput(sc);
        sc.nextLine();

        List<String> seats = selectSeats(sc, ticketCount);
        double totalAmount = selectedShowTime.getPrice() * ticketCount;

        PaymentMethod paymentMethod = askPaymentMethod(sc, totalAmount);
        boolean isPaid = paymentMethod != PaymentMethod.PAY_AT_COUNTER;

        if (paymentMethod == PaymentMethod.PLUSH_POINTS) {
            plushPoints -= (int) totalAmount;
        }

        if (isPaid) System.out.println("🎉 Payment successful!");
        else System.out.println("⚠ Reserved, pay at counter.");

        plushPoints += ticketCount * 10; // rewards

        Booking booking = new Booking(
                generateBookingId(), selectedMovie, selectedShowTime,
                ticketCount, paymentMethod, isPaid, totalAmount, seats
        );

        bookingHistory.add(booking);
        booking.saveTicketAsPDF();
    }

    private Movie selectMovie(Scanner sc) {
        System.out.println("\n🎬 Available Movies:");
        for (Movie movie : movies) System.out.println("• " + movie.getTitle());

        System.out.print("Enter movie name: ");
        String input = sc.nextLine().toLowerCase();

        return movies.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(input))
                .findFirst()
                .orElse(null);
    }

    private ShowTime selectShowTime(Scanner sc, Movie movie) {
        System.out.println("\n🕒 Showtimes:");
        for (ShowTime st : movie.getShowTimes()) System.out.println("• " + st.getTime());

        System.out.print("Enter showtime (e.g., 3:45 PM): ");
        String input = sc.nextLine().toLowerCase();

        return movie.getShowTimes().stream()
                .filter(st -> st.getTime().toLowerCase().contains(input))
                .findFirst()
                .orElse(null);
    }

    private List<String> selectSeats(Scanner sc, int count) {
        List<String> selected = new ArrayList<>();
        System.out.println("\n🎟 Seat Selection");
        for (char row = 'A'; row <= 'P'; row++) {
            for (int i = 1; i <= 34; i++) System.out.print(row + "" + i + " ");
            System.out.println();
        }

        while (selected.size() < count) {
            System.out.print("Enter seat " + (selected.size() + 1) + "/" + count + ": ");
            String seat = sc.nextLine().toUpperCase();

            if (!seat.matches("[A-P]([1-9]|[12][0-9]|3[0-4])")) {
                System.out.println("❌ Invalid seat.");
                continue;
            }
            selected.add(seat);
        }
        return selected;
    }

    private PaymentMethod askPaymentMethod(Scanner sc, double amount) {
        System.out.println("\n💳 Payment Options:");
        System.out.println("1. UPI");
        System.out.println("2. Pay at Counter");
        System.out.println("3. Plush Points (" + plushPoints + " available)");
        System.out.print("Choose: ");

        int choice = safeIntInput(sc);

        if (choice == 3 && plushPoints < amount) {
            System.out.println("❌ Insufficient points.");
            return askPaymentMethod(sc, amount);
        }
        return switch (choice) {
            case 1 -> PaymentMethod.UPI;
            case 2 -> PaymentMethod.PAY_AT_COUNTER;
            case 3 -> PaymentMethod.PLUSH_POINTS;
            default -> askPaymentMethod(sc, amount);
        };
    }

    private void showBookingHistory() {
        if (bookingHistory.isEmpty()) System.out.println("📭 No bookings yet.");
        else bookingHistory.forEach(b -> System.out.println("• " + b.getBookingId() + " - " + b.getMovie().getTitle()));
    }

    private void managePlushPoints(Scanner sc) {
        while (true) {
            System.out.println("\n⭐ Plush Points");
            System.out.println("Balance: " + plushPoints);
            System.out.println("1. Add Points");
            System.out.println("2. Back");
            System.out.print("Enter choice: ");

            int ch = safeIntInput(sc);
            if (ch == 1) {
                System.out.print("Enter points: ");
                plushPoints += safeIntInput(sc);
            } else break;
        }
    }

    private int safeIntInput(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Enter number: ");
            sc.next();
        }
        return sc.nextInt();
    }

    private String generateBookingId() {
        return "BK" + (int) (Math.random() * 900000 + 100000);
    }

    public List<Movie> createMovieList() {
    List<Movie> list = new ArrayList<>();

    Movie m1 = new Movie("Predator Badlands [3D English] (U/A 16+)");
    m1.addShowTime(new ShowTime("11:30 AM", "AUDI 1 - IMAX", 460));
    m1.addShowTime(new ShowTime("2:00 PM", "AUDI 1 - IMAX", 460));
    m1.addShowTime(new ShowTime("7:30 PM", "AUDI 1 - IMAX", 460));

    Movie m2 = new Movie("The Running Man [English] (A)");
    m2.addShowTime(new ShowTime("4:30 PM", "AUDI 1 - IMAX", 410));
    m2.addShowTime(new ShowTime("10:10 PM", "AUDI 1 - IMAX", 410));
    m2.addShowTime(new ShowTime("10:25 PM", "AUDI 4 - STREAK", 210.98));

    Movie m3 = new Movie("Aan Paavam Pollathathu [Tamil] (U/A 13+)");
    m3.addShowTime(new ShowTime("11:20 AM", "AUDI 2 - WEAVE (ATMOS)", 183.80));
    m3.addShowTime(new ShowTime("2:40 PM", "AUDI 2 - WEAVE (ATMOS)", 183.80));
    m3.addShowTime(new ShowTime("6:15 PM", "AUDI 2 - WEAVE (ATMOS)", 183.80));
    m3.addShowTime(new ShowTime("9:30 PM", "AUDI 2 - WEAVE (ATMOS)", 183.80));

    Movie m4 = new Movie("Kaantha (U/A 13+) [Tamil]");
    m4.addShowTime(new ShowTime("12:15 PM", "AUDI 3 - EPIQ", 300));
    m4.addShowTime(new ShowTime("3:45 PM", "AUDI 3 - EPIQ", 300));
    m4.addShowTime(new ShowTime("7:15 PM", "AUDI 3 - EPIQ", 300));
    m4.addShowTime(new ShowTime("10:45 PM", "AUDI 3 - EPIQ", 300));

    m4.addShowTime(new ShowTime("12:10 PM", "AUDI 5 - JIGSAW", 183.80));
    m4.addShowTime(new ShowTime("3:40 PM", "AUDI 5 - JIGSAW", 183.80));
    m4.addShowTime(new ShowTime("7:10 PM", "AUDI 5 - JIGSAW", 183.80));
    m4.addShowTime(new ShowTime("10:40 PM", "AUDI 5 - JIGSAW", 183.80));

    m4.addShowTime(new ShowTime("3:05 PM", "AUDI 6 - GOLD", 441.54));
    m4.addShowTime(new ShowTime("7:00 PM", "AUDI 6 - GOLD", 441.54));

    Movie m5 = new Movie("Dude (U/A 16+) [Tamil]");
    m5.addShowTime(new ShowTime("11:25 AM", "AUDI 4 - STREAK (DOLBY 7.1)", 122.17));

    Movie m6 = new Movie("Bison Kaalamaadan [Tamil] (U/A 16+)");
    m6.addShowTime(new ShowTime("3:15 PM", "AUDI 4 - STREAK (DOLBY 7.1)", 122.17));
    m6.addShowTime(new ShowTime("6:50 PM", "AUDI 4 - STREAK (DOLBY 7.1)", 122.17));

    Movie m7 = new Movie("The Girlfriend [Telugu] (U/A 13+)");
    m7.addShowTime(new ShowTime("12:10 PM", "AUDI 6 - GOLD", 441.54));
    m7.addShowTime(new ShowTime("7:10 PM", "AUDI 6 - GOLD", 441.54));

    Movie m8 = new Movie("Now You See Me: Now You Don't [English] (U/A 16+)");
    m8.addShowTime(new ShowTime("11:45 AM", "AUDI 7 - KITES (DOLBY 7.1)", 210.98));
    m8.addShowTime(new ShowTime("6:30 PM", "AUDI 7 - KITES (DOLBY 7.1)", 210.98));

    Movie m9 = new Movie("Aaromaley (U/A 13+) [Tamil]");
    m9.addShowTime(new ShowTime("2:45 PM", "AUDI 7 - KITES (DOLBY 7.1)", 183.80));
    m9.addShowTime(new ShowTime("10:30 PM", "AUDI 7 - KITES (DOLBY 7.1)", 183.80));

    Movie m10 = new Movie("Spider-Man [English] (13+)");
    m10.addShowTime(new ShowTime("11:45 AM", "AUDI 8 - SPOT", 133.53));

    Movie m11 = new Movie("Spider-Man 2 [English] (13+)");
    m11.addShowTime(new ShowTime("3:05 PM", "AUDI 8 - SPOT", 133.53));

    Movie m12 = new Movie("Spider-Man 3 [English] (13+)");
    m12.addShowTime(new ShowTime("6:30 PM", "AUDI 8 - SPOT", 133.53));

    Movie m13 = new Movie("Nuremberg [English] (U/A 16+)");
    m13.addShowTime(new ShowTime("9:55 PM", "AUDI 8 - SPOT", 210.98));

    Movie m14 = new Movie("De De Pyaar De 2 [Hindi] (U/A 13+)");
    m14.addShowTime(new ShowTime("12:10 PM", "AUDI 9 - FRAME (ATMOS)", 202.47));
    m14.addShowTime(new ShowTime("3:40 PM", "AUDI 9 - FRAME (ATMOS)", 202.47));
    m14.addShowTime(new ShowTime("7:00 PM", "AUDI 9 - FRAME (ATMOS)", 202.47));
    m14.addShowTime(new ShowTime("10:15 PM", "AUDI 9 - FRAME (ATMOS)", 202.47));

    Movie m15 = new Movie("Om Shanti Om [Hindi] (U/A)");
    m15.addShowTime(new ShowTime("11:10 AM", "AUDI 10 - CARVE", 155.70));

    Movie m16 = new Movie("Dil Se.. [Hindi] (A)");
    m16.addShowTime(new ShowTime("2:25 PM", "AUDI 10 - CARVE", 155.70));

    Movie m17 = new Movie("Main Hoon Na [Hindi] (U)");
    m17.addShowTime(new ShowTime("5:50 PM", "AUDI 10 - CARVE", 155.70));

    Movie m18 = new Movie("Devdas [Hindi] (U)");
    m18.addShowTime(new ShowTime("9:15 PM", "AUDI 10 - CARVE", 155.70));

    Movie m19 = new Movie("Inception [English] (13+)");
    m19.addShowTime(new ShowTime("11:05 AM", "AUDI 11 - BLUSH", 133.53));

    Movie m20 = new Movie("Interstellar [English] (13+)");
    m20.addShowTime(new ShowTime("2:30 PM", "AUDI 11 - BLUSH", 133.53));

    Movie m21 = new Movie("Avatar [English] (U/A)");
    m21.addShowTime(new ShowTime("5:35 PM", "AUDI 11 - BLUSH", 133.53));

    Movie m22 = new Movie("Fight Club [English] (A)");
    m22.addShowTime(new ShowTime("9:20 PM", "AUDI 11 - BLUSH", 133.53));

    list.addAll(Arrays.asList(m1, m2, m3, m4, m5, m6, m7, m8, m9, m10,
                              m11, m12, m13, m14, m15, m16, m17, m18,
                              m19, m20, m21, m22));

    return list;
}
}