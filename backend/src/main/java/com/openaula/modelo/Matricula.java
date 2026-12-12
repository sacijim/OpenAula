package com.openaula.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** Inscripción de un estudiante en un curso, con las lecciones que ya completó. */
@Entity
@Table(name = "matriculas")
public class Matricula {

    public enum Estado { ACTIVA, COMPLETADA, ANULADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.ACTIVA;

    @ElementCollection
    @CollectionTable(name = "lecciones_completadas", joinColumns = @JoinColumn(name = "matricula_id"))
    @Column(name = "leccion_id")
    @BatchSize(size = 50)
    private Set<Long> leccionesCompletadas = new HashSet<>();

    public Long getId() { return id; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }
    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }
    public LocalDateTime getFecha() { return fecha; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Set<Long> getLeccionesCompletadas() { return leccionesCompletadas; }
}
