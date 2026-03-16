package com.gft.desafio_api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name = "users")
public class User implements UserDetails {

    public interface CreateUser {
    }

    public interface UpdateUser {        
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private Long id;

    @Column(name = "name", length = 450, nullable = false)
    @NotBlank(message = "Nome é obrigatório", groups = {CreateUser.class, UpdateUser.class})
    @Size(min = 2, max = 450, groups = {CreateUser.class, UpdateUser.class})
    private String name;

    @Column(name = "email", length = 250, nullable = false, unique = true)
    @NotBlank(message = "email é obrigatório", groups = {CreateUser.class, UpdateUser.class})
    @Size(min = 2, max = 250, groups = {CreateUser.class, UpdateUser.class})
    @Email(message = "Insira um email válido", groups = {CreateUser.class, UpdateUser.class})
    private String email;

    @JsonProperty(access = Access.WRITE_ONLY)
    @Column(name = "password", length = 100, nullable = false)
    @NotBlank(message = "Senha é obrigatória", groups = {CreateUser.class, UpdateUser.class})
    @Size(min = 8, max = 20, groups = {CreateUser.class, UpdateUser.class})
    private String password;

    @Column(name = "endereco", length = 450, nullable = false)
    @NotBlank(message = "Endereço é obrigatório", groups = {CreateUser.class, UpdateUser.class})
    @Size(min = 2, max = 450, groups = {CreateUser.class, UpdateUser.class})
    private String endereco;


    public User() {
    }

    public User(Long id, String name, String email, String password, String endereco) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.endereco = endereco;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEndereco() {
        return this.endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public User id(Long id) {
        setId(id);
        return this;
    }

    public User name(String name) {
        setName(name);
        return this;
    }

    public User email(String email) {
        setEmail(email);
        return this;
    }

    public User password(String password) {
        setPassword(password);
        return this;
    }

    public User endereco(String endereco) {
        setEndereco(endereco);
        return this;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof User)) {
            return false;
        }
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(name, user.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email);
    }

    @Override
    public String toString() {
        return "{" +
            " id='" + getId() + "'" +
            ", name='" + getName() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
    
}
