package com.corazonmio.cupido.domain.profile.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.profile.enums.GenderIdentity;
import com.corazonmio.cupido.domain.profile.enums.SexualOrientation;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_profiles", uniqueConstraints = @UniqueConstraint(name = "uq_user_profiles_user_id", columnNames = "user_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "profile_id", nullable = false, updatable = false)
    private UUID profileId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender_identity", nullable = false)
    private GenderIdentity genderIdentity;

    @Enumerated(EnumType.STRING)
    @Column(name = "sexual_orientation", nullable = false)
    private SexualOrientation sexualOrientation;

    @Column(name = "instagram_username")
    private String instagramUsername;

    @Column(name = "instagram_visible", nullable = false)
    private boolean instagramVisible;

    @Column(name = "same_city_only", nullable = false)
    private boolean sameCityOnly;

    @Column(name = "matching_enabled", nullable = false)
    private boolean matchingEnabled;

    @Column(name = "profile_completed", nullable = false)
    private boolean profileCompleted;

    @Column(name = "sensitive_data_consent", nullable = false)
    private boolean sensitiveDataConsent;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_profile_preferred_genders", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "gender_identity", nullable = false)
    private Set<GenderIdentity> preferredGenders = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserProfile(User user) {
        this.user = user;
    }

    public void update(LocalDate birthDate, String city, String country,
            GenderIdentity genderIdentity, SexualOrientation sexualOrientation,
            String instagramUsername, boolean instagramVisible, boolean sameCityOnly,
            boolean matchingEnabled, boolean sensitiveDataConsent,
            Set<GenderIdentity> preferredGenders) {
        this.birthDate = birthDate;
        this.city = city;
        this.country = country;
        this.genderIdentity = genderIdentity;
        this.sexualOrientation = sexualOrientation;
        this.instagramUsername = instagramUsername;
        this.instagramVisible = instagramVisible;
        this.sameCityOnly = sameCityOnly;
        this.matchingEnabled = matchingEnabled;
        this.profileCompleted = true;
        this.sensitiveDataConsent = sensitiveDataConsent;
        this.preferredGenders.clear();
        this.preferredGenders.addAll(preferredGenders);
    }
}
