package com.oceanarium.model;
import java.io.Serializable;

import jakarta.persistence.*;

@Entity
@Table(name = "fish")
public class Fish implements Comparable<Fish>, Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    public String name;

    @Column(name = "species")
    public String species;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition")
    public FishCondition condition;

    @Column(name = "age")
    public int age;

    @Column(name = "weight")
    public double weight;

    @Column(name = "color")
    public String color;

    @Column(name = "length")
    public double length;

    @ManyToOne
    @JoinColumn(name = "aquarium_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Aquarium aquarium;

    public Fish() {} // wymagany przez Hibernate

    public Fish(String name, String species, FishCondition condition, int age, double weight, String color, double length){
        this.name=name; this.species=species; this.condition=condition;
        this.age=age; this.weight=weight; this.color=color; this.length=length;
    }

    public int getId() { return id; }
    public Aquarium getAquarium() { return aquarium; }
    public void setAquarium(Aquarium aquarium) { this.aquarium = aquarium; }

    public void print(){
        System.out.println("Name: "+ name);
        System.out.println("Species: "+ species);
        System.out.println("Condition: "+ condition);
        System.out.println("Age: "+ age);
        System.out.println("Weight: "+ weight);
        System.out.println("Color: "+ color);
        System.out.println("Length: "+ length);
    }

    @Override
    public int compareTo(Fish oth){
        int result=this.name.compareTo(oth.name);
        if(result==0){
            int result2=this.species.compareTo(oth.species);
            if(result2==0){
                return Integer.compare(this.age, oth.age);
            }
            else{return result2;}
        }
        else{return result;}
    }
}