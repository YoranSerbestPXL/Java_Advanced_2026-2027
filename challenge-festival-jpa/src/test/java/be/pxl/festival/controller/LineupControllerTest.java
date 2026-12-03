package be.pxl.festival.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LineupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unknownIdGives404WithMessage() throws Exception {
        mockMvc.perform(get("/api/acts/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Act met id 999 bestaat niet"));
    }

    @Test
    void invalidActGives400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/acts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"durationMinutes\":5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.durationMinutes").exists());
    }

    @Test
    void validActGives201() throws Exception {
        mockMvc.perform(post("/api/acts").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Nieuwe Band","genre":"POP","stage":"CLUB","day":"FRIDAY",
                                 "startTime":"14:00","durationMinutes":45,"fee":500,"headliner":false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(19));
    }

    @Test
    void searchCombinesFilters() throws Exception {
        mockMvc.perform(get("/api/acts/search").param("genre", "ROCK").param("headliner", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Rooftop Riot"));
    }
}
