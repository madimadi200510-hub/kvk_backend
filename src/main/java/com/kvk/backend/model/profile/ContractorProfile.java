package com.kvk.backend.model.profile;

import com.kvk.backend.auth.model.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "contractor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "rating")
    @Builder.Default
    private Double rating = 0.0;

    @Column(name = "experience")
    private String experience;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContractorProfileSpecialization> specializations;
}
