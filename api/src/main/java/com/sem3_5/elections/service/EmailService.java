package com.sem3_5.elections.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Service for sending transactional email notifications using Thymeleaf templates.
 */
/**
 * Service utility class for EmailService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${elections.mail.from}")
    private String fromAddress;

    @Value("${elections.web.url}")
    private String webUrl;

    @Async
    public void sendReplyNotification(String toEmail, String toName,
                                      String forumTitle, long forumId,
                                      String replierName) {
        Context ctx = new Context();
        ctx.setVariable("recipientName", toName);
        ctx.setVariable("replierName",   replierName);
        ctx.setVariable("forumTitle",    forumTitle);
        ctx.setVariable("forumUrl",      webUrl + "/forums/" + forumId);
        ctx.setVariable("webUrl",        webUrl);

        send(toEmail,
             replierName + " reageerde op jouw forum: " + forumTitle,
             "email/reply-notification", ctx);
    }

    @Async
    public void sendLikeNotification(String toEmail, String toName,
                                     String forumTitle, long forumId,
                                     String likerName) {
        Context ctx = new Context();
        ctx.setVariable("recipientName", toName);
        ctx.setVariable("likerName",     likerName);
        ctx.setVariable("forumTitle",    forumTitle);
        ctx.setVariable("forumUrl",      webUrl + "/forums/" + forumId);
        ctx.setVariable("webUrl",        webUrl);

        send(toEmail,
             likerName + " liket jouw forum: " + forumTitle,
             "email/like-notification", ctx);
    }

    private void send(String to, String subject, String template, Context ctx) {
        try {
            String html = templateEngine.process(template, ctx);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
