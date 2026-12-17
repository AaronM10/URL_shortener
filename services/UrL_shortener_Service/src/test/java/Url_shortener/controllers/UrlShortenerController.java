package Url_shortener.controllers;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import Url_shortener.domain.UrlShortener;
import Url_shortener.repository.UrlShortenerRepository;
@SpringBootTest // This says “Start the entire application context exactly like the real application"
@AutoConfigureMockMvc // Allows us to wire a MockMvc object to help us test endpoints
@ActiveProfiles("test") // Using the environment defined in application-test.properties
public class UrlShortenerController {

    @Autowired
    MockMvc mockMvc; // used for testing endpoints

    @Autowired
    UrlShortenerRepository urlShortenerRepository; // These are real classes (i.e. not mocks) we can use for setting up tests


    private String bearer; // This will be used for authenticating with endpoints

    @BeforeEach
    void setup() {
        urlShortenerRepository.deleteAll();

        UrlShortener link1 = new UrlShortener();
        link1.setCode("000000");
        link1.setLongURL("https://www.youtube.com/");
        link1.setNumberOfClicks(10);
        urlShortenerRepository.save(link1);
        
    }

    @Test
    void testCreateShortUrl() throws Exception {
        // Here you can use mockMvc to perform a POST request to the /shorten/create endpoint
        // and assert the response. For example:
        mockMvc.perform(post("/shorten/create")
            .contentType(APPLICATION_JSON)
                .content("{\"longURL\": \"https://www.example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.longURL").value("https://www.example.com"))
                .andExpect(jsonPath("$.numberOfClicks").value(0));
        
    }
}
