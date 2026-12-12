package kh.edu.istad.restapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "e1_customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(unique = true, length = 38)
    private String email;
    @Column(unique = true, length = 10)
    private String phoneNumber;
    @Column(nullable = false)
    private Boolean status;

    @OneToOne
    private User user;
}
