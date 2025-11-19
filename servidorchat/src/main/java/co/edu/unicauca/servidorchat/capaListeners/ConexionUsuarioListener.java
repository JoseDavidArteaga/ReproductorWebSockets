package co.edu.unicauca.servidorchat.capaListeners;

import co.edu.unicauca.servidorchat.capaFachadaServices.GestorCancionesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class ConexionUsuarioListener {

    @Autowired
    private GestorCancionesService gestorCanciones;

    @EventListener
    public void manejarDesconexionUsuario(SessionDisconnectEvent evento) {
        try {
            // Obtener información de la sesión
            String sessionId = evento.getSessionId();
            
            // Intentar obtener el nickname del usuario desde los atributos de la sesión
            Object nicknameObj = evento.getMessage().getHeaders().get("nickname");
            String nickname = null;
            
            if (nicknameObj != null) {
                nickname = nicknameObj.toString();
            }
            
            System.out.println("Usuario desconectado - SessionID: " + sessionId + ", Nickname: " + nickname);
            
            // Si tenemos el nickname, limpiar sus datos de canciones
            if (nickname != null) {
                gestorCanciones.detenerReproduccionUsuario(nickname);
                System.out.println("Limpieza de canciones completada para: " + nickname);
            }
            
        } catch (Exception e) {
            System.err.println("Error manejando desconexión de usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }
}