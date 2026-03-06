package com.servicewhale.agenthubmiddleware.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    // Hard-coded SMTP settings from provided image
    private static final String SMTP_HOST = "smtp.mailgun.org";
    private static final int SMTP_PORT = 587; // use 587 (TLS) from list 25, 587, 2525, 465(SSL/TLS)
    private static final String SMTP_USERNAME = "chat@servicewhale.com";
    private static final String SMTP_PASSWORD = "ommitted";

    // Use a display name for the FROM address
    private static final String FROM_ADDRESS = "chat@servicewhale.com";
    private static final String FROM_DISPLAY_NAME = "ServiceWhale Agent Hub";
    private static final String LOGIN_LINK = "https://chat.servicewhale.com";
    private static final String RESET_LINK = "https://chat.servicewhale.com/app/auth/reset/password";

    @Override
    public void sendOneTimePasswordEmail(String toEmail, String contractorName, String oneTimePassword) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("[EmailService] Skipping OTP email because recipient email is blank");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", String.valueOf(SMTP_PORT));

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USERNAME, SMTP_PASSWORD);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            try {
                // Set "From" with display name while keeping the same email address
                message.setFrom(new InternetAddress(FROM_ADDRESS, FROM_DISPLAY_NAME));
            } catch (UnsupportedEncodingException e) {
                log.warn("[EmailService] Failed to set FROM display name, falling back to raw address: {}", e.getMessage());
                message.setFrom(new InternetAddress(FROM_ADDRESS));
            }
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Your Agent Hub one-time password");

            StringBuilder html = new StringBuilder();
            html.append("<html><body>");
            if (contractorName != null && !contractorName.isBlank()) {
                html.append("<p>Hi ").append(escapeHtml(contractorName)).append(",</p>");
            } else {
                html.append("<p>Hi,</p>");
            }
            html.append("<p>Your one-time password for Agent Hub is:</p>");
            html.append("<p><strong>").append(escapeHtml(oneTimePassword)).append("</strong></p>");
            html.append("<p>You can log in to Agent Hub at: ");
            html.append("<a href=\"").append(LOGIN_LINK).append("\">")
                .append(LOGIN_LINK).append("</a>");
            html.append(" using this one-time password.</p>");
            html.append("<p>After you log in, you can change your password at any time using this reset link:</p>");
            html.append("<p><a href=\"").append(RESET_LINK).append("\">")
                .append(RESET_LINK).append("</a></p>");
            html.append("<p>If you did not request access to Agent Hub, you can ignore this email.</p>");
            html.append("<p>— ServiceWhale Agent Hub</p>");
            html.append("</body></html>");

            message.setContent(html.toString(), "text/html; charset=UTF-8");

            log.info("[EmailService] Sending OTP email to {}", toEmail);
            Transport.send(message);
            log.info("[EmailService] OTP email sent successfully to {}", toEmail);
        } catch (MessagingException e) {
            log.error("[EmailService] Failed to send OTP email to {}: {}", toEmail, e.getMessage(), e);
        }
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
