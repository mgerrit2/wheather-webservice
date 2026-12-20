package com.wheather.service.belgium.municipality;

import com.wheather.dto.opendatasoft.BelgiumPostalCodeResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;

import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.util.*;
import java.util.zip.GZIPInputStream;

/**
 * Client responsible for fetching and filtering Belgian municipality data
 * from the public Opendatasoft Explore v2.1 API.
 * @see <a href="https://help.opendatasoft.com/apis/ods-explore-v2/#section/Introduction">Huwise help center</a>
 */
@Component
public class BelgiumMunicipalityClient {

    private static final int PAGE_SIZE = 100;
    private static final int GZIP_MAGIC_1 = 0x1F;
    private static final int GZIP_MAGIC_2 = 0x8B;


    private final RestClient restClient;
    private final ObjectReader responseReader;

    /**
     * Initializes the RestClient with the base URL for the Opendatasoft API.
     *
     * @param builder Spring's RestClient.Builder used to configure the client
     * @param objectMapper Jackson ObjectMapper used to create the response reader
     */
    public BelgiumMunicipalityClient(RestClient.Builder builder,ObjectMapper objectMapper) {
        this.restClient = builder
                .baseUrl("https://public.opendatasoft.com/api/explore/v2.1")
                .build();
        this.responseReader = objectMapper.readerFor(BelgiumPostalCodeResponse.class);
    }
    /**
     * Fetches all Belgian municipalities by paginating through the dataset.
     * Results are cached under "belgiumMunicipalities" unless null or empty.
     *
     * @return the aggregated response of all municipalities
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

             BelgiumPostalCodeResponse page = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/catalog/datasets/georef-belgium-postal-codes/records")
                            .queryParam("select", "postcode,mun_code,mun_name_nl,prov_name_nl")
                            .queryParam("limit", PAGE_SIZE)
                            .queryParam("offset", currentOffset)
                            .build())
                    .header("Accept-Encoding", "gzip, identity")
                    .exchange((request, response) -> readResponse(response));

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


    private BelgiumPostalCodeResponse readResponse(ClientHttpResponse response) throws IOException {
        HttpStatusCode status = response.getStatusCode();
        if (status.isError()) {
            throw new RestClientException("OpenDataSoft returned HTTP " + status.value());
        }

        InputStream decoded = gunzipIfNeeded(response.getBody());
        return responseReader.readValue(decoded);
    }

    private static InputStream gunzipIfNeeded(InputStream rawBody) throws IOException {
        PushbackInputStream pushback = new PushbackInputStream(rawBody, 2);
        int b1 = pushback.read();
        if (b1 == -1) {
            return pushback;
        }
        int b2 = pushback.read();
        if (b2 != -1) {
            pushback.unread(b2);
        }
        pushback.unread(b1);

        if (b1 == GZIP_MAGIC_1 && b2 == GZIP_MAGIC_2) {
            return new GZIPInputStream(pushback);
        }
        return pushback;
    }



}
