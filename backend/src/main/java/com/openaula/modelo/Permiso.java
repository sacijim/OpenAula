package com.openaula.modelo;

import jakarta.persistence.*;

/** Acción concreta que un rol puede realizar (por ejemplo CURSOS_CREAR). */
@Entity
@Table(name = "permisos")
public class Permiso {

    public static final String USUARIOS_VER = "USUARIOS_VER";
    public static final String USUARIOS_GESTIONAR = "USUARIOS_GESTIONAR";
    public static final String CURSOS_VER = "CURSOS_VER";
    public static final String CURSOS_CREAR = "CURSOS_CREAR";
    public static final String CURSOS_PUBLICAR = "CURSOS_PUBLICAR";
    public static final String EVALUACIONES_GESTIONAR = "EVALUACIONES_GESTIONAR";
    public static final String MATRICULAS_GESTIONAR = "MATRICULAS_GESTIONAR";
    public static final String REPORTES_VER = "REPORTES_VER";
    public static final String CONFIGURACION_GESTIONAR = "CONFIGURACION_GESTIONAR";
    public static final String CERTIFICADOS_GESTIONAR = "CERTIFICADOS_GESTIONAR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String descripcion;

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
}
