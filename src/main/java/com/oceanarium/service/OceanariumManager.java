package com.oceanarium.service;

import com.oceanarium.dao.AquariumDAO;
import com.oceanarium.dao.FishDAO;
import com.oceanarium.dao.RatingDAO;
import com.oceanarium.exception.AquariumAlrdExistsException;
import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.FishCondition;
import com.oceanarium.model.Rating;
import java.util.List;
import java.util.Comparator;

public class OceanariumManager {
    
    private AquariumDAO aquariumDAO = new AquariumDAO();
    private FishDAO fishDAO = new FishDAO();
    private RatingDAO ratingDAO = new RatingDAO();

    public void addAquarium(String name, int capacity) throws AquariumAlrdExistsException {
        if(aquariumDAO.getByName(name) != null) {
            throw new AquariumAlrdExistsException("Aquarium already exists");
        }
        Aquarium a = new Aquarium(name, capacity);
        aquariumDAO.save(a);
    }

    public void removeAquarium(String name) {
        Aquarium aq = aquariumDAO.getByName(name);
        if(aq != null) aquariumDAO.delete(aq);
    }

    public List<Aquarium> getAll() {
        List<Aquarium> list = aquariumDAO.getAll();
        for(Aquarium aq : list) {
            aq.ratingCount = ratingDAO.getCount(aq);
            aq.averageRating = ratingDAO.getAverage(aq);
        }
        return list;
    }

    public List<Aquarium> findEmpty() {
        return aquariumDAO.getAll().stream()
            .filter(aq -> aq.fishList.isEmpty())
            .toList();
    }

    public void summary() {
        for(Aquarium aq : aquariumDAO.getAll()) {
            System.out.println("Aquarium name: " + aq.aquariumName);
            System.out.println("Occupancy: " + (((double)aq.fishList.size()/aq.maxCapacity)*100)+"%");
        }
    }

    public int countAllFish() {
        return fishDAO.getAll().size();
    }

    public List<Fish> findSick() {
        return fishDAO.getAll().stream()
            .filter(f -> f.condition == FishCondition.Chora)
            .toList();
    }

    public List<Aquarium> sortByLoad() {
        List<Aquarium> sort = aquariumDAO.getAll();
        sort.sort(Comparator.comparingDouble(aq -> (double)aq.fishList.size() / aq.maxCapacity));
        return sort;
    }

    public List<Fish> findByCondition(FishCondition condition) {
    return fishDAO.getByCondition(condition);
    }
    
    public void addRating(Aquarium aquarium, int value, String comment) {
    Rating rating = new Rating(value, aquarium, comment);
    ratingDAO.save(rating);
    }

    public long getRatingCount(Aquarium aq) {
    return ratingDAO.getCount(aq);
    }

    public double getRatingAverage(Aquarium aq) {
    return ratingDAO.getAverage(aq);
    }
    public AquariumDAO getAquariumDAO() { return aquariumDAO; }
    public FishDAO getFishDAO() { return fishDAO; }
    public RatingDAO getRatingDAO() { return ratingDAO; }
}