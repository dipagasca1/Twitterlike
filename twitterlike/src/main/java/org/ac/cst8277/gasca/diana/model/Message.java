package org.ac.cst8277.gasca.diana.model;

import jakarta.persistence.*;

@Entity
@Table(name = "message")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    // Relación ManyToOne hacia User (el productor del mensaje)
    @ManyToOne
    @JoinColumn(name = "productor_id", nullable = false)
    private User productor;

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public User getProductor() { return productor; }
    public void setProductor(User productor) { this.productor = productor; }
}
