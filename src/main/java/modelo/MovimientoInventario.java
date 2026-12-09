package modelo;

import java.sql.Timestamp;

public class MovimientoInventario {
    private int idMovimiento;
    private int idCelular;
    private String tipo; // 'ENTRADA' o 'SALIDA'
    private int cantidad;
    private String proveedor;
    private String bodega;
    private String motivo;
    private String canal; // 'Éxito', 'ADDI', 'Bancolombia', 'Página web', 'Tienda física'
    private String observaciones;
    private Timestamp fechaHora;
    private int idUsuario;
    private String nombreUsuario; // Para mostrar en vistas / kardex
    private String imeiProducto;
    private String modeloProducto;

    public MovimientoInventario() {}

    public int getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(int idMovimiento) { this.idMovimiento = idMovimiento; }

    public int getIdCelular() { return idCelular; }
    public void setIdCelular(int idCelular) { this.idCelular = idCelular; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getBodega() { return bodega; }
    public void setBodega(String bodega) { this.bodega = bodega; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Timestamp getFechaHora() { return fechaHora; }
    public void setFechaHora(Timestamp fechaHora) { this.fechaHora = fechaHora; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getImeiProducto() { return imeiProducto; }
    public void setImeiProducto(String imeiProducto) { this.imeiProducto = imeiProducto; }

    public String getModeloProducto() { return modeloProducto; }
    public void setModeloProducto(String modeloProducto) { this.modeloProducto = modeloProducto; }
}
