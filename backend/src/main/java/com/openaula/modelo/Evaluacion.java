package com.openaula.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Examen de un curso, opcionalmente asociado a una lección. */
@Entity
@Table(name = "evaluaciones")
public class Evaluacion {

    public enum Estado { BORRADOR, PUBLICADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leccion_id")
    private Leccion leccion;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String instrucciones;

    /** Porcentaje mínimo (0 a 100) para aprobar. */
    @Column(name = "minimo_aprobar", nullable = false)
    private int minimoAprobar = 70;

    /** Minutos disponibles; null significa sin límite. */
    @Column(name = "tiempo_limite_min")
    private Integer tiempoLimiteMin;

    /** Intentos permitidos; null significa ilimitados. */
    @Column(name = "intentos_max")
    private Integer intentosMax;

    @Column(name = "orden_aleatorio", nullable = false)
    private boolean ordenAleatorio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.BORRADOR;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<Pregunta> preguntas = new ArrayList<>();

    public Long getId() { return id; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }
    public Leccion getLeccion() { return leccion; }
    public void setLeccion(Leccion leccion) { this.leccion = leccion; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String instrucciones) { this.instrucciones = instrucciones; }
    public int getMinimoAprobar() { return minimoAprobar; }
    public void setMinimoAprobar(int minimoAprobar) { this.minimoAprobar = minimoAprobar; }
    public Integer getTiempoLimiteMin() { return tiempoLimiteMin; }
    public void setTiempoLimiteMin(Integer tiempoLimiteMin) { this.tiempoLimiteMin = tiempoLimiteMin; }
    public Integer getIntentosMax() { return intentosMax; }
    public void setIntentosMax(Integer intentosMax) { this.intentosMax = intentosMax; }
    public boolean isOrdenAleatorio() { return ordenAleatorio; }
    public void setOrdenAleatorio(boolean ordenAleatorio) { this.ordenAleatorio = ordenAleatorio; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public List<Pregunta> getPreguntas() { return preguntas; }
}
