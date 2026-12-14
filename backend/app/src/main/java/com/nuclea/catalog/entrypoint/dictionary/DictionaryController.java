package com.nuclea.catalog.entrypoint.dictionary;

import com.nuclea.catalog.entrypoint.model.dictionary.SuggestionResponse;
import com.nuclea.catalog.entrypoint.model.dictionary.SuggestionsRequest;
import com.nuclea.catalog.entrypoint.model.dictionary.TermRequest;
import com.nuclea.catalog.entrypoint.model.dictionary.TermResponse;
import com.nuclea.catalog.exception.TermNotFoundException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.usecase.dictionary.CreateTerm;
import com.nuclea.catalog.usecase.dictionary.FindTerm;
import com.nuclea.catalog.usecase.dictionary.ListTerms;
import com.nuclea.catalog.usecase.dictionary.SuggestTerms;
import com.nuclea.catalog.usecase.dictionary.TermCreation;
import com.nuclea.catalog.usecase.dictionary.TermOutcome;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dictionary")
public class DictionaryController {
    private static final String TERMS_PATH = "/dictionary/terms/";

    private final SuggestTerms suggestTerms;
    private final ListTerms listTerms;
    private final CreateTerm createTerm;
    private final FindTerm findTerm;

    public DictionaryController(
            SuggestTerms suggestTerms, ListTerms listTerms, CreateTerm createTerm, FindTerm findTerm) {
        this.suggestTerms = suggestTerms;
        this.listTerms = listTerms;
        this.createTerm = createTerm;
        this.findTerm = findTerm;
    }

    @GetMapping("/suggestions")
    public List<SuggestionResponse> suggestions(
            @RequestParam(name = "category", required = false) List<String> category,
            @RequestParam(name = "prefix", required = false) String prefix,
            @RequestParam(name = "limit", required = false) String limit) {
        var query = new SuggestionsRequest(category, prefix, limit).toDomain();
        return suggestTerms.execute(query).stream().map(SuggestionResponse::fromDomain).toList();
    }

    @GetMapping("/terms")
    public List<TermResponse> list(@RequestParam(name = "category", required = false) String category) {
        return listTerms.execute(DictionaryCategory.fromValue(category)).stream()
            .map(TermResponse::fromDomain)
            .toList();
    }

    @PostMapping("/terms")
    public ResponseEntity<TermResponse> create(@Valid @RequestBody TermRequest request) {
        TermCreation creation = createTerm.execute(request.toDomain());
        TermResponse body = TermResponse.fromDomain(creation.term());
        if (creation.outcome() == TermOutcome.MATCHED) {
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.created(URI.create(TERMS_PATH + body.id())).body(body);
    }

    @GetMapping("/terms/{id}")
    public TermResponse find(@PathVariable String id) {
        return findTerm.execute(id).map(TermResponse::fromDomain).orElseThrow(() -> new TermNotFoundException(id));
    }
}
