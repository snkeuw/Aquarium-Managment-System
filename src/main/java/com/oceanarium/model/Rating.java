package com.oceanarium.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "rating")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "value", nullable = false)
    private int value; // 0-5

    @ManyToOne
    @JoinColumn(name = "aquarium_id", nullable = false)
    private Aquarium aquarium;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "comment", nullable = false)
    private String comment;

    public Rating() {}

    public Rating(int value, Aquarium aquarium, String comment) {
        this.value = value;
        this.aquarium = aquarium;
        this.comment = comment;
        this.date = LocalDate.now();
    }

    public int getId() { return id; }
    public int getValue() { return value; }
    public Aquarium getAquarium() { return aquarium; }
    public LocalDate getDate() { return date; }
    public String getComment() { return comment; }
}