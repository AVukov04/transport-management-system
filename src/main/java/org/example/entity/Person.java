package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class Person extends BaseEntity {

    @Column(nullable = false)
    @NotBlank(message = "First name cannot be blank!")
    @Size(max = 30, message = "First name has to be with up to 30 characters!")
    @Pattern(regexp = "^([A-ZА-Я]).*", message = "First name has to start with capital letter!")
    private String firstName;

    @Column(nullable = false)
    @NotBlank(message = "Last name cannot be blank!")
    @Size(max = 30, message = "Last name has to be with up to 30 characters!")
    @Pattern(regexp = "^([A-ZА-Я]).*", message = "Last name has to start with capital letter!")
    private String lastName;

    @Column(nullable = false)
    @NotBlank(message = "Phone number cannot be blank!")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone number has to contain 7 to 15 digits, optionally starting with +!")
    private String phoneNumber;

    @Column(nullable = false)
    @NotBlank(message = "Email cannot be blank!")
    @Email(message = "Email is not valid!")
    @Size(max = 255, message = "Email has to be with up to 255 characters!")
    private String email;
}
