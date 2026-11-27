package com.library.util;

import java.io.InputStream;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailUtil {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    private static String username;
    private static String password;

    static {
        loadEmailConfiguration();
    }

    private static void loadEmailConfiguration() {

        Properties config = new Properties();

        try (InputStream input = EmailUtil.class
                .getClassLoader()
                .getResourceAsStream("email.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                    "email.properties file not found");
            }

            config.load(input);

            username = config.getProperty("mail.username");
            password = config.getProperty("mail.password");

            if (username == null || password == null
                    || username.trim().isEmpty()
                    || password.trim().isEmpty()) {

                throw new IllegalStateException(
                    "Email configuration is incomplete");
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                "Failed to load email configuration", e);
        }
    }

    public static void sendOTP(String recipient, String otp)
            throws Exception {

        Properties properties = new Properties();

        properties.put("mail.smtp.host", SMTP_HOST);
        properties.put("mail.smtp.port", SMTP_PORT);
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");

        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(
            properties,
            new Authenticator() {
                @Override
                protected PasswordAuthentication
                        getPasswordAuthentication() {

                    return new PasswordAuthentication(
                        username, password);
                }
            }
        );

        Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(username));

        message.setRecipient(
            Message.RecipientType.TO,
            new InternetAddress(recipient)
        );

        message.setSubject("Library Management - Password Reset OTP");

        String emailContent =
            "Hello,\n\n"
            + "You requested to reset your password.\n\n"
            + "Your OTP is: " + otp + "\n\n"
            + "This OTP is valid for 5 minutes.\n"
            + "Do not share this OTP with anyone.\n\n"
            + "If you did not request a password reset, "
            + "please ignore this email.\n\n"
            + "Regards,\n"
            + "Library Management System";

        message.setText(emailContent);

        Transport.send(message);
    }
}
