package com.p1.notificationservice.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.p1.notificationservice.config.RabbitConfig;
import com.p1.notificationservice.entity.Notification;
import com.p1.notificationservice.repository.NotificationRepository;
import com.p1.notificationservice.service.InvoicePdfService;
import com.p1.notificationservice.service.TwilioSmsService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationListener {

    private final ObjectMapper objectMapper;
    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final InvoicePdfService invoicePdfService;
    private final TwilioSmsService twilioSmsService;

    @Value("${app.mail.from}")
    private String mailFrom;

    public OrderNotificationListener(
            ObjectMapper objectMapper,
            NotificationRepository notificationRepository,
            JavaMailSender mailSender,
            InvoicePdfService invoicePdfService,
            TwilioSmsService twilioSmsService) {
        this.objectMapper = objectMapper;
        this.notificationRepository = notificationRepository;
        this.mailSender = mailSender;
        this.invoicePdfService = invoicePdfService;
        this.twilioSmsService = twilioSmsService;
    }

    @RabbitListener(queues = RabbitConfig.EMAIL_QUEUE)
    public void sendEmail(String json) {
        OrderConfirmedEvent event = parseEvent(json);
        if (notificationRepository.existsByEventIdAndChannel(
                event.eventId(), "EMAIL")) {
            return;
        }

        byte[] invoice = invoicePdfService.createInvoice(event);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(event.email());
            helper.setSubject("Order #" + event.orderId() + " confirmed");
            helper.setText("Your order has been confirmed. The invoice is attached.");
            helper.addAttachment(
                    "invoice-" + event.orderId() + ".pdf",
                    new ByteArrayResource(invoice));
            mailSender.send(message);
        } catch (MessagingException | MailException e) {
            throw new IllegalStateException(
                    "Could not send order confirmation email", e);
        }

        notificationRepository.save(new Notification(
                event.eventId(),
                event.userId(),
                "ORDER_CONFIRMED",
                "Order #" + event.orderId() + " confirmed with invoice attached",
                "EMAIL"));
    }

    @RabbitListener(queues = RabbitConfig.SMS_QUEUE)
    public void sendSms(String json) {
        OrderConfirmedEvent event = parseEvent(json);
        if (notificationRepository.existsByEventIdAndChannel(
                event.eventId(), "SMS")) {
            return;
        }

        twilioSmsService.sendOrderConfirmation(event.phone(), event.orderId());
        notificationRepository.save(new Notification(
                event.eventId(),
                event.userId(),
                "ORDER_CONFIRMED",
                "Order #" + event.orderId() + " confirmation sent",
                "SMS"));
    }

    private OrderConfirmedEvent parseEvent(String json) {
        try {
            return objectMapper.readValue(json, OrderConfirmedEvent.class);
        } catch (JsonProcessingException e) {
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid order notification event", e);
        }
    }
}
