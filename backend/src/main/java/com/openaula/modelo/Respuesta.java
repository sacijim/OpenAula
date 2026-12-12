package com.openaula.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Respuesta que dio un estudiante a una pregunta dentro de un intento. */
@Entity
@Table(name = "respuestas")
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intento_id")
    private Intento intento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opcion_id")
    private Opcion opcion;

    @Column(columnDefinition = "TEXT")
    private String texto;

    @Column(name = "puntaje_obtenido", precision = 6, scale = 2)
    private BigDecimal puntajeObtenido;

    @Column(nullable = false)
    private boolean calificada;

    public Long getId() { return id; }
    public Intento getIntento() { return intento; }
    public void setIntento(Intento intento) { this.intento = intento; }
    public Pregunta getPregunta() { return pregunta; }
    public void setPregunta(Pregunta pregunta) { this.pregunta = pregunta; }
    public Opcion getOpcion() { return opcion; }
    public void setOpcion(Opcion opcion) { this.opcion = opcion; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public BigDecimal getPuntajeObtenido() { return puntajeObtenido; }
    public void setPuntajeObtenido(BigDecimal puntajeObtenido) { this.puntajeObtenido = puntajeObtenido; }
    public boolean isCalificada() { return calificada; }
    public void setCalificada(boolean calificada) { this.calificada = calificada; }
}
