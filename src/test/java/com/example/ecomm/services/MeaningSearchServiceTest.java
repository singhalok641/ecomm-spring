package com.example.ecomm.services;

import com.example.ecomm.clients.EmbeddingClient;
import com.example.ecomm.dtos.MeaningHitDto;
import com.example.ecomm.dtos.SearchRequestDto;
import com.example.ecomm.models.Product;
import com.example.ecomm.models.State;
import com.example.ecomm.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeaningSearchServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private EmbeddingClient embeddingClient;

    @Mock
    private SearchService searchService;

    @InjectMocks
    private MeaningSearchService service;

    @Test
    void search_withoutAKey_saysWhyInsteadOfReturningNothing() {
        when(embeddingClient.isConfigured()).thenReturn(false);

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.search("something to make my eyes look bigger", 5))
                .satisfies(failure -> {
                    assertThat(failure.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(failure.getReason()).contains("GEMINI_API_KEY");
                });

        verify(embeddingClient, never()).embed(anyList(), any());
        verifyNoInteractions(productRepo);
    }

    @Test
    void search_withNumbers_returnsTheClosestFirst() {
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_QUERY"))).thenReturn(List.of(new float[]{1f, 0f}));
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(
                product("Mascara", "0.0,1.0"),
                product("Eyeliner", "1.0,0.0"),
                product("Mascara brush", "1.0,1.0")));

        List<MeaningHitDto> hits = service.search("something for my eyes", 5);

        assertThat(hits).extracting(MeaningHitDto::name)
                .containsExactly("Eyeliner", "Mascara brush", "Mascara");
        assertThat(hits.get(0).score()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(0.0001));
        assertThat(hits.get(2).score()).isCloseTo(0.0, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    void search_keepsToTheAskedNumberOfHits() {
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_QUERY"))).thenReturn(List.of(new float[]{1f, 0f}));
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(
                product("One", "1.0,0.0"),
                product("Two", "1.0,1.0"),
                product("Three", "0.0,1.0")));

        assertThat(service.search("eyes", 2)).hasSize(2);
    }

    @Test
    void search_skipsProductsThatHaveNoNumbersYet() {
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_QUERY"))).thenReturn(List.of(new float[]{1f, 0f}));
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(
                product("With numbers", "1.0,0.0"),
                product("Without numbers", null)));

        assertThat(service.search("eyes", 5)).extracting(MeaningHitDto::name).containsExactly("With numbers");
    }

    @Test
    void search_whenNoProductHasNumbers_returnsNothingAndKeepsRunning() {
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_QUERY"))).thenReturn(List.of(new float[]{1f, 0f}));
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(
                product("Without numbers", null)));

        assertThat(service.search("eyes", 5)).isEmpty();
    }

    @Test
    void search_whenGoogleFails_fallsBackToThePlainSearch() {
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_QUERY")))
                .thenThrow(HttpClientErrorException.create(HttpStatus.FORBIDDEN, "Forbidden", HttpHeaders.EMPTY, null, null));
        when(searchService.search(any(SearchRequestDto.class)))
                .thenReturn(new PageImpl<>(List.of(product("iPhone 12 Silicone Case", null))));

        List<MeaningHitDto> hits = service.search("phone that is not an iPhone", 5);

        assertThat(hits).containsExactly(new MeaningHitDto("iPhone 12 Silicone Case", null));
    }

    private Product product(String name, String embedding) {
        Product product = new Product();
        product.setName(name);
        product.setEmbedding(embedding);
        return product;
    }
}
