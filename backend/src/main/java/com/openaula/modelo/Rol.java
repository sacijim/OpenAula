package com.openaula.modelo;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/** Rol de un usuario: ADMINISTRADOR, INSTRUCTOR o ESTUDIANTE. */
@Entity
@Table(name = "roles")
public class Rol {

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String ESTUDIANTE = "ESTUDIANTE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre;

    @Column(length = 150)
    private String descripcion;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rol_permisos",
            joinColumns = @JoinColumn(name = "rol_id"),
            inverseJoinColumns = @JoinColumn(name = "permiso_id"))
    private Set<Permiso> permisos = new HashSet<>();

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Set<Permiso> getPermisos() { return permisos; }
}
