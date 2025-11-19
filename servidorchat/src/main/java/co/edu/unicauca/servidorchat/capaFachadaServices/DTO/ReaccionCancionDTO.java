package co.edu.unicauca.servidorchat.capaFachadaServices.DTO;

public class ReaccionCancionDTO {
    private String nombreCancion;
    private String nickname;
    private String tipoReaccion; // "like", "heart", "sad", "fun"

    public ReaccionCancionDTO() {}

    public ReaccionCancionDTO(String nombreCancion, String nickname, String tipoReaccion) {
        this.nombreCancion = nombreCancion;
        this.nickname = nickname;
        this.tipoReaccion = tipoReaccion;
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

    public String getTipoReaccion() {
        return tipoReaccion;
    }

    public void setTipoReaccion(String tipoReaccion) {
        this.tipoReaccion = tipoReaccion;
    }

    @Override
    public String toString() {
        return "ReaccionCancionDTO{" +
                "nombreCancion='" + nombreCancion + '\'' +
                ", nickname='" + nickname + '\'' +
                ", tipoReaccion='" + tipoReaccion + '\'' +
                '}';
    }
}