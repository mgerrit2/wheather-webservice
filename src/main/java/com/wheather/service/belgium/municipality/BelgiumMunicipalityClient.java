package com.wheather.service.belgium.municipality;

import com.wheather.dto.opendatasoft.BelgiumPostalCodeResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;

/**
 * Client responsible for fetching and filtering Belgian municipality data
 * from the public Opendatasoft Explore v2.1 API.
 * @see <a href="https://help.opendatasoft.com/apis/ods-explore-v2/#section/Introduction">Huwise help center</a>
 */
@Component
public class BelgiumMunicipalityClient {


    // Maximum number of records retrieved per API request
    private static final int PAGE_SIZE = 100;

    private final RestClient restClient;

    /**
     * Initializes the RestClient with the base URL for the Opendatasoft API.
     *
     * @param builder Spring's RestClient.Builder used to configure the client
     */
    public BelgiumMunicipalityClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://public.opendatasoft.com/api/explore/v2.1")
                .build();
    }

    /**
     * Fetches all Belgian municipalities by paginating through the dataset.
     * Results are cached under "belgiumMunicipalities" unless the response is null or empty.
     *
     * @return an Optional containing the aggregated response of all municipalities,
     *         or Optional.empty() if no records were retrieved
     */
    @Cacheable(
            cacheNames = "belgiumMunicipalities",
            key = "'all'",
            unless = "#result == null || #result.results().isEmpty()"
    )
    public BelgiumPostalCodeResponse fetchAllMunicipalities() {

        List<BelgiumPostalCodeResponse.BelgiumPostalCode> allResults = new ArrayList<>();

        int offset = 0;
        int totalCount = Integer.MAX_VALUE;

        while (offset < totalCount) {
            final int currentOffset = offset;

            var page = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/catalog/datasets/georef-belgium-postal-codes/records")
                            .queryParam("select", "postcode,mun_code,mun_name_nl,prov_name_nl")
                            .queryParam("limit", PAGE_SIZE)
                            .queryParam("offset", currentOffset)
                            .build())
                    .header("Accept-Encoding", "identity")
                    .retrieve()
                    .body(BelgiumPostalCodeResponse.class);

            if (page == null || page.results().isEmpty()) {
                break;
            }

            totalCount = page.totalCount();
            allResults.addAll(page.results());
            offset += page.results().size();

            if (page.results().size() < PAGE_SIZE) {
                break;
            }
        }

        return new BelgiumPostalCodeResponse(allResults.size(), allResults);
    }






}
