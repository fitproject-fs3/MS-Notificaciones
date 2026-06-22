package com.fitproject.services.notificaciones.service;

import com.fitproject.services.notificaciones.dto.AlertaRequest;
import com.fitproject.services.notificaciones.model.Notificacion;
import com.fitproject.services.notificaciones.repository.NotificacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Servicio de negocio para el procesamiento y almacenamiento de notificaciones en MS-Notificaciones.
 *
 * <p>Orquesta el envío de correos electrónicos vía {@link EmailService} y persiste
 * cada notificación procesada en la base de datos. Los eventos llegan desde
 * MS-Gestion y MS-Ventas a través de RabbitMQ, y también pueden invocarse
 * directamente vía REST desde los BFFs.</p>
 *
 * @see NotificacionController
 * @see EmailService
 */
@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final EmailService emailService;

    /**
     * Construye el servicio con sus dependencias inyectadas.
     *
     * @param notificacionRepository repositorio JPA para persistir notificaciones
     * @param emailService           servicio de envío de correos electrónicos
     */
    @Autowired
    public NotificacionService(NotificacionRepository notificacionRepository, EmailService emailService) {
        this.notificacionRepository = notificacionRepository;
        this.emailService = emailService;
    }

    /**
     * Procesa una alerta de avance de obra: construye el mensaje, intenta enviarlo
     * por email y persiste la notificación con su estado final ({@code ENVIADO} o {@code PENDIENTE}).
     *
     * @param alertaRequest datos de la alerta: correo del supervisor y nombre del hito completado
     * @return notificación persistida con su estado final
     */
    public Notificacion procesarAlerta(AlertaRequest alertaRequest) {
        String mensaje = String.format("El hito '%s' ha sido completado al 100%%. Por favor revise el avance de la obra.",
                alertaRequest.getNombreHito());
        
        Notificacion notificacion = new Notificacion();
        notificacion.setCorreoDestinatario(alertaRequest.getCorreoSupervisor());
        notificacion.setMensaje(mensaje);
        notificacion.setTipoAlerta("AVANCE_OBRA");
        notificacion.setEstado("PENDIENTE");

        boolean enviado = emailService.enviarCorreo(
                alertaRequest.getCorreoSupervisor(),
                "Alerta de Avance de Obra - Hito Completado",
                mensaje
        );

        if (enviado) {
            notificacion.setEstado("ENVIADO");
        }

        return notificacionRepository.save(notificacion);
    }

    /**
     * Retorna el historial completo de notificaciones procesadas por este microservicio.
     *
     * @return lista de todas las notificaciones ordenadas por fecha de creación
     */
    public java.util.List<Notificacion> obtenerTodasLasNotificaciones() {
        return notificacionRepository.findAll();
    }
}
