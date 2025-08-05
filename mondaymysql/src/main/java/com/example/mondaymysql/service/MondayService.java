package com.example.mondaymysql.service;

import com.example.mondaymysql.model.PreInscricao;
import com.example.mondaymysql.repository.PreInscricaoRepository;

import org.json.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class MondayService {

    private final PreInscricaoRepository repository;

    private final String apiKey = "eyJhbGciOiJIUzI1NiJ9.eyJ0aWQiOjU0NTQxMjY1MywiYWFpIjoxMSwidWlkIjo2NTgxOTg2MiwiaWFkIjoiMjAyNS0wNy0zMVQxNTo1NDoxMS4wMDBaIiwicGVyIjoibWU6d3JpdGUiLCJhY3RpZCI6NjAyOTQ4MywicmduIjoidXNlMSJ9.ulgN7NlX-Ef9oNBqLPijWJjI2wizFM4gZ32ZpXhIBHE";
    private final String boardId = "9716032464";

    public MondayService(PreInscricaoRepository repository) {
        this.repository = repository;
    }

    public void importarFormularios() {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String query = "{ \"query\": \"{ boards(ids: " + boardId + ") { items { column_values { id text } } } }\" }";

        HttpEntity<String> request = new HttpEntity<>(query, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("https://api.monday.com/v2", request,
                String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            JSONObject json = new JSONObject(response.getBody());
            JSONArray items = json.getJSONObject("data")
                    .getJSONArray("boards")
                    .getJSONObject(0)
                    .getJSONArray("items");

            for (int i = 0; i < items.length(); i++) {
                JSONArray columns = items.getJSONObject(i).getJSONArray("column_values");
                String nome = "";
                String cpf = "";

                for (int j = 0; j < columns.length(); j++) {
                    JSONObject column = columns.getJSONObject(j);
                    String id = column.getString("id");
                    String text = column.getString("text");

                    if (id.equalsIgnoreCase("nome")) {
                        nome = text;
                    } else if (id.equalsIgnoreCase("cpf")) {
                        cpf = text;
                    }
                }

                if (!nome.isEmpty() && !cpf.isEmpty()) {
                    PreInscricao p = new PreInscricao();
                    p.setNome(nome);
                    p.setCPF(cpf);  // Precisa existir na PreInscricao
                    repository.save(p);
                }
            }

        } else {
            System.out.println("Erro na requisição: " + response.getStatusCode());
            System.out.println("Resposta: " + response.getBody());
        }
    }

    // *** Aqui está o método processWebhook que faltava ***
    public void processWebhook(Map<String, Object> payload) {
        // TODO: Implemente o que o webhook deve fazer com o payload recebido
        System.out.println("Recebido webhook: " + payload);

        // Exemplo básico de uso (depende do formato do payload)
        // Você pode extrair dados do payload e salvar no banco

        // Exemplo simples:
        if (payload.containsKey("nome") && payload.containsKey("cpf")) {
            String nome = payload.get("nome").toString();
            String cpf = payload.get("cpf").toString();

            PreInscricao p = new PreInscricao();
            p.setNome(nome);
            p.setCPF(cpf);
            repository.save(p);
        }
    }
}
