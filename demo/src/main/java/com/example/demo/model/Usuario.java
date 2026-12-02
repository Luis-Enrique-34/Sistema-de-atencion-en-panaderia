package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "Entre 3 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._-]*$", message = "Solo letras, números, punto, guion y guion bajo, sin espacios")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    @Size(max = 120, message = "Máximo 120 caracteres")
    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Pattern(regexp = "^$|^9\\d{8}$", message = "Celular de 9 dígitos que empiece con 9")
    @Column(name = "telefono", length = 9)
    private String telefono;

    @Size(max = 150, message = "Máximo 150 caracteres")
    @Column(name = "direccion", length = 150)
    private String direccion;

    @NotNull(message = "Selecciona un rol")
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Rol role = Rol.CLIENTE;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public boolean isAdmin() {
        return role == Rol.ADMIN;
    }

    public boolean isPanadero() {
        return role == Rol.PANADERO;
    }

    public boolean isCliente() {
        return role == Rol.CLIENTE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public Rol getRole() { return role; }
    public void setRole(Rol role) { this.role = role; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
