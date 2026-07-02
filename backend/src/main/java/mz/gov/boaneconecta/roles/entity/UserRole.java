package mz.gov.boaneconecta.roles.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mz.gov.boaneconecta.users.entity.User;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "user_roles")
@IdClass(UserRole.UserRoleId.class)
public class UserRole {

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Id
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public UserRole() {}

    public UserRole(User user, Role role) {
        this.user = user;
        this.role = role;
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public static UserRoleBuilder builder() { return new UserRoleBuilder(); }

    public static class UserRoleBuilder {
        private User user;
        private Role role;

        public UserRoleBuilder user(User user) { this.user = user; return this; }
        public UserRoleBuilder role(Role role) { this.role = role; return this; }
        public UserRole build() { return new UserRole(user, role); }
    }

    public static class UserRoleId implements Serializable {
        private UUID user;
        private UUID role;

        public UserRoleId() {}
        public UserRoleId(UUID user, UUID role) {
            this.user = user;
            this.role = role;
        }

        public UUID getUser() { return user; }
        public void setUser(UUID user) { this.user = user; }
        public UUID getRole() { return role; }
        public void setRole(UUID role) { this.role = role; }
    }
}
