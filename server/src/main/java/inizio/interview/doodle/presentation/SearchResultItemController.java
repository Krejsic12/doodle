package inizio.interview.doodle.presentation;

import inizio.interview.doodle.business.SearchResultItemServiceInterface;
import inizio.interview.doodle.domain.SearchResultItem;
import inizio.interview.doodle.presentation.converter.DtoConverter;
import inizio.interview.doodle.presentation.dto.SearchResultItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controller for handling search result item related requests, including retrieving individual items and items associated with specific search results.
@RestController
@RequestMapping("rest/api/result-item")
@RequiredArgsConstructor
public class SearchResultItemController {
    private final SearchResultItemServiceInterface itemService;

    private final DtoConverter<SearchResultItemDto, SearchResultItem> itemDtoConverter;

    @GetMapping(path = "{id}")
    public SearchResultItemDto getSearchResultItem(@PathVariable Long id) {
        SearchResultItem item = itemService.getSearchResultItemById(id);
        return itemDtoConverter.toDto(item);
    }

    @GetMapping(path = "search-result/{resultId}")
    public List<SearchResultItemDto> getSearchResultItemsByResultId(@PathVariable Long resultId) {
        List<SearchResultItem> items = itemService.getSearchResultItemsByResultId(resultId);
        return items.stream().map(itemDtoConverter::toDto).toList();
    }
}
