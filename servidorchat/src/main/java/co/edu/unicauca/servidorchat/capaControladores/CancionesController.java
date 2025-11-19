package co.edu.unicauca.servidorchat.capaControladores;

import co.edu.unicauca.servidorchat.capaFachadaServices.DTO.CancionDTO;
import co.edu.unicauca.servidorchat.capaFachadaServices.DTO.NotificacionCancionDTO;
import co.edu.unicauca.servidorchat.capaFachadaServices.GestorCancionesService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Set;

@Controller
public class CancionesController {

    @Autowired
    private GestorCancionesService gestorCanciones;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MessageMapping("/gestionarCancion")
    public void gestionarCancion(CancionDTO cancionDTO) {
        try {
            System.out.println("Recibida gestión de canción: " + cancionDTO);

            String nombreCancion = cancionDTO.getNombreCancion();
            String nickname = cancionDTO.getNickname();
            String accion = cancionDTO.getAccion();

            if (nombreCancion == null || nickname == null || accion == null) {
                System.out.println("Datos incompletos en la gestión de canción");
                return;
            }

            if ("INICIAR".equals(accion)) {
                manejarInicioCancion(nombreCancion, nickname);
            } else if ("DETENER".equals(accion)) {
                manejarDetencionCancion(nickname);
            }

        } catch (Exception e) {
            System.err.println("Error procesando gestión de canción: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void manejarInicioCancion(String nombreCancion, String nickname) {
        // Obtener usuarios que ya estaban reproduciendo esta canción
        Set<String> usuariosExistentes = gestorCanciones.iniciarReproduccionCancion(nombreCancion, nickname);

        // Crear notificación para informar a otros usuarios
        NotificacionCancionDTO notificacion = new NotificacionCancionDTO(
            nombreCancion,
            nickname,
            nickname + " comenzó a reproducir: " + nombreCancion,
            "USUARIO_INICIO"
        );

        // Enviar notificación a usuarios que ya estaban reproduciendo la canción
        enviarNotificacionAUsuarios(usuariosExistentes, notificacion, nombreCancion);

        System.out.println("Notificación de inicio enviada a " + usuariosExistentes.size() + " usuarios");
    }

    private void manejarDetencionCancion(String nickname) {
        String cancionActual = gestorCanciones.getCancionPorUsuario(nickname);
        
        if (cancionActual != null) {
            // Obtener usuarios restantes antes de quitar al usuario actual
            Set<String> usuariosRestantes = gestorCanciones.detenerReproduccionUsuario(nickname);

            // Crear notificación
            NotificacionCancionDTO notificacion = new NotificacionCancionDTO(
                cancionActual,
                nickname,
                nickname + " detuvo la reproducción de: " + cancionActual,
                "USUARIO_DETUVO"
            );

            // Enviar notificación a usuarios restantes
            enviarNotificacionAUsuarios(usuariosRestantes, notificacion, cancionActual);

            System.out.println("Notificación de detención enviada a " + usuariosRestantes.size() + " usuarios");
        }
    }

    private void enviarNotificacionAUsuarios(Set<String> usuarios, NotificacionCancionDTO notificacion, String nombreCancion) {
        try {
            String notificacionJson = objectMapper.writeValueAsString(notificacion);
            
            // Enviar la notificación al canal específico de la canción
            String canalCancion = "/brokerDeCanciones/notificaciones/" + nombreCancion.replaceAll("\\s+", "_");
            messagingTemplate.convertAndSend(canalCancion, notificacionJson);
            
            System.out.println("Notificación enviada al canal: " + canalCancion);
            System.out.println("Contenido: " + notificacionJson);

        } catch (Exception e) {
            System.err.println("Error enviando notificación: " + e.getMessage());
            e.printStackTrace();
        }
    }
}