package com.boutique.user_service;

import com.boutique.user_service.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest // démarre toute l'application (base en mémoire)
@AutoConfigureMockMvc // prépare MockMvc pour envoyer de fausses requêtes HTTP
class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository repo;

    private static final String ALICE = """
            {"email":"alice@test.fr","password":"secret123","nom":"Alice"}
            """;

    @BeforeEach
    void viderLaBase() {
        repo.deleteAll();
    }

    // Petite méthode utilitaire : inscrit Alice, se connecte, renvoie le jeton
    private String jetonAlice() throws Exception {
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON).content(ALICE));

        String corps = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alice@test.fr","password":"secret123"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(corps, "$.token"); // lit le champ "token" du JSON
    }

    @Test
    void inscriptionDonne201SansMotDePasse() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(ALICE))
                .andExpect(status().isCreated()) // 201
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("alice@test.fr"))
                .andExpect(jsonPath("$.password").doesNotExist()); // jamais renvoyé
    }

    @Test
    void emailDejaPrisDonne409() throws Exception {
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON).content(ALICE));

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON).content(ALICE))
                .andExpect(status().isConflict()); // 409
    }

    @Test
    void emailMalEcritDonne400() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"pasunmail","password":"secret123","nom":"Alice"}
                                """))
                .andExpect(status().isBadRequest()); // 400
    }

    @Test
    void mauvaisMotDePasseDonne401() throws Exception {
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON).content(ALICE));

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alice@test.fr","password":"faux"}
                                """))
                .andExpect(status().isUnauthorized()); // 401
    }

    @Test
    void meAvecJetonDonneLeProfil() throws Exception {
        String jeton = jetonAlice();

        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@test.fr"))
                .andExpect(jsonPath("$.nom").value("Alice"));
    }

    @Test
    void meSansJetonDonne401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meAvecFauxJetonDonne401() throws Exception {
        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer nimportequoi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthRepond() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void connexionSansMotDePasseDonne400() throws Exception {
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"alice@test.fr","password":""}
                                """))
                .andExpect(status().isBadRequest()); // 400
    }

    @Test
    void meAvecUnUtilisateurSupprimeDonne404() throws Exception {
        String jeton = jetonAlice(); // Alice s'inscrit et reçoit un jeton valide
        repo.deleteAll(); // puis son compte est supprimé

        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isNotFound()) // 404
                .andExpect(jsonPath("$.erreur").value("Utilisateur introuvable"));
    }
}