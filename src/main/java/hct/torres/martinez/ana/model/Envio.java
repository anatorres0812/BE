
package hct.torres.martinez.ana.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "envios")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_seguimiento", nullable = false,
            unique = true, length = 30)
    private String codigoSeguimiento;

    @NotBlank(message = "El nombre del remitente es obligatorio")
    @Size(min = 3, max = 100)
    @Column(nullable = false, length = 100)
    private String remitente;

    @NotBlank(message = "El nombre del destinatario es obligatorio")
    @Size(min = 3, max = 100)
    @Column(nullable = false, length = 100)
    private String destinatario;

    @NotBlank(message = "El documento es obligatorio")
    @Pattern(regexp = "\\d{8}|\\d{11}",
            message = "El documento debe tener 8 o 11 dígitos")
    @Column(nullable = false, length = 11)
    private String documentoDestinatario;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "\\d{9}",
            message = "El teléfono debe tener 9 dígitos")
    @Column(nullable = false, length = 9)
    private String telefonoContacto;

    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(value = "0.01")
    @DecimalMax(value = "100.00")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoKg;

    @NotBlank(message = "El tipo de servicio es obligatorio")
    @Column(nullable = false, length = 50)
    private String tipoServicio;

    @NotBlank(message = "El departamento es obligatorio")
    @Column(nullable = false, length = 100)
    private String departamento;

    @NotBlank(message = "La provincia es obligatoria")
    @Column(nullable = false, length = 100)
    private String provincia;

    @NotBlank(message = "El distrito es obligatorio")
    @Column(nullable = false, length = 100)
    private String distrito;

    @NotBlank(message = "La dirección es obligatoria")
    @Column(nullable = false, length = 250)
    private String direccionEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoEnvio estadoEnvio = EstadoEnvio.PENDIENTE;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoRegistro estadoRegistro = EstadoRegistro.ACTIVO;

    @PrePersist
    public void antesDeGuardar() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }

        if (estadoEnvio == null) {
            estadoEnvio = EstadoEnvio.PENDIENTE;
        }

        if (estadoRegistro == null) {
            estadoRegistro = EstadoRegistro.ACTIVO;
        }
    }

    public Envio() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public void setCodigoSeguimiento(String codigoSeguimiento) {
        this.codigoSeguimiento = codigoSeguimiento;
    }

    public String getRemitente() {
        return remitente;
    }

    public void setRemitente(String remitente) {
        this.remitente = remitente;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getDocumentoDestinatario() {
        return documentoDestinatario;
    }

    public void setDocumentoDestinatario(String documentoDestinatario) {
        this.documentoDestinatario = documentoDestinatario;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(BigDecimal pesoKg) {
        this.pesoKg = pesoKg;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getDistrito() {
        return distrito;
    }

    public void setDistrito(String distrito) {
        this.distrito = distrito;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public EstadoEnvio getEstadoEnvio() {
        return estadoEnvio;
    }

    public void setEstadoEnvio(EstadoEnvio estadoEnvio) {
        this.estadoEnvio = estadoEnvio;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public EstadoRegistro getEstadoRegistro() {
        return estadoRegistro;
    }

    public void setEstadoRegistro(EstadoRegistro estadoRegistro) {
        this.estadoRegistro = estadoRegistro;
    }
}
