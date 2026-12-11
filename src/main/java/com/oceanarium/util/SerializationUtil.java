package com.oceanarium.util;

import com.oceanarium.dao.AquariumDAO;
import com.oceanarium.dao.RatingDAO;
import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.Rating;
import java.io.*;
import java.util.List;

public class SerializationUtil {

    public static void serialize(List<Aquarium> aquariums, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(aquariums);
            System.out.println("Zapisano do pliku: " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Aquarium> deserialize(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (List<Aquarium>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void exportCSV(Aquarium aquarium, String filename, AquariumDAO aquariumDAO, RatingDAO ratingDAO) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("name,species,condition,age,weight,color,length");
            for (Fish fish : aquariumDAO.getFishByAquariumHQL(aquarium)) {
                pw.println(fish.name + "," + fish.species + "," + fish.condition + ","
                    + fish.age + "," + fish.weight + "," + fish.color + "," + fish.length);
            }
            pw.println();
            pw.println("rating,comment,date");
            for (Rating rating : ratingDAO.getByAquarium(aquarium)) {
                pw.println(rating.getValue() + "," + rating.getComment() + "," + rating.getDate());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}