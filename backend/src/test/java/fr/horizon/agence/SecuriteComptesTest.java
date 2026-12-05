package fr.horizon.agence;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Comptes, rôles, jetons et validation : ce que le cahier des charges demande de vérifier côté backend.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecuriteComptesTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private PasswordEncoder encoder;

    private String adminToken;
    private String agentToken;
    private String autreAgentToken;
    private String clientToken;
    private Utilisateur client;

    @BeforeEach
    void preparer() throws Exception {
        compte("admin@test.fr", "Admin#2026", Role.ADMIN, "Ada", "Min");
        compte("agent@test.fr", "Agent#2026", Role.AGENT, "Camille", "Martin");
        compte("agent2@test.fr", "Agent#2026", Role.AGENT, "Julien", "Bernard");
        client = compte("client@test.fr", "Client#2026", Role.CLIENT, "Inès", "Dupont");
        adminToken = jeton("admin@test.fr", "Admin#2026");
        agentToken = jeton("agent@test.fr", "Agent#2026");
        autreAgentToken = jeton("agent2@test.fr", "Agent#2026");
        clientToken = jeton("client@test.fr", "Client#2026");
    }

    @Test
    void seulUnAdministrateurGereLesComptes() throws Exception {
        mvc.perform(get("/api/utilisateurs").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/utilisateurs").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/utilisateurs").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenu[0].motDePasse").doesNotExist());
    }

    @Test
    void lesProfilsOntDesDroitsDifferentsSurLeJournalEtLesClients() throws Exception {
        mvc.perform(get("/api/journal").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/journal").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/clients").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/clients").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk());
    }

    @Test
    void creationDeCompteValideLesDonneesEtRefuseLesDoublons() throws Exception {
        mvc.perform(post("/api/utilisateurs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compteJson("nouveau@test.fr", "Secret2026", "AGENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("AGENT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        mvc.perform(post("/api/utilisateurs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compteJson("nouveau@test.fr", "Secret2026", "AGENT")))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/utilisateurs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compteJson("faible@test.fr", "abc", "AGENT")))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/utilisateurs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compteJson("pas-un-email", "Secret2026", "AGENT")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.email").exists());
    }

    @Test
    void desactiverUnCompteCoupeSonJetonEtSaConnexion() throws Exception {
        mvc.perform(get("/api/auth/moi").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk());

        mvc.perform(patch("/api/utilisateurs/" + client.getId() + "/actif")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actif\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actif").value(false));

        mvc.perform(get("/api/auth/moi").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"client@test.fr\",\"motDePasse\":\"Client#2026\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laDeconnexionInvalideLeJeton() throws Exception {
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/auth/moi").header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unJetonFalsifieOuAbsentEstRefuse() throws Exception {
        mvc.perform(get("/api/biens").header("Authorization", "Bearer pas.un.jeton"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/biens").header("Authorization", "Bearer " + clientToken + "x"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
    }

    @Test
    void unAdministrateurNePeutPasSeDesactiverLuiMeme() throws Exception {
        Utilisateur admin = utilisateurs.findByEmailIgnoreCase("admin@test.fr").orElseThrow();
        mvc.perform(patch("/api/utilisateurs/" + admin.getId() + "/actif")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actif\":false}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void laSaisieInvalideEstRefuseeAvecLeDetailDesChamps() throws Exception {
        mvc.perform(post("/api/biens")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"","description":"x","type":"APPARTEMENT","adresse":"1 rue A",
                                 "codePostal":"ABC","ville":"Fès","surface":50,"pieces":2,"chambres":1,"prix":100000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.titre").exists())
                .andExpect(jsonPath("$.champs.codePostal").exists());
    }

    @Test
    void unAgentNeModifiePasLeBienDUnCollegueEtUnBienInconnuRepond404() throws Exception {
        String creation = mvc.perform(post("/api/biens")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Studio Agdal","description":"Studio lumineux rénové, proche gare, idéal premier achat.",
                                 "type":"STUDIO","adresse":"12 avenue Hassan II","codePostal":"30000","ville":"Fès",
                                 "surface":24,"pieces":1,"chambres":0,"prix":120000,"dpe":"D"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) com.jayway.jsonpath.JsonPath.read(creation, "$.id")).longValue();

        mvc.perform(post("/api/biens/" + id + "/publier").header("Authorization", "Bearer " + autreAgentToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/biens/999999").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void laDocumentationOpenApiEstPubliqueEtDecritLesEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(startsWith("<"))))
                .andExpect(jsonPath("$.paths['/api/biens']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login']").exists());
    }

    private String compteJson(String email, String motDePasse, String role) {
        return """
                {"prenom":"Léa","nom":"Roux","email":"%s","telephone":"0600000000",
                 "role":"%s","motDePasse":"%s","actif":true}
                """.formatted(email, role, motDePasse);
    }

    private String jeton(String email, String motDePasse) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.jeton");
    }

    private Utilisateur compte(String email, String motDePasse, Role role, String prenom, String nom) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encoder.encode(motDePasse));
        utilisateur.setPrenom(prenom);
        utilisateur.setNom(nom);
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        return utilisateurs.save(utilisateur);
    }
}
