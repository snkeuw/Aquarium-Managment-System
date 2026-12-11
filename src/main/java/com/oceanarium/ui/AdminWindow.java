package com.oceanarium.ui;

import java.util.ArrayList;
import javax.swing.*;
import com.oceanarium.exception.AquariumAlrdExistsException;
import com.oceanarium.exception.AquariumFullException;
import com.oceanarium.exception.FishAlrdExistsException;
import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.FishCondition;
import com.oceanarium.service.OceanariumManager;
import com.oceanarium.util.SerializationUtil;
import java.awt.GridLayout;
import java.awt.BorderLayout;


public class AdminWindow extends JFrame {
    OceanariumManager manager;
    GenericTableModel<Fish> fishModel;
    GenericTableModel<Aquarium> aquariumModel;

    public AdminWindow(OceanariumManager manager) {
        this.manager = manager;
        setTitle("Admin Panel");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] fishColumns = {"Name", "Species", "Condition", "Age", "Weight"};
        String[] aquariumColumns = {"Name", "Fish count", "Max capacity", "Ratings count", "Average rating"};

        fishModel = new GenericTableModel<>(new ArrayList<>(), fishColumns);
        aquariumModel = new GenericTableModel<>(manager.getAll(), aquariumColumns);

        JTable fishTable = new JTable(fishModel);
        JTable aquariumTable = new JTable(aquariumModel);

        JButton addAquarium = new JButton("Add Aquarium");
        addAquarium.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter aquarium name:");
            String capacityStr = JOptionPane.showInputDialog(this, "Enter capacity:");
            if(name != null && capacityStr != null) {
                try {
                    int capacity = Integer.parseInt(capacityStr);
                    manager.addAquarium(name, capacity);
                    aquariumModel.setData(manager.getAll());
                } catch(AquariumAlrdExistsException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                } catch(NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Capacity must be a number!");
                }
            }
        });

        JButton removeAquarium = new JButton("Remove Aquarium");
        removeAquarium.addActionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow >= 0) {
                Aquarium selected = manager.getAll().get(selectedRow);
                manager.removeAquarium(selected.aquariumName);
                aquariumModel.setData(manager.getAll());
                fishModel.setData(new ArrayList<>());
            } else {
                JOptionPane.showMessageDialog(this, "Select an aquarium first!");
            }
        });

        JButton addFish = new JButton("Add Fish");
        addFish.addActionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Select an aquarium first!");
                return;
            }
            String name = JOptionPane.showInputDialog(this, "Name:");
            String species = JOptionPane.showInputDialog(this, "Species:");
            String ageStr = JOptionPane.showInputDialog(this, "Age:");
            String weightStr = JOptionPane.showInputDialog(this, "Weight:");
            String color = JOptionPane.showInputDialog(this, "Color:");
            String lengthStr = JOptionPane.showInputDialog(this, "Length:");

            if(name != null && species != null && ageStr != null && weightStr != null) {
                try {
                    Aquarium aq = manager.getAll().get(selectedRow);
                    Fish fish = new Fish(name, species, FishCondition.Zdrowa,
                        Integer.parseInt(ageStr), Double.parseDouble(weightStr),
                        color, Double.parseDouble(lengthStr));
                    aq.addFish(fish);
                    manager.getAquariumDAO().update(aq);
                    fishModel.setData(new ArrayList<>(aq.fishList));
                    aquariumModel.setData(manager.getAll());
                } catch(AquariumFullException | FishAlrdExistsException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                } catch(NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Age/Weight/Length must be numbers!");
                }
            }
        });

        JButton removeFish = new JButton("Remove Fish");
        removeFish.addActionListener(e -> {
            int selectedRow = fishTable.getSelectedRow();
            if(selectedRow >= 0) {
                Fish selected = fishModel.getData().get(selectedRow);
                int aqRow = aquariumTable.getSelectedRow();
                Aquarium aq = manager.getAll().get(aqRow);
                aq.removeFish(selected);
                manager.getFishDAO().delete(selected);
                fishModel.setData(new ArrayList<>(aq.fishList));
                aquariumModel.setData(manager.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Select a fish first!");
            }
        });

        JButton changeCondition = new JButton("Change Condition");
        changeCondition.addActionListener(e -> {
            int selectedRow = fishTable.getSelectedRow();
            if(selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Select a fish first!");
                return;
            }
            int aqRow = aquariumTable.getSelectedRow();
            if(aqRow < 0) {
                JOptionPane.showMessageDialog(this, "Select an aquarium first!");
                return;
            }
            FishCondition chosen = (FishCondition) JOptionPane.showInputDialog(
                this, "Select condition:", "Change Condition",
                JOptionPane.PLAIN_MESSAGE, null,
                FishCondition.values(), FishCondition.Zdrowa
            );
            if(chosen != null) {
                Fish selected = fishModel.getData().get(selectedRow);
                Aquarium aq = manager.getAll().get(aqRow);
                aq.changeCondition(selected, chosen);
                manager.getFishDAO().update(selected);
                fishModel.setData(new ArrayList<>(aq.fishList));
            }
        });

                JButton exportCSV = new JButton("Export CSV");
        exportCSV.addActionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Select an aquarium first!");
                return;
            }
            Aquarium aq = manager.getAll().get(selectedRow);
            SerializationUtil.exportCSV(aq, aq.aquariumName + ".csv", manager.getAquariumDAO(), manager.getRatingDAO());
            JOptionPane.showMessageDialog(this, "Exported to " + aq.aquariumName + ".csv");
        });

        JScrollPane fishScroll = new JScrollPane(fishTable);
        JScrollPane aquariumScroll = new JScrollPane(aquariumTable);

        aquariumTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow >= 0) {
                Aquarium selected = manager.getAll().get(selectedRow);
                fishModel.setData(new ArrayList<>(selected.fishList));
            }
        });

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            new LoginWindow(manager);
            dispose();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addAquarium);
        buttonPanel.add(removeAquarium);
        buttonPanel.add(addFish);
        buttonPanel.add(removeFish);
        buttonPanel.add(logout);
        buttonPanel.add(changeCondition);
        buttonPanel.add(exportCSV);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.add(aquariumScroll);
        mainPanel.add(fishScroll);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        setVisible(true);
    }
}