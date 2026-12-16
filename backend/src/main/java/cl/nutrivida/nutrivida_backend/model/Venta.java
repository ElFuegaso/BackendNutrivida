package cl.nutrivida.nutrivida_backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Venta (solicitud de reserva) generada desde el carrito. clienteId es un dato simple, no una relación JPA. */
@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(nullable = false)
    private Integer total;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(length = 2000)
    private String detalle;

    public Venta() {
    }

    // Si el front no envía fecha o estado, se completan al guardar.
    @PrePersist
    public void alGuardar() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
        if (estado == null || estado.isBlank()) {
            estado = "PENDIENTE";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}
