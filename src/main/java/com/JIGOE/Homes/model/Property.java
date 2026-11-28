package com.JIGOE.Homes.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "property")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 200)
    private String description;
    @Column(nullable = false)
    private BigDecimal rentFee;
    private BigDecimal cautionFee;
    private BigDecimal agentFee;
    private BigDecimal otherFee;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String area;
    private String landmark;
    private Double latitude;
    private Double longitude;
    private String propertyType;
    private int bathrooms;
    private int bedrooms;


    @Enumerated(EnumType.STRING)
    private PropertyStatus status = PropertyStatus.AVAILABLE;

    @ManyToOne
    @JoinColumn(name = "lister_id")
    private User lister;


    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PropertyImage> images= new ArrayList<>();
}
