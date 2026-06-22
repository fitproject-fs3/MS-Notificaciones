package com.fitproject.services.notificaciones.controller;

import com.fitproject.services.notificaciones.dto.AlertaRequest;
import com.fitproject.services.notificaciones.model.Notificacion;
import com.fitproject.services.notificaciones.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para la consulta y disparo manual de notificaciones en MS-Notificaciones.
 *
 * <p>La mayoría de las notificaciones se procesan de forma asíncrona mediante
 * {@link com.fitproject.services.notificaciones.messaging.NotificationListener},
 * pero este controlador permite disparar alertas manuales y consultar el historial.</p>
 *
 * <p>Base URL: {@code /api/notificaciones}</p>
 *
 * @see NotificacionService
 */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    /**
     * Construye el controlador con el servicio de notificaciones inyectado.
     *
     * @param notificacionService servicio de procesamiento de notificaciones
     */
    @Autowired
    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    /**
     * Dispara manualmente una alerta de avance de obra y envía el email al supervisor.
     *
     * @param alertaRequest datos de la alerta: correo del supervisor y nombre del hito
     * @return 200 con la notificación persistida y su estado de envío
     */
    @PostMapping("/enviar-alerta")
    public ResponseEntity<Notificacion> enviarAlerta(@RequestBody AlertaRequest alertaRequest) {
        Notificacion notificacion = notificacionService.procesarAlerta(alertaRequest);
        return ResponseEntity.ok(notificacion);
    }

    /**
     * Retorna el historial completo de notificaciones procesadas por MS-Notificaciones.
     *
     * @return 200 con lista de notificaciones ordenadas por fecha de creación
     */
    @GetMapping
    public ResponseEntity<List<Notificacion>> obtenerTodasLasNotificaciones() {
        List<Notificacion> notificaciones = notificacionService.obtenerTodasLasNotificaciones();
        return ResponseEntity.ok(notificaciones);
    }
}
