package ust.servicetool.service.security.domain.registration;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.security.domain.auth.UserAuth;

import java.time.ZonedDateTime;

@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@Entity
@Table(name = "user_registration_token")
public class UserRegistrationToken extends BaseEntity {

    @Column(name = "token_hash")
    private String tokenHash;
    @Column(name = "expires_at")
    private ZonedDateTime expiresAt;
    @Column(name = "used")
    private Boolean used;
    @ManyToOne
    @JoinColumn(name = "user_auth_id")
    private UserAuth userAuth;
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
