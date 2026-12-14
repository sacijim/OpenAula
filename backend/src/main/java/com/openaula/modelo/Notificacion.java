package com.openaula.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Aviso personal que aparece en la campana de la barra superior. */
@Entity
@Table(name = "notificaciones")
public class Notificacion {

    public enum Tipo { ANUNCIO, CALIFICACION, MATRICULA, REVISION, PUBLICACION, CERTIFICADO, ASIGNACION, POR_CALIFICAR, PAGO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Tipo tipo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 255)
    private String mensaje;

    /** Ruta del frontend a la que lleva el aviso, por ejemplo "/aula/5". */
    @Column(length = 255)
    private String enlace;

    @Column(nullable = false)
    private boolean leida;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public String getEnlace() { return enlace; }
    public void setEnlace(String enlace) { this.enlace = enlace; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
}
