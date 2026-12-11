package com.oceanarium;

import com.oceanarium.service.OceanariumManager;
import com.oceanarium.ui.LoginWindow;

public class Main {
    public static void main(String[] args) {
        OceanariumManager manager = new OceanariumManager();
        new LoginWindow(manager);
    }
}