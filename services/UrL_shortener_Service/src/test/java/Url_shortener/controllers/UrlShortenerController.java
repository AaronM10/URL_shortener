package Url_shortener.controller;


import Url_shortener.Domain.UrlShortener;
import Url_shortener.Service.UrlShortenerService;
import Url_shortener.Repository.UrlShortenerRepository;


import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.http.HttpHeaders;
import static org.hamcrest.Matchers.hasSize;

import org.springframework.http.MediaType;
@SpringBootTest // This says “Start the entire application context exactly like the real application"
@AutoConfigureMockMvc // Allows us to wire a MockMvc object to help us test endpoints
@ActiveProfiles("test") // Using the environment defined in application-test.properties
class UrlShortenerController {

    @Autowired
    MockMvc mockMvc; // used for testing endpoints

    @Autowired
    UrlShortenerRepository urlShortenerRepository; // These are real classes (i.e. not mocks) we can use for setting up tests


    private String bearer; // This will be used for authenticating with endpoints

    @BeforeEach
    void setup() {
        urlShortenerRepository.deleteAll();

        link1 = new UrlShortener();
        link1.setCode("000000");
        link1.setLongURL("https://www.youtube.com/");
        link1.setNumberOfClicks(10);
        urlShortenerRepository.save(link1);
        System.out.println("Done");
    }

}
