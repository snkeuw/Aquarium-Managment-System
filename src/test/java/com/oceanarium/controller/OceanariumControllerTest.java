package com.oceanarium.controller;

import com.oceanarium.OceanariumApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = OceanariumApplication.class)
@AutoConfigureMockMvc
public class OceanariumControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetAllAquariums() throws Exception {
        mockMvc.perform(get("/api/sheltermanager"))
            .andExpect(status().isOk());
    }

    @Test
    void testAddAquarium() throws Exception {
        String uniqueName = "TestAquarium" + System.currentTimeMillis();
        mockMvc.perform(post("/api/animalshelter")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"" + uniqueName + "\", \"capacity\": 5}"))
            .andExpect(status().isCreated());
    }

    @Test
    void testAddAquariumDuplicate() throws Exception {
        String uniqueName = "TestAquarium" + System.currentTimeMillis();
        mockMvc.perform(post("/api/animalshelter")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"" + uniqueName + "\", \"capacity\": 5}"));

        mockMvc.perform(post("/api/animalshelter")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"" + uniqueName + "\", \"capacity\": 5}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testGetFishNotFound() throws Exception {
        mockMvc.perform(get("/api/animal/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteFishNotFound() throws Exception {
        mockMvc.perform(delete("/api/animal/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteAquariumNotFound() throws Exception {
        mockMvc.perform(delete("/api/animalshelter/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testGetAquariumFillNotFound() throws Exception {
        mockMvc.perform(get("/api/animalshelter/99999/fill"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testGetFishInAquariumNotFound() throws Exception {
        mockMvc.perform(get("/api/animalshelter/99999/animal"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testAddRatingInvalidValue() throws Exception {
        mockMvc.perform(post("/api/rating")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"aquariumName\": \"Test\", \"value\": 10, \"comment\": \"test\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testGetCSVAquariumNotFound() throws Exception {
        mockMvc.perform(get("/api/animalshelter/csv?name=NieIstniejace"))
            .andExpect(status().isNotFound());
    }
}
