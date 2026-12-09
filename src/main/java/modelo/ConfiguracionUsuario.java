package modelo;

public class ConfiguracionUsuario {

    private int idConfiguracion;
    private int idUsuario;
    private boolean notifCorreo;
    private boolean alertaStock;
    private boolean resumenMovimientos;
    private String tema;
    private String idioma;

    public ConfiguracionUsuario() {
        this.notifCorreo = true;
        this.alertaStock = true;
        this.resumenMovimientos = false;
        this.tema = "Claro";
        this.idioma = "Español";
    }

    public int getIdConfiguracion() {
        return idConfiguracion;
    }

    public void setIdConfiguracion(int idConfiguracion) {
        this.idConfiguracion = idConfiguracion;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public boolean isNotifCorreo() {
        return notifCorreo;
    }

    public void setNotifCorreo(boolean notifCorreo) {
        this.notifCorreo = notifCorreo;
    }

    public boolean isAlertaStock() {
        return alertaStock;
    }

    public void setAlertaStock(boolean alertaStock) {
        this.alertaStock = alertaStock;
    }

    public boolean isResumenMovimientos() {
        return resumenMovimientos;
    }

    public void setResumenMovimientos(boolean resumenMovimientos) {
        this.resumenMovimientos = resumenMovimientos;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }
}
