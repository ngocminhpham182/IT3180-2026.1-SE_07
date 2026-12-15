package com.example.bluemoon.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "household")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Household {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "household_code", nullable = false, length = 30)
    private String householdCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "apartment_id")
    private Apartment apartment;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "household")
    @Builder.Default
    private List<Resident> residents = new ArrayList<>();

    public Long getApartmentId() {
        return apartment != null ? apartment.getId() : null;
    }

    public String getApartmentNo() {
        return apartment != null ? apartment.getApartmentNo() : null;
    }

    public Short getFloor() {
        return apartment != null ? apartment.getFloor() : null;
    }

    public BigDecimal getArea() {
        return apartment != null ? apartment.getArea() : null;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = "ACTIVE";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public static class HouseholdBuilder {
        private Apartment ensureApartment() {
            if (this.apartment == null) {
                this.apartment = new Apartment();
            }
            return this.apartment;
        }

        public HouseholdBuilder apartmentNo(String apartmentNo) {
            ensureApartment().setApartmentNo(apartmentNo);
            return this;
        }

        public HouseholdBuilder floor(Short floor) {
            ensureApartment().setFloor(floor);
            return this;
        }

        public HouseholdBuilder area(BigDecimal area) {
            ensureApartment().setArea(area);
            return this;
        }
    }
}
