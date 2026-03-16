package com.gft.desafio_api.DTOs;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

public class UserResponse {

    @NotBlank
    private String name;

    @NotBlank
    private String email;


    public UserResponse() {
    }

    public UserResponse(String name, String email) {
        this.name = name;
        this.email = email;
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

    public UserResponse name(String name) {
        setName(name);
        return this;
    }

    public UserResponse email(String email) {
        setEmail(email);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof UserResponse)) {
            return false;
        }
        UserResponse userResponse = (UserResponse) o;
        return Objects.equals(name, userResponse.name) && Objects.equals(email, userResponse.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, email);
    }

    @Override
    public String toString() {
        return "{" +
            " name='" + getName() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }    

}
