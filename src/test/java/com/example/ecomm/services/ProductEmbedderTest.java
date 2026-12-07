package com.example.ecomm.services;

import com.example.ecomm.clients.EmbeddingClient;
import com.example.ecomm.models.Product;
import com.example.ecomm.models.State;
import com.example.ecomm.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductEmbedderTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private EmbeddingClient embeddingClient;

    @InjectMocks
    private ProductEmbedder embedder;

    @Test
    void run_withoutAnApiKey_skipsTheServiceAndKeepsTheAppUp() {
        when(embeddingClient.isConfigured()).thenReturn(false);

        assertThatCode(() -> embedder.run(arguments())).doesNotThrowAnyException();

        verifyNoInteractions(productRepo);
        verify(embeddingClient, never()).embed(anyList(), any());
    }

    @Test
    void run_whenGoogleRejectsTheKey_logsAndKeepsTheAppUp() {
        Product product = mascara();
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(product));
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_DOCUMENT")))
                .thenThrow(HttpClientErrorException.create(HttpStatus.FORBIDDEN, "Forbidden", HttpHeaders.EMPTY, null, null));

        assertThatCode(() -> embedder.run(arguments())).doesNotThrowAnyException();

        verify(productRepo, never()).save(any());
        assertThat(product.getEmbedding()).isNull();
    }

    @Test
    void run_withNumbers_savesThemOnTheProducts() {
        Product product = mascara();
        when(embeddingClient.isConfigured()).thenReturn(true);
        when(productRepo.findAllByState(State.ACTIVE)).thenReturn(List.of(product));
        when(embeddingClient.embed(anyList(), eq("RETRIEVAL_DOCUMENT")))
                .thenReturn(List.of(new float[]{1.5f, -2f}));

        embedder.run(arguments());

        assertThat(product.getEmbedding()).isEqualTo("1.5,-2.0");
        verify(productRepo).save(product);
    }

    private ApplicationArguments arguments() {
        return mock(ApplicationArguments.class);
    }

    private Product mascara() {
        Product product = new Product();
        product.setName("Mascara");
        product.setDescription("Volumising mascara");
        return product;
    }
}
