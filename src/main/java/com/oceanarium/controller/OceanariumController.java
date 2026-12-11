package com.oceanarium.controller;

import com.oceanarium.exception.AquariumAlrdExistsException;
import com.oceanarium.exception.AquariumFullException;
import com.oceanarium.exception.FishAlrdExistsException;
import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.FishCondition;
import com.oceanarium.service.OceanariumManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class OceanariumController {

    private final OceanariumManager manager = new OceanariumManager();

    // 1. POST ryba dodanie
    @PostMapping("/api/animal")
    public ResponseEntity<?> addFish(@RequestBody Map<String, Object> body) {
        try {
            String aquariumName = (String) body.get("aquariumName");
            String name = (String) body.get("name");
            String species = (String) body.get("species");
            String condition = (String) body.get("condition");
            int age = (int) body.get("age");
            double weight = ((Number) body.get("weight")).doubleValue();
            String color = (String) body.get("color");
            double length = ((Number) body.get("length")).doubleValue();

            Aquarium aq = manager.getAquariumDAO().getByName(aquariumName);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");

            Fish fish = new Fish(name, species, FishCondition.valueOf(condition), age, weight, color, length);
            aq.addFish(fish);
            manager.getAquariumDAO().update(aq);
            return ResponseEntity.status(201).body(name + " added!");
        } catch(AquariumFullException | FishAlrdExistsException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 2. DELETE ryba
    @DeleteMapping("/api/animal/{id}")
    public ResponseEntity<?> deleteFish(@PathVariable int id) {
        try {
            List<Fish> all = manager.getFishDAO().getAll();
            Fish fish = all.stream().filter(f -> f.getId() == id).findFirst().orElse(null);
            if(fish == null) return ResponseEntity.status(404).body("Fish not found");
            manager.getFishDAO().delete(fish);
            return ResponseEntity.ok("Fish deleted");
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 3. GET o rybie
    @GetMapping("/api/animal/{id}")
    public ResponseEntity<?> getFish(@PathVariable int id) {
        try {
            List<Fish> all = manager.getFishDAO().getAll();
            Fish fish = all.stream().filter(f -> f.getId() == id).findFirst().orElse(null);
            if(fish == null) return ResponseEntity.status(404).body("Fish not found");
            return ResponseEntity.ok(fish);
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 4. GET csv
    @GetMapping("/api/animalshelter/csv")
    public ResponseEntity<?> getCSV(@RequestParam String name) {
        try {
            Aquarium aq = manager.getAquariumDAO().getByName(name);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");
            StringBuilder sb = new StringBuilder();
            sb.append("name,species,condition,age,weight,color,length\n");
            for(Fish f : manager.getAquariumDAO().getFishByAquariumHQL(aq)) {
                sb.append(f.name+","+f.species+","+f.condition+","+f.age+","+f.weight+","+f.color+","+f.length+"\n");
            }
            return ResponseEntity.ok(sb.toString());
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 5. GET wszystkie akw
    @GetMapping("/api/sheltermanager")
    public ResponseEntity<?> getAllAquariums() {
        try {
            return ResponseEntity.ok(manager.getAll());
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 6. POST akwarium
    @PostMapping("/api/animalshelter")
    public ResponseEntity<?> addAquarium(@RequestBody Map<String, Object> body) {
        try {
            String name = (String) body.get("name");
            int capacity = (int) body.get("capacity");
            manager.addAquarium(name, capacity);
            return ResponseEntity.status(201).body("Aquarium added!");
        } catch(AquariumAlrdExistsException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 7. DELETE akwarium
    @DeleteMapping("/api/animalshelter/{id}")
    public ResponseEntity<?> deleteAquarium(@PathVariable int id) {
        try {
            List<Aquarium> all = manager.getAll();
            Aquarium aq = all.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");
            manager.removeAquarium(aq.aquariumName);
            return ResponseEntity.ok("Aquarium deleted");
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 8. GET ryby w akw
    @GetMapping("/api/animalshelter/{id}/animal")
    public ResponseEntity<?> getFishInAquarium(@PathVariable int id) {
        try {
            List<Aquarium> all = manager.getAll();
            Aquarium aq = all.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");
            return ResponseEntity.ok(aq.fishList);
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 9. GET zapelnienie
    @GetMapping("/api/animalshelter/{id}/fill")
    public ResponseEntity<?> getFill(@PathVariable int id) {
        try {
            List<Aquarium> all = manager.getAll();
            Aquarium aq = all.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");
            double fill = ((double) aq.fishList.size() / aq.maxCapacity) * 100;
            return ResponseEntity.ok(fill + "%");
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // 10. POST ocena
    @PostMapping("/api/rating")
    public ResponseEntity<?> addRating(@RequestBody Map<String, Object> body) {
        try {
            String aquariumName = (String) body.get("aquariumName");
            int value = (int) body.get("value");
            String comment = (String) body.get("comment");

            if(value < 0 || value > 5) return ResponseEntity.status(400).body("Rating must be 0-5");

            Aquarium aq = manager.getAquariumDAO().getByName(aquariumName);
            if(aq == null) return ResponseEntity.status(404).body("Aquarium not found");

            manager.addRating(aq, value, comment);
            return ResponseEntity.status(201).body("Rating added!");
        } catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}
