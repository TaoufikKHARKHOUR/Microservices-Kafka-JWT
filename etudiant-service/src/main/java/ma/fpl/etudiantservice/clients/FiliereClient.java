package ma.fpl.etudiantservice.clients;

import ma.fpl.etudiantservice.dto.FiliereDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class FiliereClient {

    private RestClient restClient;

    public FiliereClient(RestClient.Builder restClient,
                         @Value("${services.filiere.url}") String filiereUrl) {
        this.restClient = restClient.baseUrl(filiereUrl).build();
    }

    public FiliereDto getFiliere(Long id) {

        FiliereDto filiereDto;

        try{
            filiereDto = restClient
                    .get()
                    .uri("/api/filieres/{id}", id)
                    .retrieve()
                    .body(FiliereDto.class);

            if(filiereDto == null)
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Filiere null !!"
                );
        }
        catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "FiliereClient error !! " + e
            );
        }


        return filiereDto;
    }
}
