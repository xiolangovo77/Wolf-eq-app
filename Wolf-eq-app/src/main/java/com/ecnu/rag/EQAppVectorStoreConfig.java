package com.ecnu.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// @Configuration
public class EQAppVectorStoreConfig {

    @Resource
    private EQAppDocumentLoader eqAppDocumentLoader;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Resource
    private  EQAppDatabaseLoader eqAppDatabaseLoader;
    
    @Bean
    VectorStore eqAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel)
                .build();
        // 加载文档
//        List<Document> documents = eqAppDocumentLoader.loadMarkdowns();
        List<Document> documents = eqAppDatabaseLoader.loadFromDatabase();

        // 使用元数据增强器
//        List<Document> enrichDocuments = myKeywordEnricher.enrichDocuments(documents);

        simpleVectorStore.add(documents);
        return simpleVectorStore;
    }
}
