package co.edu.unicauca.servidorchat.capaFachadaServices.DTO;

public class NotificacionCancionDTO {
    private String nombreCancion;
    private String nickname;
    private String mensaje;
    private String tipoNotificacion; // "USUARIO_INICIO", "USUARIO_DETUVO"

    public NotificacionCancionDTO() {}

    public NotificacionCancionDTO(String nombreCancion, String nickname, String mensaje, String tipoNotificacion) {
        this.nombreCancion = nombreCancion;
        this.nickname = nickname;
        this.mensaje = mensaje;
        this.tipoNotificacion = tipoNotificacion;
    }

    // Getters y Setters
    public String getNombreCancion() {
        return nombreCancion;
    }

    public void setNombreCancion(String nombreCancion) {
        this.nombreCancion = nombreCancion;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getTipoNotificacion() {
        return tipoNotificacion;
    }

    public void setTipoNotificacion(String tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    @Override
    public String toString() {
        return "NotificacionCancionDTO{" +
                "nombreCancion='" + nombreCancion + '\'' +
                ", nickname='" + nickname + '\'' +
                ", mensaje='" + mensaje + '\'' +
                ", tipoNotificacion='" + tipoNotificacion + '\'' +
                '}';
    }
}