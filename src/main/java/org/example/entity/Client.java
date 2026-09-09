package org.example.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "client")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Client extends Person {

    @OneToMany(mappedBy = "client")
    @ToString.Exclude
    private Set<Transport> transports = new HashSet<>();
}
