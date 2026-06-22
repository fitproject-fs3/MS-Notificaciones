package com.fitproject.services.notificaciones.messaging;

import com.fitproject.services.notificaciones.config.RabbitMQConfig;
import com.fitproject.services.notificaciones.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor RabbitMQ para los eventos del exchange {@code fit.notifications}.
 *
 * <p>Escucha dos colas independientes: {@code evidence.approved.queue} y
 * {@code sale.confirmed.queue}. Para cada mensaje recibido, delega el envío
 * de email a {@link EmailService} y registra el resultado en el log de auditoría.
 * Las colas y bindings son declarados por {@link com.fitproject.services.notificaciones.config.RabbitMQConfig}.</p>
 *
 * @see com.fitproject.services.notificaciones.config.RabbitMQConfig
 * @see EmailService
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final EmailService emailService;

    /**
     * Procesa el evento {@code evidence.approved} publicado por MS-Gestion.
     * Envía un email de confirmación al trabajador cuya evidencia fue aprobada.
     *
     * @param event DTO del evento con destinatario, asunto y cuerpo del mensaje
     */
    @RabbitListener(queues = RabbitMQConfig.EVIDENCE_APPROVED_QUEUE)
    public void handleEvidenceApproved(NotificationEvent event) {
        log.info("Evidence approved event received for: {}", event.getRecipientEmail());
        emailService.sendEmail(event.getRecipientEmail(), event.getSubject(), event.getBody());
    }

    /**
     * Procesa el evento {@code sale.confirmed} publicado por MS-Ventas.
     * Envía el email de confirmación de compra al cliente.
     *
     * @param event DTO del evento con destinatario, asunto y cuerpo del mensaje
     */
    @RabbitListener(queues = RabbitMQConfig.SALE_CONFIRMED_QUEUE)
    public void handleSaleConfirmed(NotificationEvent event) {
        log.info("Sale confirmed event received for: {}", event.getRecipientEmail());
        emailService.sendEmail(event.getRecipientEmail(), event.getSubject(), event.getBody());
    }
}