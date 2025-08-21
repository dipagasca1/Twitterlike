package org.ac.cst8277.gasca.diana.DTO;

import java.util.List;

public class UserDTO {
    private Long id;
    private String username;
    private List<String> roles;
    private List<String> messages;
    private List<String> followers; // Usuarios que me siguen
    private List<String> following; // Usuarios a los que sigo

    public UserDTO(Long id, String username, List<String> roles,
                   List<String> messages, List<String> followers, List<String> following) {
        this.id = id;
        this.username = username;
        this.roles = roles;
        this.messages = messages;
        this.followers = followers;
        this.following = following;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public List<String> getMessages() { return messages; }
    public void setMessages(List<String> messages) { this.messages = messages; }

    public List<String> getFollowers() { return followers; }
    public void setFollowers(List<String> followers) { this.followers = followers; }

    public List<String> getFollowing() { return following; }
    public void setFollowing(List<String> following) { this.following = following; }
}
