package com.oceanarium.model;

import com.oceanarium.exception.AquariumFullException;
import com.oceanarium.exception.FishAlrdExistsException;
import com.oceanarium.exception.FishNotFoundException;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
@Entity
@Table(name = "aquarium")
public class Aquarium implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "aquarium_name")
    public String aquariumName;

    @Column(name = "max_capacity")
    public int maxCapacity;

    @OneToMany(mappedBy = "aquarium", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<Fish> fishList = new ArrayList<>();

    public Aquarium() {}
    @Transient
    public long ratingCount;

    @Transient
    public double averageRating;


    public Aquarium(String aquariumName, int maxCapacity){
        this.aquariumName=aquariumName;
        this.maxCapacity=maxCapacity;
        this.fishList=new ArrayList<>();
    }

    public int getId() { return id; }

    public void addFish(Fish fish) throws AquariumFullException, FishAlrdExistsException{
        for(int i=0; i<fishList.size();i++){
            int result=fish.compareTo(fishList.get(i));
            if(result==0){ 
                throw new FishAlrdExistsException("Fish already exists");
            }
        }
        if(fishList.size()==maxCapacity){
            throw new AquariumFullException("Aquarium full");
        }
        fish.setAquarium(this);
        fishList.add(fish);
    }

    public void removeFish(Fish fish){
        fishList.remove(fish);
    }

    public void moveFish(Fish fish, Aquarium aq) throws AquariumFullException, FishAlrdExistsException{
        removeFish(fish);
        aq.addFish(fish);
    }

    public void changeCondition(Fish fish, FishCondition condition){
        fish.condition=condition;
    }

    public void changeAge(Fish fish, int age){
        fish.age=age;
    }

    public int countByCondition(FishCondition condition){
        int count=0;
        for(int i=0;i<fishList.size();i++){
            if(fishList.get(i).condition==condition){
                count++;
            }
        }
        return count;
    }

    public List<Fish> sortByName(){
        List<Fish> sort=new ArrayList<>(fishList);
        sort.sort(Comparator.comparing(f->f.name));
        return sort;
    }

    public List<Fish> sortByWeight(){
        List<Fish> sort=new ArrayList<>(fishList);
        sort.sort(Comparator.comparingDouble((Fish f)->f.weight));
        return sort;
    }

    public Fish search(String name) throws FishNotFoundException{
        for(int i=0; i<fishList.size();i++){
            Fish cur=fishList.get(i);
            if(name.equals(cur.name)){
                return cur;
            }
        }
        throw new FishNotFoundException(name + " not found");
    }

    public List<Fish> searchPartial(String text) throws FishNotFoundException{
        List<Fish> sP=new ArrayList<>();
        for(int i=0; i<fishList.size();i++){
            Fish cur=fishList.get(i);
            if(cur.name.toLowerCase().contains(text) || cur.species.toLowerCase().contains(text)){
                sP.add(cur);
            }
        }
        if(sP.size()==0){throw new FishNotFoundException("No matches found");}
        return sP;
    }

    public void summary(){
        for(int i=0; i<fishList.size();i++){
            Fish cur=fishList.get(i);
            cur.print();
        }
    }

    public Fish max() {
        return Collections.max(fishList);
    }
}