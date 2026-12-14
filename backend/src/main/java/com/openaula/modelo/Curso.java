package com.openaula.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Curso dictado por un instructor y organizado en secciones y lecciones. */
@Entity
@Table(name = "cursos")
public class Curso {

    public enum Nivel { PRINCIPIANTE, INTERMEDIO, AVANZADO }

    /** Ciclo de vida: borrador -> en revisión -> publicado -> archivado. */
    public enum Estado { BORRADOR, EN_REVISION, PUBLICADO, ARCHIVADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String objetivos;

    @Column(columnDefinition = "TEXT")
    private String requisitos;

    @Column(name = "publico_objetivo", columnDefinition = "TEXT")
    private String publicoObjetivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Nivel nivel = Nivel.PRINCIPIANTE;

    @Column(name = "duracion_min", nullable = false)
    private int duracionMin;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    @Column(nullable = false, length = 10)
    private String idioma = "es";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.BORRADOR;

    @Column(nullable = false)
    private boolean destacado;

    /** Palabras clave separadas por comas, por ejemplo "java, poo". */
    @Column(length = 255)
    private String etiquetas;

    /** Último día en que el curso se ofrece; después sale del catálogo y no se puede avanzar. */
    @Column(name = "disponible_hasta")
    private LocalDate disponibleHasta;

    /** Nombre interno (UUID) de la imagen de portada subida desde el equipo. */
    @Column(name = "portada_archivo", length = 255)
    private String portadaArchivo;

    /** 0 = gratuito; mayor que 0 = se paga con Mercado Pago antes de matricularse. */
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal precio = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id")
    private Usuario instructor;

    /** Instructores que colaboran en el curso además del responsable. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "curso_instructores",
            joinColumns = @JoinColumn(name = "curso_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    @BatchSize(size = 50)
    private Set<Usuario> colaboradores = new LinkedHashSet<>();

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @Column(name = "publicado_en")
    private LocalDateTime publicadoEn;

    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<Seccion> secciones = new ArrayList<>();

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getObjetivos() { return objetivos; }
    public void setObjetivos(String objetivos) { this.objetivos = objetivos; }
    public String getRequisitos() { return requisitos; }
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }
    public String getPublicoObjetivo() { return publicoObjetivo; }
    public void setPublicoObjetivo(String publicoObjetivo) { this.publicoObjetivo = publicoObjetivo; }
    public Nivel getNivel() { return nivel; }
    public void setNivel(Nivel nivel) { this.nivel = nivel; }
    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int duracionMin) { this.duracionMin = duracionMin; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public boolean isDestacado() { return destacado; }
    public void setDestacado(boolean destacado) { this.destacado = destacado; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Usuario getInstructor() { return instructor; }
    public void setInstructor(Usuario instructor) { this.instructor = instructor; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public LocalDateTime getPublicadoEn() { return publicadoEn; }
    public void setPublicadoEn(LocalDateTime publicadoEn) { this.publicadoEn = publicadoEn; }
    public List<Seccion> getSecciones() { return secciones; }
    public String getEtiquetas() { return etiquetas; }
    public void setEtiquetas(String etiquetas) { this.etiquetas = etiquetas; }
    public LocalDate getDisponibleHasta() { return disponibleHasta; }
    public void setDisponibleHasta(LocalDate disponibleHasta) { this.disponibleHasta = disponibleHasta; }
    public String getPortadaArchivo() { return portadaArchivo; }
    public void setPortadaArchivo(String portadaArchivo) { this.portadaArchivo = portadaArchivo; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public boolean esDePago() { return precio != null && precio.signum() > 0; }
    public Set<Usuario> getColaboradores() { return colaboradores; }

    /** Responsable o colaborador: ambos pueden editar el curso y calificar. */
    public boolean esInstructor(Long usuarioId) {
        return instructor.getId().equals(usuarioId)
                || colaboradores.stream().anyMatch(c -> c.getId().equals(usuarioId));
    }

    /** true si ya pasó la fecha "disponible hasta". */
    public boolean finalizado() {
        return disponibleHasta != null && LocalDate.now().isAfter(disponibleHasta);
    }
}
