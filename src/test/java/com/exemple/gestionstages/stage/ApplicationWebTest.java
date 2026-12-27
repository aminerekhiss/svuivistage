package com.exemple.gestionstages.stage;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationWebTest {

    @Autowired
    private TestRestTemplate client;

    @Test
    void afficheLaPageThymeleafEtLesStagesDeLApi() {
<<<<<<< HEAD
        var authenticatedClient = client.withBasicAuth("admin", "admin123");
        ResponseEntity<String> page = authenticatedClient.getForEntity("/", String.class);
        ResponseEntity<StageDto[]> reponseApi = authenticatedClient.getForEntity("/api/stages", StageDto[].class);
=======
        ResponseEntity<String> page = client.getForEntity("/", String.class);
        ResponseEntity<StageDto[]> reponseApi = client.getForEntity("/api/stages", StageDto[].class);
>>>>>>> origin/jawhar-partie-ssr

        assertThat(page.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(page.getBody()).contains("Suivi des stages", "Réunions de suivi");
        assertThat(reponseApi.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(reponseApi.getBody()).isNotEmpty();
        assertThat(reponseApi.getBody()[0].nomEtudiant()).isEqualTo("Amine Ben Ali");
    }

    @Test
    void sertLaPageJavaScript() {
<<<<<<< HEAD
        var authenticatedClient = client.withBasicAuth("admin", "admin123");
        ResponseEntity<String> page = authenticatedClient.getForEntity("/api-demo.html", String.class);
=======
        ResponseEntity<String> page = client.getForEntity("/api-demo.html", String.class);
>>>>>>> origin/jawhar-partie-ssr

        assertThat(page.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(page.getBody()).contains("fetch(\"/api/stages\")");
    }

    @Test
    void refuseUnAvancementHorsLimitesDansLApi() {
        Map<String, Object> nouveauStage = Map.of(
                "etudiantId", 1,
                "entrepriseId", 1,
                "encadrantId", 1,
                "sujet", "Stage de test",
                "avancement", 120
        );

<<<<<<< HEAD
        var authenticatedClient = client.withBasicAuth("admin", "admin123");
        ResponseEntity<String> reponse = authenticatedClient.postForEntity("/api/stages", nouveauStage, String.class);
=======
        ResponseEntity<String> reponse = client.postForEntity("/api/stages", nouveauStage, String.class);
>>>>>>> origin/jawhar-partie-ssr

        assertThat(reponse.getStatusCode().value()).isEqualTo(400);
        assertThat(reponse.getBody()).contains("avancement");
    }
}
