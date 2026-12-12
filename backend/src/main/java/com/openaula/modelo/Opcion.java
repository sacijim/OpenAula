package com.openaula.modelo;

import jakarta.persistence.*;

/** Alternativa de una pregunta de opción múltiple o verdadero/falso. */
@Entity
@Table(name = "opciones")
public class Opcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id")
    private Pregunta pregunta;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(nullable = false)
    private boolean correcta;

    public Long getId() { return id; }
    public Pregunta getPregunta() { return pregunta; }
    public void setPregunta(Pregunta pregunta) { this.pregunta = pregunta; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public boolean isCorrecta() { return correcta; }
    public void setCorrecta(boolean correcta) { this.correcta = correcta; }
}
