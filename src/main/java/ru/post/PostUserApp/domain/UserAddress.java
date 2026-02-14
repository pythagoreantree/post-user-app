package ru.post.PostUserApp.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "postal_code", length = 6)
    private String postalCode;

    @Column(name = "country", nullable = false, length = 100)
    private String country = "Россия";

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "street", nullable = false, length = 200)
    private String street;

    @Column(name = "house", nullable = false, length = 20)
    private String house;

    @Column(name = "building", length = 10)
    private String building;

    @Column(name = "apartment", length = 10)
    private String apartment;

    @Column(name = "address_type", length = 50)
    private String addressType = "REGISTRATION";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}