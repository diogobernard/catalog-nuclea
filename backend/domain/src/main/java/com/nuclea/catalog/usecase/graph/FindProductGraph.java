package com.nuclea.catalog.usecase.graph;

import com.nuclea.catalog.model.graph.ProductGraph;
import java.util.Optional;

public interface FindProductGraph {
    Optional<ProductGraph> execute(String product);
}
