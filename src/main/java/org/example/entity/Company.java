package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "company")
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Company extends BaseEntity {

    @Column(nullable = false)
    @NotBlank(message = "Company name cannot be blank!")
    @Size(max = 50, message = "Company name has to be with up to 50 characters!")
    @Pattern(regexp = "^([A-ZА-Я]).*", message = "Company name has to start with capital letter!")
    private String name;

    @Column(nullable = false)
    @NotBlank(message = "Address cannot be blank!")
    @Size(max = 100, message = "Address has to be with up to 100 characters!")
    private String address;

    @Column(nullable = false)
    @NotBlank(message = "Phone number cannot be blank!")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone number has to contain 7 to 15 digits, optionally starting with +!")
    private String phoneNumber;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email cannot be blank!")
    @Email(message = "Email is not valid!")
    @Size(max = 255, message = "Email has to be with up to 255 characters!")
    private String email;

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Employee> employees = new HashSet<>();

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Vehicle> vehicles = new HashSet<>();

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Transport> transports = new HashSet<>();
}
