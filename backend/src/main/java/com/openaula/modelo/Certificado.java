package com.openaula.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Constancia de que un estudiante terminó un curso. Se emite sola al completar
 * todas las lecciones y aprobar las evaluaciones, o la emite un administrador.
 * Cualquiera puede comprobarla con su código, como el número de serie de un billete.
 */
@Entity
@Table(name = "certificados")
public class Certificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    @Column(name = "emitido_en", nullable = false)
    private LocalDateTime emitidoEn = LocalDateTime.now();

    /** true si lo emitió un administrador en lugar de generarse automáticamente. */
    @Column(nullable = false)
    private boolean manual;

    @Column(nullable = false)
    private boolean revocado;

    @Column(name = "revocado_en")
    private LocalDateTime revocadoEn;

    @Column(length = 255)
    private String motivo;

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }
    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }
    public LocalDateTime getEmitidoEn() { return emitidoEn; }
    public void setEmitidoEn(LocalDateTime emitidoEn) { this.emitidoEn = emitidoEn; }
    public boolean isManual() { return manual; }
    public void setManual(boolean manual) { this.manual = manual; }
    public boolean isRevocado() { return revocado; }
    public void setRevocado(boolean revocado) { this.revocado = revocado; }
    public LocalDateTime getRevocadoEn() { return revocadoEn; }
    public void setRevocadoEn(LocalDateTime revocadoEn) { this.revocadoEn = revocadoEn; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
