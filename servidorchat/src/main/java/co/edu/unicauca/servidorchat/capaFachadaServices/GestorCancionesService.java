package co.edu.unicauca.servidorchat.capaFachadaServices;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GestorCancionesService {
    
    // Map que almacena: nombreCancion -> Set de nicknames que están reproduciendo esa canción
    private final Map<String, Set<String>> usuariosPorCancion = new ConcurrentHashMap<>();
    
    // Map que almacena: nickname -> canción que está reproduciendo actualmente
    private final Map<String, String> cancionPorUsuario = new ConcurrentHashMap<>();

    /**
     * Añade un usuario a una canción específica
     */
    public Set<String> iniciarReproduccionCancion(String nombreCancion, String nickname) {
        // Si el usuario ya estaba reproduciendo otra canción, lo quitamos de ahí primero
        detenerReproduccionUsuario(nickname);
        
        // Añadimos al usuario a la nueva canción
        usuariosPorCancion.computeIfAbsent(nombreCancion, k -> ConcurrentHashMap.newKeySet()).add(nickname);
        cancionPorUsuario.put(nickname, nombreCancion);
        
        System.out.println("Usuario " + nickname + " inició reproducción de: " + nombreCancion);
        System.out.println("Usuarios reproduciendo '" + nombreCancion + "': " + usuariosPorCancion.get(nombreCancion));
        
        // Retornamos la lista de usuarios que estaban reproduciendo esa canción (sin incluir al usuario actual)
        Set<String> usuariosExistentes = new HashSet<>(usuariosPorCancion.get(nombreCancion));
        usuariosExistentes.remove(nickname);
        return usuariosExistentes;
    }

    /**
     * Quita un usuario de la canción que está reproduciendo
     */
    public Set<String> detenerReproduccionUsuario(String nickname) {
        String cancionActual = cancionPorUsuario.remove(nickname);
        if (cancionActual != null) {
            Set<String> usuarios = usuariosPorCancion.get(cancionActual);
            if (usuarios != null) {
                usuarios.remove(nickname);
                if (usuarios.isEmpty()) {
                    usuariosPorCancion.remove(cancionActual);
                }
                System.out.println("Usuario " + nickname + " detuvo reproducción de: " + cancionActual);
                return new HashSet<>(usuarios); // Retornamos los usuarios restantes
            }
        }
        return new HashSet<>();
    }

    /**
     * Obtiene todos los usuarios que están reproduciendo una canción específica
     */
    public Set<String> getUsuariosPorCancion(String nombreCancion) {
        return usuariosPorCancion.getOrDefault(nombreCancion, new HashSet<>());
    }

    /**
     * Obtiene la canción que está reproduciendo un usuario específico
     */
    public String getCancionPorUsuario(String nickname) {
        return cancionPorUsuario.get(nickname);
    }

    /**
     * Obtiene todos los usuarios que están reproduciendo la misma canción que el usuario especificado
     */
    public Set<String> getOtrosUsuariosMismaCancion(String nickname) {
        String cancion = cancionPorUsuario.get(nickname);
        if (cancion != null) {
            Set<String> usuarios = new HashSet<>(usuariosPorCancion.get(cancion));
            usuarios.remove(nickname); // Excluimos al usuario actual
            return usuarios;
        }
        return new HashSet<>();
    }

    /**
     * Verifica si un usuario está reproduciendo alguna canción
     */
    public boolean usuarioReproduciendoCancion(String nickname) {
        return cancionPorUsuario.containsKey(nickname);
    }

    /**
     * Obtiene información de depuración
     */
    public String getEstadoActual() {
        return "Usuarios por canción: " + usuariosPorCancion + "\nCanción por usuario: " + cancionPorUsuario;
    }
}