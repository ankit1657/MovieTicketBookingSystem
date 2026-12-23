package com.MovieTicket.MovieTicketBookingSystem.Service;


import com.MovieTicket.MovieTicketBookingSystem.Entity.BookingEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class EmailService {

    private final JavaMailSender javaMailSender;

    @Async
    public void sendBookingConfirmationEmail(String toEmail, BookingEntity booking){

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Ticket Confirmed! - " + booking.getSeat().getShow().getMovie().getTitle());
            message.setText(
                    "Hi " + booking.getUser().getUserName() + ",\n\n" +
                            "Your movie ticket is CONFIRMED!\n\n" +
                            "Movie: " + booking.getSeat().getShow().getMovie().getTitle() + "\n" +
                            "Theater: " + booking.getSeat().getShow().getTheaterName() + "\n" +
                            "Seat: " + booking.getSeat().getSeatNumber() + "\n" +
                            "Amount Paid: Rs. " + booking.getAmountPaid() + "\n" +
                            "Transaction ID: " + booking.getTransactionId() + "\n" +
                            "Booking Time: " + booking.getBookingTime() + "\n\n" +
                            "Enjoy your show!"
            );

            javaMailSender.send(message);
            System.out.println("Confirmation email sent to: " + toEmail);
        }
        catch (Exception e) {
            System.err.println("Failed to send confirmation email: " + e.getMessage());
        }
    }

    @Async
    public void sendBookingCancellationEmail(String toEmail, BookingEntity booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Ticket Cancelled & Refunded - " + booking.getSeat().getShow().getMovie().getTitle());
            message.setText(
                    "Hi " + booking.getUser().getUserName() + ",\n\n" +
                            "Your booking has been CANCELLED and your refund has been initiated.\n\n" +
                            "Movie: " + booking.getSeat().getShow().getMovie().getTitle() + "\n" +
                            "Seat: " + booking.getSeat().getSeatNumber() + "\n" +
                            "Refund Amount: Rs. " + booking.getAmountPaid() + "\n" +
                            "Transaction ID: " + booking.getTransactionId() + "\n\n" +
                            "Hope to see you again soon!"
            );

            javaMailSender.send(message);
            System.out.println("Cancellation email sent to: " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send cancellation email: " + e.getMessage());
        }
    }



}
