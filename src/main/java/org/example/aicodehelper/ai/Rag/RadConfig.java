package org.example.aicodehelper.ai.Rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class RadConfig {
    @Resource
    private EmbeddingModel  QwenEmbeddingModel;
    @Resource
    private EmbeddingStore embeddingStore;
    @Bean
    public ContentRetriever contentRetriever() {
        //1.加载文档
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("src/main/resources/docs");
        //2.文档切割，每个文档按照段落进行切割，最大1000个字符，每次最多重叠200个字符
        DocumentByParagraphSplitter documentByParagraphSplitter = new DocumentByParagraphSplitter(1000, 200);
        //3.自定义文档加载器，把文档转换成向量并且保存到向量数据库中
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(documentByParagraphSplitter)
                .textSegmentTransformer(textSegment ->
                        TextSegment.from(textSegment.metadata().getString("file_name")+"\n"
                        +textSegment.text(),textSegment.metadata()))
                .embeddingModel( QwenEmbeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        //加载文档,执行摄入过程，将文档列表中的所有文档依次分割、转换、向量化并存入 embeddingStore。
        ingestor.ingest(documents);
        //4.自定义内容加载器，把向量数据库中的向量加载到内存中
        // EmbeddingStoreContentRetriever 是一个从向量存储中检索相关内容的检索器，实现 ContentRetriever 接口。
        EmbeddingStoreContentRetriever contentRetriever =EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel( QwenEmbeddingModel)
                .maxResults(5)//最多返回5条结果
                .minScore(0.7)//过滤掉分数小于0.7的向量
                .build();
        return contentRetriever;
    }
}
