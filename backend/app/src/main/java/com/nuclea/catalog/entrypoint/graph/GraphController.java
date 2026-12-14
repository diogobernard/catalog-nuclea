package com.nuclea.catalog.entrypoint.graph;

import com.nuclea.catalog.entrypoint.model.graph.GraphResponse;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.usecase.graph.FindProductGraph;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphController {
    private final FindProductGraph findProductGraph;

    public GraphController(FindProductGraph findProductGraph) {
        this.findProductGraph = findProductGraph;
    }

    @GetMapping("/products/{name}/graph")
    public GraphResponse find(@PathVariable String name) {
        return findProductGraph.execute(name)
            .map(GraphResponse::fromDomain)
            .orElseThrow(() -> new ProductNotFoundException(name));
    }
}
