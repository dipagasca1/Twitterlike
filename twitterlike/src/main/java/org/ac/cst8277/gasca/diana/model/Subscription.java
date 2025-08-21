package org.ac.cst8277.gasca.diana.model;

import jakarta.persistence.*;

@Entity
@Table(name = "subscription")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Usuario que produce el contenido
    @ManyToOne
    @JoinColumn(name = "productor_id")
    private User productor;

    // Usuario que sigue al productor
    @ManyToOne
    @JoinColumn(name = "subscriptor_id")
    private User subscriptor;

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getProductor() { return productor; }
    public void setProductor(User productor) { this.productor = productor; }

    public User getSubscriptor() { return subscriptor; }
    public void setSubscriptor(User subscriptor) { this.subscriptor = subscriptor; }
}
