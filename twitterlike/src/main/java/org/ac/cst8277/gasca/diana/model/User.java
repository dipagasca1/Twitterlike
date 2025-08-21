package org.ac.cst8277.gasca.diana.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(columnDefinition = "BINARY(16)", unique = true)
    private UUID token;

    @Column
    private LocalDateTime tokenExpiry;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_role",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "productor", fetch = FetchType.LAZY)
    private Set<Message> messages = new HashSet<>();

    
 // Usuarios que me siguen
    @OneToMany(mappedBy = "productor", fetch = FetchType.LAZY)
    private Set<Subscription> subscribers = new HashSet<>();

    // Usuarios a los que sigo
    @OneToMany(mappedBy = "subscriptor", fetch = FetchType.LAZY)
    private Set<Subscription> subscriptions = new HashSet<>();

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public UUID getToken() { return token; }
    public void setToken(UUID token) { this.token = token; }

    public LocalDateTime getTokenExpiry() { return tokenExpiry; }
    public void setTokenExpiry(LocalDateTime tokenExpiry) { this.tokenExpiry = tokenExpiry; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    public Set<Message> getMessages() { return messages; }
    public void setMessages(Set<Message> messages) { this.messages = messages; }

    public Set<Subscription> getSubscriptions() { return subscriptions; }
    public void setSubscriptions(Set<Subscription> subscriptions) { this.subscriptions = subscriptions; }

    public Set<Subscription> getSubscribers() { return subscribers; }
    public void setSubscribers(Set<Subscription> subscribers) { this.subscribers = subscribers; }
}

