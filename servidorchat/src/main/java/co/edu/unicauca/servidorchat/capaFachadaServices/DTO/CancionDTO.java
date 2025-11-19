package co.edu.unicauca.servidorchat.capaFachadaServices.DTO;

public class CancionDTO {
    private String nombreCancion;
    private String nickname;
    private String accion; // "INICIAR" o "DETENER"

    public CancionDTO() {}

    public CancionDTO(String nombreCancion, String nickname, String accion) {
        this.nombreCancion = nombreCancion;
        this.nickname = nickname;
        this.accion = accion;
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

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    @Override
    public String toString() {
        return "CancionDTO{" +
                "nombreCancion='" + nombreCancion + '\'' +
                ", nickname='" + nickname + '\'' +
                ", accion='" + accion + '\'' +
                '}';
    }
}