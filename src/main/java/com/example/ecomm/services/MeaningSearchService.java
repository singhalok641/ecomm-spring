package com.example.ecomm.services;

import com.example.ecomm.clients.EmbeddingClient;
import com.example.ecomm.dtos.MeaningHitDto;
import com.example.ecomm.dtos.SearchRequestDto;
import com.example.ecomm.models.Product;
import com.example.ecomm.models.State;
import com.example.ecomm.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeaningSearchService {

    private static final Logger log = LoggerFactory.getLogger(MeaningSearchService.class);

    private final ProductRepository productRepo;
    private final EmbeddingClient embeddingClient;
    private final SearchService searchService;

    // The numbers of the sentence against the saved numbers of every product. The closest K come back.
    public List<MeaningHitDto> search(String text, int k) {
        // A missing key can never work, so say so instead of paying for a call that only gets a 403 and then
        // looking like "nothing matched". The plain search cannot stand in here: it matches words, not meaning.
        if (!embeddingClient.isConfigured()) {
            log.warn("Meaning search is unavailable: no embedding key is configured. Set GEMINI_API_KEY.");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Meaning search needs an embedding key. Set GEMINI_API_KEY and start the app again.");
        }
        try {
            float[] query = embeddingClient.embed(List.of(text), "RETRIEVAL_QUERY").get(0);
            List<Product> products = productRepo.findAllByState(State.ACTIVE);
            List<Product> withNumbers = products.stream()
                    .filter(product -> product.getEmbedding() != null)
                    .toList();
            if (withNumbers.isEmpty()) {
                // The key works but nothing was made yet, so an empty answer is the truth and the log says why.
                log.warn("None of the {} active products has numbers yet, so meaning search cannot rank anything. "
                        + "Make them with search.embed-on-start=true.", products.size());
                return List.of();
            }
            return withNumbers.stream()
                    .map(product -> new MeaningHitDto(product.getName(),
                            cosine(query, EmbeddingClient.toNumbers(product.getEmbedding()))))
                    .sorted(Comparator.comparingDouble(MeaningHitDto::score).reversed())
                    .limit(k)
                    .toList();
        } catch (RestClientException e) {
            // The numbers service is down or slow. The customer still gets an answer, from the plain search.
            log.warn("Meaning search failed ({}). Using the plain search.", e.getMessage());
            SearchRequestDto request = new SearchRequestDto();
            request.setQuery(text);
            request.setSize(k);
            return searchService.search(request).map(product -> new MeaningHitDto(product.getName(), null)).getContent();
        }
    }

    // 1 means the two arrows point the same way. 0 means nothing in common.
    static double cosine(float[] a, float[] b) {
        double dot = 0, lengthA = 0, lengthB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            lengthA += a[i] * a[i];
            lengthB += b[i] * b[i];
        }
        return dot / (Math.sqrt(lengthA) * Math.sqrt(lengthB));
    }
}
