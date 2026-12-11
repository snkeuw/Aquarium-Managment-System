package com.oceanarium.ui;

import com.oceanarium.exception.FishNotFoundException;
import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import com.oceanarium.model.FishCondition;
import com.oceanarium.service.OceanariumManager;
import javax.swing.*;

import java.util.ArrayList;
import java.util.List;
import java.awt.GridLayout;
import java.awt.BorderLayout;

public class UserWindow extends JFrame {

    OceanariumManager manager;
    GenericTableModel<Fish> fishModel;
    GenericTableModel<Aquarium> aquariumModel;

    public UserWindow(OceanariumManager manager) {
        this.manager = manager;
        setTitle("User Panel");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] fishColumns = {"Name", "Species", "Condition", "Age", "Weight"};
        String[] aquariumColumns = {"Name", "Fish count", "Max capacity", "Ratings count", "Average rating"};

        fishModel = new GenericTableModel<>(new ArrayList<>(), fishColumns);
        aquariumModel = new GenericTableModel<>(manager.getAll(), aquariumColumns);

        JTable fishTable = new JTable(fishModel);
        JTable aquariumTable = new JTable(aquariumModel);

        JTextField filterField = new JTextField(20);
        filterField.addActionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow >= 0) {
                try {
                    Aquarium selected = manager.getAll().get(selectedRow);
                    List<Fish> filtered = selected.searchPartial(filterField.getText());
                    fishModel.setData(filtered);
                } catch(FishNotFoundException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        JComboBox<String> conditionBox = new JComboBox<>(new String[]{"All", "Zdrowa", "Chora", "W_trakcie_leczenia", "Kwarantanna"});
        conditionBox.addActionListener(e -> {
            String chosen = (String) conditionBox.getSelectedItem();
            int selectedRow = aquariumTable.getSelectedRow();
            if(chosen.equals("All")) {
                if(selectedRow >= 0) {
                    Aquarium selected = manager.getAll().get(selectedRow);
                    fishModel.setData(new ArrayList<>(selected.fishList));
                }
            } else {
                FishCondition condition = FishCondition.valueOf(chosen);
                List<Fish> filtered = manager.findByCondition(condition);
                if(selectedRow >= 0) {
                    Aquarium selected = manager.getAll().get(selectedRow);
                    filtered = filtered.stream()
                        .filter(f -> f.getAquarium() != null && f.getAquarium().getId() == selected.getId())
                        .toList();
                }
                fishModel.setData(filtered);
            }
        });

        JButton rateButton = new JButton("Rate Aquarium");
        rateButton.addActionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Select an aquarium first!");
                return;
            }
            
            Aquarium aq = manager.getAll().get(selectedRow);
            
            String[] values = {"0", "1", "2", "3", "4", "5"};
            String valueStr = (String) JOptionPane.showInputDialog(
                this, "Select rating:", "Rate Aquarium",
                JOptionPane.PLAIN_MESSAGE, null, values, "5"
            );
            if(valueStr == null) return;
            
            String comment = JOptionPane.showInputDialog(this, "Comment:");
            if(comment == null || comment.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Comment cannot be empty!");
                return;
            }
            
            manager.addRating(aq, Integer.parseInt(valueStr), comment);
            JOptionPane.showMessageDialog(this, "Rating added!");
        });

        JButton sBCL = new JButton("Sort by load");
        sBCL.addActionListener(e -> {
            aquariumModel.setData(manager.sortByLoad());
        });

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            new LoginWindow(manager);
            dispose();
        });

        JScrollPane fishScroll = new JScrollPane(fishTable);
        JScrollPane aquariumScroll = new JScrollPane(aquariumTable);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.add(aquariumScroll);
        mainPanel.add(fishScroll);

        JPanel filterPanel = new JPanel();
        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(filterField);
        filterPanel.add(new JLabel("Condition:"));
        filterPanel.add(conditionBox);
        filterPanel.add(new JLabel("Sort by load:"));
        filterPanel.add(sBCL);
        filterPanel.add(logout);
        filterPanel.add(rateButton);

        add(mainPanel, BorderLayout.CENTER);
        add(filterPanel, BorderLayout.SOUTH);

        aquariumTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = aquariumTable.getSelectedRow();
            if(selectedRow >= 0) {
                Aquarium selected = manager.getAll().get(selectedRow);
                fishModel.setData(new ArrayList<>(selected.fishList));
            }
        });

        setVisible(true);
    }
}