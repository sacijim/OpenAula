package com.ejemplo.biblioteca.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Una fila de la tabla libros. Cada libro pertenece a un autor (muchos libros, un autor). */
@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    private int anio;

    private int ejemplares;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id")
    private Autor autor;

    protected Libro() { }

    public Libro(String titulo, String isbn, int anio, int ejemplares, Autor autor) {
        actualizar(titulo, isbn, anio, ejemplares, autor);
    }

    public void actualizar(String titulo, String isbn, int anio, int ejemplares, Autor autor) {
        this.titulo = titulo;
        this.isbn = isbn;
        this.anio = anio;
        this.ejemplares = ejemplares;
        this.autor = autor;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getIsbn() { return isbn; }
    public int getAnio() { return anio; }
    public int getEjemplares() { return ejemplares; }
    public Autor getAutor() { return autor; }
}
