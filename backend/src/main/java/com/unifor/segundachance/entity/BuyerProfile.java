package com.unifor.segundachance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "buyer_profiles", uniqueConstraints =
        @UniqueConstraint(name = "uk_buyer_profiles_user", columnNames = "user_id"))
public class BuyerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "buyer_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    protected BuyerProfile() {}
    public BuyerProfile(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
}
