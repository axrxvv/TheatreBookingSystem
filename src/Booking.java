import java.io.*;
import java.time.LocalDateTime;
import java.util.List;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class Booking {
    private String bookingId;
    private Movie movie;
    private ShowTime showTime;
    private int ticketCount;
    private PaymentMethod paymentMethod;
    private boolean paid;
    private double totalAmount;
    private List<String> seats;

    public Booking(String bookingId, Movie movie, ShowTime showTime, int ticketCount,
                   PaymentMethod paymentMethod, boolean paid, double totalAmount, List<String> seats) {
        this.bookingId = bookingId;
        this.movie = movie;
        this.showTime = showTime;
        this.ticketCount = ticketCount;
        this.paymentMethod = paymentMethod;
        this.paid = paid;
        this.totalAmount = totalAmount;
        this.seats = seats;
    }

    public String getBookingId() { return bookingId; }
    public Movie getMovie() { return movie; }
    public ShowTime getShowTime() { return showTime; }
    public boolean isPaid() { return paid; }

    public void saveTicketAsPDF() {
        try {
            new File("tickets").mkdirs();
            String fileName = "tickets/" + bookingId + ".pdf";

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            Font headerFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD);
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            Paragraph cinemaHeader = new Paragraph("PLUSH CINEMAS, CHENNAI", headerFont);
            cinemaHeader.setAlignment(Element.ALIGN_CENTER);
            document.add(cinemaHeader);

            document.add(new Paragraph("\n"));

            String posterPath = "posters/" + movie.getTitle().split("\\[")[0].split("\\(")[0].trim() + ".jpg";
            try {
                Image poster = Image.getInstance(posterPath);
                poster.scaleToFit(200, 280);
                poster.setAlignment(Element.ALIGN_CENTER);
                document.add(poster);
            } catch (Exception e) {
                document.add(new Paragraph("[Poster Not Found]\n", normalFont));
            }

            document.add(new Paragraph(movie.getTitle(), titleFont));
            document.add(new Paragraph("Showtime: " + showTime.getTime(), normalFont));
            document.add(new Paragraph("Screen: " + showTime.getScreen(), normalFont));
            document.add(new Paragraph("Seats: " + String.join(", ", seats), boldFont));
            document.add(new Paragraph("Tickets: " + ticketCount, normalFont));
            document.add(new Paragraph("Payment: " + paymentMethod, normalFont));
            document.add(new Paragraph("Status: " + (paid ? "PAID" : "NOT PAID"), boldFont));
            document.add(new Paragraph("Total: ₹" + totalAmount, boldFont));
            document.add(new Paragraph("\nGenerated: " + LocalDateTime.now(), normalFont));

            String qrData = bookingId + " | " + movie.getTitle() + " | " + showTime.getTime() + " | Seats: " + seats;
            BitMatrix bitMatrix = new QRCodeWriter().encode(qrData, BarcodeFormat.QR_CODE, 200, 200);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "png", baos);
            Image qrCode = Image.getInstance(baos.toByteArray());
            qrCode.setAlignment(Element.ALIGN_CENTER);
            document.add(qrCode);
            document.close();
            System.out.println("PDF Ticket saved at: " + fileName);

        } catch (Exception e) {
            System.out.println("Error generating ticket: " + e.getMessage());
        }
    }
}
