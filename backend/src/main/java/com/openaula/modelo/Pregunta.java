package com.openaula.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Pregunta de una evaluación. */
@Entity
@Table(name = "preguntas")
public class Pregunta {

    public enum Tipo { OPCION_MULTIPLE, VERDADERO_FALSO, RESPUESTA_CORTA, ENSAYO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluacion_id")
    private Evaluacion evaluacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Tipo tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String enunciado;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal puntaje = BigDecimal.ONE;

    @Column(nullable = false)
    private int orden;

    /** Respuesta correcta para preguntas de respuesta corta. */
    @Column(name = "respuesta_esperada", length = 255)
    private String respuestaEsperada;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Opcion> opciones = new ArrayList<>();

    /** Las preguntas de ensayo las califica el instructor manualmente. */
    public boolean requiereCalificacionManual() {
        return tipo == Tipo.ENSAYO;
    }

    public Long getId() { return id; }
    public Evaluacion getEvaluacion() { return evaluacion; }
    public void setEvaluacion(Evaluacion evaluacion) { this.evaluacion = evaluacion; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public BigDecimal getPuntaje() { return puntaje; }
    public void setPuntaje(BigDecimal puntaje) { this.puntaje = puntaje; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
    public String getRespuestaEsperada() { return respuestaEsperada; }
    public void setRespuestaEsperada(String respuestaEsperada) { this.respuestaEsperada = respuestaEsperada; }
    public List<Opcion> getOpciones() { return opciones; }
}
