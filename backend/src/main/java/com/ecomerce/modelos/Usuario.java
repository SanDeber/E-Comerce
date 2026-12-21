package com.ecomerce.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario extends EntidadBase {

    /** Siempre en minúsculas. */
    @Column(nullable = false, unique = true)
    private String email;

    /** Hash de la contraseña, nunca el texto original. */
    @Column(nullable = false)
    private String contrasenia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    protected Usuario() {}

    public Usuario(String email, String contrasenia, Rol rol) {
        this.email = email;
        this.contrasenia = contrasenia;
        this.rol = rol;
    }

    public String getEmail() {
        return email;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public Rol getRol() {
        return rol;
    }
}
