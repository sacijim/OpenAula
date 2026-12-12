package com.openaula.modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Unidad mínima de aprendizaje dentro de una sección. */
@Entity
@Table(name = "lecciones")
public class Leccion {

    public enum Tipo { VIDEO, LECTURA, DOCUMENTO, ENLACE, PRACTICA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seccion_id")
    private Seccion seccion;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Tipo tipo = Tipo.LECTURA;

    @Column(name = "duracion_min", nullable = false)
    private int duracionMin;

    @Column(length = 500)
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "url_recurso", length = 500)
    private String urlRecurso;

    @Column(nullable = false)
    private int orden;

    @OneToMany(mappedBy = "leccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Material> materiales = new ArrayList<>();

    public Long getId() { return id; }
    public Seccion getSeccion() { return seccion; }
    public void setSeccion(Seccion seccion) { this.seccion = seccion; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int duracionMin) { this.duracionMin = duracionMin; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public String getUrlRecurso() { return urlRecurso; }
    public void setUrlRecurso(String urlRecurso) { this.urlRecurso = urlRecurso; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
    public List<Material> getMateriales() { return materiales; }
}
