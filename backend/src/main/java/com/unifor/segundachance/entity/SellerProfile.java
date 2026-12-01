package com.unifor.segundachance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "seller_profiles", uniqueConstraints =
        @UniqueConstraint(name = "uk_seller_profiles_user", columnNames = "user_id"))
public class SellerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seller_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "store_name", nullable = false, length = 100)
    private String storeName;

    protected SellerProfile() {}
    public SellerProfile(User user, String storeName) {
        this.user = user;
        this.storeName = storeName;
    }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getStoreName() { return storeName; }
}
