package modelo;

public class Bodega {
    private int idBodega;
    private String nombreBodega;
    private String pasillo;
    private String estanteria;
    private String gaveta;
    private String direccion;
    private String estado;

    public Bodega() {}

    public Bodega(int idBodega, String nombreBodega, String pasillo, String estanteria, String gaveta, String direccion, String estado) {
        this.idBodega = idBodega;
        this.nombreBodega = nombreBodega;
        this.pasillo = pasillo;
        this.estanteria = estanteria;
        this.gaveta = gaveta;
        this.direccion = direccion;
        this.estado = estado;
    }

    public int getIdBodega() { return idBodega; }
    public void setIdBodega(int idBodega) { this.idBodega = idBodega; }
    public String getNombreBodega() { return nombreBodega; }
    public void setNombreBodega(String nombreBodega) { this.nombreBodega = nombreBodega; }
    public String getPasillo() { return pasillo; }
    public void setPasillo(String pasillo) { this.pasillo = pasillo; }
    public String getEstanteria() { return estanteria; }
    public void setEstanteria(String estanteria) { this.estanteria = estanteria; }
    public String getGaveta() { return gaveta; }
    public void setGaveta(String gaveta) { this.gaveta = gaveta; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
