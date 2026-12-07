package org.parasol;

import jakarta.ws.rs.client.ClientRequestFilter;

import org.eclipse.microprofile.rest.client.RestClientBuilder;
import org.eclipse.microprofile.rest.client.spi.RestClientListener;

import com.fasterxml.jackson.databind.node.ObjectNode;

import dev.langchain4j.model.openai.internal.embedding.EmbeddingRequest;
import io.quarkiverse.langchain4j.openai.common.OpenAiRestApi;

public class EmbeddingEncodingFormat implements RestClientListener {

    @Override
    public void onNewClient(Class<?> serviceInterface, RestClientBuilder builder) {
        if (serviceInterface == OpenAiRestApi.class) {
            builder.register((ClientRequestFilter) context -> {
                if (context.getEntity() instanceof EmbeddingRequest request) {
                    // The pinned client omits the encoding required by the embedding endpoint.
                    ObjectNode body = OpenAiRestApi.ObjectMapperHolder.MAPPER.valueToTree(request);
                    body.put("encoding_format", "float");
                    context.setEntity(body, context.getEntityAnnotations(), context.getMediaType());
                }
            });
        }
    }
}
