package fr.horizon.agence;

import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.ClientRepository;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.repo.VisiteRepository;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProcessusVenteTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private ClientRepository clients;
    @Autowired
    private VisiteRepository visites;
    @Autowired
    private PasswordEncoder encoder;

    private String agentToken;
    private String clientToken;
    private String autreClientToken;

    @BeforeEach
    void preparer() throws Exception {
        compte("admin@test.fr", "Admin#2026", Role.ADMIN, "Ada", "Min");
        Utilisateur agent = compte("agent@test.fr", "Agent#2026", Role.AGENT, "Camille", "Martin");
        Utilisateur acheteur = compte("client@test.fr", "Client#2026", Role.CLIENT, "Inès", "Dupont");
        Utilisateur autre = compte("marc@test.fr", "Client#2026", Role.CLIENT, "Marc", "Morel");
        dossier(acheteur, agent);
        dossier(autre, agent);
        agentToken = jeton("agent@test.fr", "Agent#2026");
        clientToken = jeton("client@test.fr", "Client#2026");
        autreClientToken = jeton("marc@test.fr", "Client#2026");
    }

    @Test
    void loginRefuseEtEndpointsProteges() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"agent@test.fr\",\"motDePasse\":\"mauvais\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/biens")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/biens")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bienJson("Canut", "Appartement de test suffisamment décrit pour la publication du bien.")))
                .andExpect(status().isForbidden());
    }

    @Test
    void venteCompleteRefuseLesConcurrentesEtPagine() throws Exception {
        String creation = mvc.perform(post("/api/biens")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bienJson("Canut test", "Appartement de test suffisamment décrit pour la publication du bien.")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("BROUILLON"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        long bienId = ((Number) com.jayway.jsonpath.JsonPath.read(creation, "$.id")).longValue();

        mvc.perform(post("/api/biens/" + bienId + "/publier").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PUBLIE"));

        String visiteJson = """
                {"bienId":%d,"dateHeure":"%s","commentaire":"Fin de matinée"}
                """.formatted(bienId, LocalDateTime.now().plusDays(4).withNano(0));
        String visiteBody = mvc.perform(post("/api/visites")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visiteJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("DEMANDEE"))
                .andReturn().getResponse().getContentAsString();
        long visiteId = ((Number) com.jayway.jsonpath.JsonPath.read(visiteBody, "$.id")).longValue();

        mvc.perform(post("/api/visites/" + visiteId + "/confirmer").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));

        mvc.perform(post("/api/visites/" + visiteId + "/realiser")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"compteRendu\":\"Trop tôt pour clôturer cette visite.\"}"))
                .andExpect(status().isUnprocessableEntity());

        visites.findById(visiteId).orElseThrow().setDateHeure(LocalDateTime.now().minusHours(3));

        mvc.perform(post("/api/visites/" + visiteId + "/realiser")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"compteRendu\":\"Visite faite, le client souhaite faire une offre.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REALISEE"));

        mvc.perform(post("/api/offres")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offre(bienId, "10000")))
                .andExpect(status().isUnprocessableEntity());

        String offreA = mvc.perform(post("/api/offres")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offre(bienId, "180000")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long offreId = ((Number) com.jayway.jsonpath.JsonPath.read(offreA, "$.id")).longValue();

        mvc.perform(post("/api/offres")
                        .header("Authorization", "Bearer " + autreClientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offre(bienId, "190000")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/offres/" + offreId + "/accepter").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACCEPTEE"));

        mvc.perform(get("/api/biens/" + bienId).header("Authorization", "Bearer " + agentToken))
                .andExpect(jsonPath("$.statut").value("SOUS_OFFRE"));

        mvc.perform(get("/api/offres")
                        .header("Authorization", "Bearer " + autreClientToken)
                        .param("bienId", String.valueOf(bienId)))
                .andExpect(jsonPath("$.contenu[0].statut").value("REFUSEE"));

        String contrats = mvc.perform(get("/api/contrats").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andReturn().getResponse().getContentAsString();
        int contratId = ((Number) com.jayway.jsonpath.JsonPath.read(contrats, "$.contenu[0].id")).intValue();

        mvc.perform(post("/api/contrats/" + contratId + "/signature").header("Authorization", "Bearer " + agentToken))
                .andExpect(jsonPath("$.statut").value("EN_SIGNATURE"));
        mvc.perform(get("/api/biens/" + bienId).header("Authorization", "Bearer " + agentToken))
                .andExpect(jsonPath("$.statut").value("COMPROMIS"));
        mvc.perform(post("/api/contrats/" + contratId + "/signer").header("Authorization", "Bearer " + agentToken))
                .andExpect(jsonPath("$.statut").value("SIGNE"));
        mvc.perform(get("/api/biens/" + bienId).header("Authorization", "Bearer " + agentToken))
                .andExpect(jsonPath("$.statut").value("VENDU"));

        mvc.perform(post("/api/biens")
                        .header("Authorization", "Bearer " + agentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bienJson("Second canut", "Autre appartement de test, description assez longue pour le catalogue.")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/biens")
                        .header("Authorization", "Bearer " + agentToken)
                        .param("q", "Canut")
                        .param("taille", "1")
                        .param("tri", "prix")
                        .param("sens", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.contenu.length()").value(1));

        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + agentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.indicateurs.length()").value(4))
                .andExpect(jsonPath("$.graphique.points.length()").value(6));
    }

    private String bienJson(String titre, String description) {
        return """
                {
                  "titre":"%s",
                  "description":"%s",
                  "type":"APPARTEMENT",
                  "adresse":"18 montée de la Grande Côte",
                  "codePostal":"69001",
                  "ville":"Lyon",
                  "surface":68,
                  "pieces":3,
                  "chambres":2,
                  "prix":200000,
                  "dpe":"C",
                  "anneeConstruction":1890
                }
                """.formatted(titre, description);
    }

    private String offre(long bienId, String montant) {
        return """
                {"bienId":%d,"montant":%s,"dateExpiration":"%s","message":"Offre de test"}
                """.formatted(bienId, montant, LocalDate.now().plusDays(20));
    }

    private String jeton(String email, String motDePasse) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profil.motDePasse").doesNotExist())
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

    private void dossier(Utilisateur compte, Utilisateur agent) {
        Client client = new Client();
        client.setPrenom(compte.getPrenom());
        client.setNom(compte.getNom());
        client.setEmail(compte.getEmail());
        client.setType(TypeClient.ACHETEUR);
        client.setCompte(compte);
        client.setAgentReferent(agent);
        clients.save(client);
    }
}
