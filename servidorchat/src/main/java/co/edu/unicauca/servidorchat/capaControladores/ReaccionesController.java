package co.edu.unicauca.servidorchat.capaControladores;

import co.edu.unicauca.servidorchat.capaFachadaServices.DTO.ReaccionCancionDTO;
import co.edu.unicauca.servidorchat.capaFachadaServices.GestorCancionesService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Set;

@Controller
public class ReaccionesController {
    
    @Autowired
    private GestorCancionesService gestorCanciones;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @MessageMapping("/enviarReaccion")
    public void procesarReaccion(ReaccionCancionDTO reaccionDTO) {
        try {
            System.out.println("Reacción recibida: " + reaccionDTO);
            
            String tipoReaccion = reaccionDTO.getTipoReaccion();
            String nickname = reaccionDTO.getNickname();
            String nombreCancion = reaccionDTO.getNombreCancion();
            
            // Validar que todos los datos estén presentes
            if (tipoReaccion == null || nickname == null || nombreCancion == null) {
                System.out.println("Datos incompletos en la reacción");
                return;
            }
            
            // Validar que la reacción sea válida
            if (!esReaccionValida(tipoReaccion)) {
                System.out.println("Reacción inválida: " + tipoReaccion);
                return;
            }

            // Verificar que el usuario esté reproduciendo esta canción
            String cancionUsuario = gestorCanciones.getCancionPorUsuario(nickname);
            if (!nombreCancion.equals(cancionUsuario)) {
                System.out.println("El usuario " + nickname + " no está reproduciendo la canción " + nombreCancion);
                return;
            }

            // Obtener todos los usuarios que están reproduciendo la misma canción
            Set<String> usuariosMismaCancion = gestorCanciones.getUsuariosPorCancion(nombreCancion);
            
            if (!usuariosMismaCancion.isEmpty()) {
                // Crear el DTO de respuesta
                ReaccionCancionDTO reaccionRespuesta = new ReaccionCancionDTO(nombreCancion, nickname, tipoReaccion);
                String reaccionJson = objectMapper.writeValueAsString(reaccionRespuesta);
                
                // Enviar la reacción al canal específico de la canción
                String canalCancion = "/brokerDeReacciones/reaccionesPorCancion/" + nombreCancion.replaceAll("\\s+", "_");
                messagingTemplate.convertAndSend(canalCancion, reaccionJson);
                
                System.out.println("Reacción enviada al canal: " + canalCancion);
                System.out.println("Usuarios que la recibirán: " + usuariosMismaCancion);
            }
            
        } catch (Exception e) {
            System.err.println("Error procesando reacción: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean esReaccionValida(String tipoReaccion) {
        return tipoReaccion != null && (
            tipoReaccion.equals("like") || 
            tipoReaccion.equals("heart") || 
            tipoReaccion.equals("sad") || 
            tipoReaccion.equals("fun")
        );
    }
}
