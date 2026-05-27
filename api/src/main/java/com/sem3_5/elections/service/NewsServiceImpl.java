package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.NewsArticleResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

/**
 * Implementation of {@link NewsService} providing Dutch political news from RSS feeds.
 */
/**
 * Implementation of {@link NewsService} providing News business logic.
 */
@Service
public class NewsServiceImpl implements NewsService {

    private static final Logger log = LoggerFactory.getLogger(NewsServiceImpl.class);

    private static final List<String[]> FEEDS = List.of(
            new String[]{"https://feeds.nos.nl/nosnieuwspolitiek", "NOS Politiek"},
            new String[]{"https://www.nu.nl/rss/politiek", "NU.nl Politiek"}
    );

    private static final long CACHE_TTL_MS = 15 * 60 * 1000L;
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final DateTimeFormatter RFC_FORMATTER =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    private final AtomicReference<List<NewsArticleResponse>> cache = new AtomicReference<>(List.of());
    private final AtomicLong cacheTime = new AtomicLong(0);

    @Override
    public List<NewsArticleResponse> getLatestArticles() {
        long now = System.currentTimeMillis();
        if (now - cacheTime.get() < CACHE_TTL_MS) {
            return cache.get();
        }

        List<NewsArticleResponse> articles = new ArrayList<>();
        for (String[] feed : FEEDS) {
            articles.addAll(fetchFeed(feed[0], feed[1]));
        }

        articles.sort(Comparator.comparing(NewsArticleResponse::publishedAt).reversed());

        cache.set(List.copyOf(articles));
        cacheTime.set(now);
        return cache.get();
    }

    private List<NewsArticleResponse> fetchFeed(String url, String sourceName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "ElectionsApp/1.0 (educational project)")
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("RSS feed {} returned HTTP {}", url, response.statusCode());
                return List.of();
            }

            return parseRss(response.body(), sourceName);
        } catch (Exception e) {
            log.warn("Failed to fetch RSS feed {}: {}", url, e.getMessage());
            return List.of();
        }
    }

    private List<NewsArticleResponse> parseRss(String xml, String sourceName) {
        List<NewsArticleResponse> result = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            DocumentBuilder builder = factory.newDocumentBuilder();

            Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            NodeList items = doc.getElementsByTagName("item");

            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);

                String title   = text(item, "title");
                String link    = text(item, "link");
                String desc    = stripHtml(text(item, "description"));
                String pubDate = parseDate(text(item, "pubDate"));
                String image   = enclosureUrl(item);

                if (title == null || link == null) continue;

                result.add(new NewsArticleResponse(title, link, truncate(desc, 300), image, pubDate, sourceName));
            }
        } catch (Exception e) {
            log.warn("Failed to parse RSS for {}: {}", sourceName, e.getMessage());
        }
        return result;
    }

    private String text(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return null;
        String val = nodes.item(0).getTextContent();
        return val == null || val.isBlank() ? null : val.trim();
    }

    private String enclosureUrl(Element item) {
        NodeList enclosures = item.getElementsByTagName("enclosure");
        if (enclosures.getLength() == 0) return null;
        String url = ((Element) enclosures.item(0)).getAttribute("url");
        return url.isBlank() ? null : url;
    }

    private String stripHtml(String html) {
        if (html == null) return null;
        return HTML_TAG.matcher(html).replaceAll(" ").replaceAll("\\s{2,}", " ").trim();
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return null;
        if (text.length() <= maxLen) return text;
        int cut = text.lastIndexOf(' ', maxLen);
        return (cut > 0 ? text.substring(0, cut) : text.substring(0, maxLen)) + "…";
    }

    private String parseDate(String pubDate) {
        if (pubDate == null) return null;
        try {
            return ZonedDateTime.parse(pubDate.trim(), RFC_FORMATTER).toInstant().toString();
        } catch (DateTimeParseException e) {
            return pubDate;
        }
    }
}
