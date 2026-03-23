package org.example.aicodehelper.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 网页抓取工具，供 AI 模型调用以获取实时网页内容。
 */
public class WebCrawlerTool {

    /**
     * 抓取指定 URL 的网页内容，返回文章的标题和正文（纯文本）。
     *
     * @param url 目标网页的完整 URL
     * @return 包含标题和正文的 JSON 字符串，如 {"title":"...", "content":"..."}
     * @throws IOException 如果网络请求失败或解析错误
     */
    @Tool("抓取指定 URL 的网页内容，返回文章的标题和正文（纯文本）")
    public String fetchWebPage(@P("目标网页的完整 URL") String url) throws IOException {
        // 设置超时和 User-Agent 模拟浏览器
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .timeout(10000) // 10秒超时
                .get();

        // 提取网页标题
        String title = doc.title();

        // 尝试提取正文内容（去除脚本、样式等干扰）
        Elements paragraphs = doc.select("p, article, div.content, div.post-content");
        StringBuilder contentBuilder = new StringBuilder();
        for (Element p : paragraphs) {
            String text = p.text().trim();
            if (!text.isEmpty()) {
                contentBuilder.append(text).append("\n\n");
            }
        }
        // 如果没有找到明显的正文标签，则获取整个 body 的文本
        if (contentBuilder.length() == 0) {
            contentBuilder.append(doc.body().text());
        }

        // 构建返回的 JSON 结构
        Map<String, String> result = new HashMap<>();
        result.put("title", title);
        result.put("content", contentBuilder.toString().trim());

        // 转换为 JSON 字符串
        return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(result);
    }

    /**
     * 简化版：直接返回网页的纯文本内容（可用于 AI 快速阅读）。
     *
     * @param url 目标网页 URL
     * @return 网页的纯文本内容
     * @throws IOException
     */
    @Tool("抓取指定 URL 的网页，返回其纯文本内容（去除 HTML 标签）")
    public String fetchWebPageAsText(@P("目标网页的完整 URL") String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .timeout(10000)
                .get();
        return doc.text(); // 提取所有文本
    }
}