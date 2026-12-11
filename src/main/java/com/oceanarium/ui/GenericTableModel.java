package com.oceanarium.ui;

import com.oceanarium.model.Aquarium;
import com.oceanarium.model.Fish;
import javax.swing.table.AbstractTableModel;

import java.util.List;

public class GenericTableModel<T> extends AbstractTableModel {
    private List<T> data;
    private String[] columns;


    public GenericTableModel(List<T> data, String[] columns) {
        this.data = data;
        this.columns = columns;
    }
    public void setData(List<T> data) {
    this.data = data;
    fireTableDataChanged();
    }
    @Override
    public int getRowCount(){
        return data.size();
    }
    @Override
    public int getColumnCount(){
        return columns.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        T item = data.get(rowIndex);
        
        if (item instanceof Fish) {
            Fish fish = (Fish) item;
            switch (columnIndex) {
                case 0: return fish.name;
                case 1: return fish.species;
                case 2: return fish.condition;
                case 3: return fish.age;
                case 4: return fish.weight;
                default: return null;
            }
        } else if (item instanceof Aquarium) {
            Aquarium aq = (Aquarium) item;
            switch (columnIndex) {
                case 0: return aq.aquariumName;
                case 1: return aq.fishList.size();
                case 2: return aq.maxCapacity;
                case 3: return aq.ratingCount;
                case 4: return aq.averageRating;
                default: return null;
            }
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    public List<T> getData() {
    return data;
}
}
