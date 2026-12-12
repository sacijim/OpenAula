package com.openaula.modelo;

import jakarta.persistence.*;

/** Archivo o enlace de apoyo adjunto a una lección. */
@Entity
@Table(name = "materiales")
public class Material {

    public enum Tipo { ARCHIVO, ENLACE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leccion_id")
    private Leccion leccion;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Tipo tipo;

    @Column(length = 500)
    private String url;

    /** Nombre interno (aleatorio) con el que se guarda el archivo en disco. */
    @Column(name = "archivo_ruta", length = 255)
    private String archivoRuta;

    /** Nombre original que subió el usuario; solo se usa para la descarga. */
    @Column(name = "archivo_nombre", length = 255)
    private String archivoNombre;

    @Column(name = "archivo_tipo", length = 100)
    private String archivoTipo;

    @Column(name = "permitir_descarga", nullable = false)
    private boolean permitirDescarga = true;

    public Long getId() { return id; }
    public Leccion getLeccion() { return leccion; }
    public void setLeccion(Leccion leccion) { this.leccion = leccion; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getArchivoRuta() { return archivoRuta; }
    public void setArchivoRuta(String archivoRuta) { this.archivoRuta = archivoRuta; }
    public String getArchivoNombre() { return archivoNombre; }
    public void setArchivoNombre(String archivoNombre) { this.archivoNombre = archivoNombre; }
    public String getArchivoTipo() { return archivoTipo; }
    public void setArchivoTipo(String archivoTipo) { this.archivoTipo = archivoTipo; }
    public boolean isPermitirDescarga() { return permitirDescarga; }
    public void setPermitirDescarga(boolean permitirDescarga) { this.permitirDescarga = permitirDescarga; }
}
