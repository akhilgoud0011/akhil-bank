
package com.akhil.banking.email;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.internet.InternetAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;



public void sendEmail(String to, String subject, String body) {
	if (!isValidEmail(to)) {
	    throw new IllegalArgumentException(
	            "Invalid recipient email address: " + to);
	}
	try {
        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail, "AKHIL BANK");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true);

        mailSender.send(message);

    } catch (Exception e) {
        throw new RuntimeException("Failed to send email", e);
    }
}

public String createEmailTemplate(
        String customerName,
        String heading,
        String message,
        String transactionDetails) {

	String safeName = escapeHtml(
	        customerName != null ? customerName : "Valued Customer");

	String safeHeading = escapeHtml(
	        heading != null ? heading : "Transaction Notification");

	String safeMessage = escapeHtml(
	        message != null ? message : "");

	String safeDetails = transactionDetails != null ? transactionDetails : "";

    return "<!DOCTYPE html>"
            + "<html lang='en'><head><meta charset='UTF-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1.0'>"
            + "<title>AKHIL BANK</title></head>"
            + "<body style='margin:0;padding:0;background-color:#eef1f5;"
            + "font-family:-apple-system,BlinkMacSystemFont,\"Segoe UI\",Roboto,Arial,Helvetica,sans-serif;"
            + "-webkit-font-smoothing:antialiased;'>"

            // Outer wrapper
            + "<table width='100%' cellpadding='0' cellspacing='0' border='0' "
            + "style='background-color:#eef1f5;padding:36px 12px;border-collapse:collapse;'>"
            + "<tr><td align='center'>"

            // Main container (600px)
            + "<table width='600' cellpadding='0' cellspacing='0' border='0' "
            + "style='width:100%;max-width:600px;background-color:#ffffff;"
            + "border:1px solid #e2e6ec;border-radius:12px;overflow:hidden;border-collapse:collapse;'>"

            // Top gold accent bar
            + "<tr><td style='height:4px;background-color:#c6a15b;font-size:0;line-height:0;'>&nbsp;</td></tr>"

            // Header
            + "<tr><td style='background-color:#0d192b;padding:28px 36px;'>"
            + "<table width='100%' cellpadding='0' cellspacing='0' border='0' style='border-collapse:collapse;'>"
            + "<tr>"
            + "<td align='left' style='vertical-align:middle;'>"
            + "<div style='color:#ffffff;font-size:22px;font-weight:700;letter-spacing:2.5px;line-height:1.2;'>"
            + "AKHIL BANK</div>"
            + "<div style='color:#d7b978;font-size:10px;font-weight:600;letter-spacing:2.2px;"
            + "text-transform:uppercase;margin-top:5px;'>PRIVATE &amp; DIGITAL BANKING</div>"
            + "</td>"
            + "<td align='right' style='vertical-align:middle;'>"
            + "<span style='display:inline-block;padding:6px 12px;border-radius:999px;"
            + "background-color:rgba(22,131,74,0.16);border:1px solid rgba(52,211,153,0.35);"
            + "color:#6ee7b7;font-size:11px;font-weight:700;letter-spacing:0.8px;'>"
            + "&#10003; CONFIRMED</span>"
            + "</td>"
            + "</tr>"
            + "</table>"
            + "</td></tr>"

            // Body content
            + "<tr><td style='padding:36px;'>"
            + "<div style='color:#16834a;font-size:11px;font-weight:700;"
            + "letter-spacing:1.4px;text-transform:uppercase;margin-bottom:8px;'>"
            + "Transaction Receipt</div>"

            + "<h1 style='margin:0 0 16px;color:#0f172a;font-size:22px;"
            + "font-weight:700;line-height:1.3;'>"
            + safeHeading + "</h1>"

            + "<p style='margin:0 0 14px;color:#1e293b;font-size:15px;line-height:1.6;'>"
            + "Dear <strong>" + safeName + "</strong>,</p>"

            + "<p style='margin:0 0 24px;color:#475569;font-size:14px;line-height:1.7;'>"
            + safeMessage + "</p>"

            // Transaction summary card
            + "<table width='100%' cellpadding='0' cellspacing='0' border='0' "
            + "style='background-color:#f8fafc;border:1px solid #e2e8f0;"
            + "border-left:4px solid #c6a15b;border-radius:8px;border-collapse:collapse;'>"
            + "<tr><td style='padding:20px 24px;'>"
            + "<div style='color:#0f172a;font-size:11px;font-weight:700;"
            + "letter-spacing:1.3px;text-transform:uppercase;"
            + "padding-bottom:12px;margin-bottom:14px;border-bottom:1px solid #e2e8f0;'>"
            + "Transaction Summary</div>"

            + "<div style='color:#334155;font-size:14px;line-height:1.85;'>"
            + safeDetails
            + "</div>"
            + "</td></tr></table>"

            + "<p style='margin:24px 0 0;color:#475569;font-size:14px;line-height:1.7;'>"
            + "Thank you for banking with <strong>AKHIL BANK</strong>. "
            + "We remain committed to keeping your funds safe.</p>"
            + "</td></tr>"

            // Footer
            + "<tr><td style='background-color:#f8fafc;border-top:1px solid #e2e8f0;"
            + "padding:24px 36px;text-align:center;'>"
            + "<div style='color:#0d192b;font-size:13px;font-weight:700;"
            + "letter-spacing:2px;margin-bottom:6px;'>AKHIL BANK</div>"
            + "<div style='color:#64748b;font-size:12px;line-height:1.6;margin-bottom:12px;'>"
            + "Your trust. Our commitment.</div>"
            + "<div style='color:#64748b;font-size:11px;line-height:1.65;'>"
            + "This is an automated notification. Never share your OTP, PIN, or password with anyone.<br>"
            + "<span style='color:#94a3b8;'>&copy; AKHIL BANK. All rights reserved.</span>"
            + "</div>"
            + "</td></tr>"

            + "</table>"
            + "</td></tr></table>"
            + "</body></html>";
}

public String maskAccountNumber(String accountNumber) {

    if (accountNumber == null || accountNumber.isBlank()) {
        return "XXXX XXXX XXXX";
    }

    String digits = accountNumber.replaceAll("\\D", "");

    if (digits.length() <= 4) {
        return "XXXX XXXX " + digits;
    }

    return "XXXX XXXX " + digits.substring(digits.length() - 4);
}

private String escapeHtml(String value) {
    if (value == null) {
        return "";
    }

    return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
}

public boolean isValidEmail(String email) {

    if (email == null || email.isBlank()) {
        return false;
    }

    try {
        InternetAddress address = new InternetAddress(email);
        address.validate();

        String[] parts = email.split("@");

        if (parts.length != 2) {
            return false;
        }

        String domain = parts[1];

        return domain.contains(".")
                && !domain.startsWith(".")
                && !domain.endsWith(".");

    } catch (Exception e) {
        return false;
    }
}
}





