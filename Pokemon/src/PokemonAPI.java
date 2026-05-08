import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PokemonAPI {
    private static final String URL = "https://pokeapi.co/api/v2/pokemon/";

    //Criar o cliente para comunicação http
    private final HttpClient client;

    public PokemonAPI() {
        this.client = HttpClient.newHttpClient();
    }

    public String get(String endpoit) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + endpoit))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString()
        );

        if(response.statusCode() != 200){
            throw new RuntimeException("Erro na requisiçaõ HTTP");
        }
         return response.body();
    }
    public String buscarPokemon(String nome) throws Exception{
        return get("pokemon/"+nome);
    }

    public String buscarEvolucao(int id) throws Exception{
        return get("evolution-chain/"+id);
    }

}
