package inizio.interview.doodle.client_direct;

import org.jsoup.nodes.Document;

// Interface for search clients that return HTML pages as DOM objects
public interface DomSearchClientInterface {
    Document searchHtmlPage(String query);
}
