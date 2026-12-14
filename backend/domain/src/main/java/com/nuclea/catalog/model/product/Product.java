package com.nuclea.catalog.model.product;

import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.model.Texts;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public record Product(String name, String label, String segmentation, String subSegmentation, boolean active) {
    private static final Pattern NAME_FORMAT = Pattern.compile("^[a-z0-9-]+$");
    private static final String SEGMENTATION_FIELD = "segmentation";
    private static final String SUB_SEGMENTATION_FIELD = "sub_segmentation";

    public Product {
        if (name == null || !NAME_FORMAT.matcher(name).matches()) {
            throw new IllegalArgumentException(
                "A sigla do produto \"" + name + "\" deve usar apenas letras minúsculas, números e hífen");
        }
        Texts.requireText(label, "O nome de exibição (label)");
        Texts.requireText(segmentation, "A segmentação");
        Texts.requireText(subSegmentation, "A subsegmentação");
    }

    public void requireActive() {
        if (!active) {
            throw new ProductInactiveException(name);
        }
    }

    public List<ControlledValue> controlledValues() {
        return List.of(
            new ControlledValue(SEGMENTATION_FIELD, Set.of(DictionaryCategory.SEGMENTATION), segmentation),
            new ControlledValue(SUB_SEGMENTATION_FIELD, Set.of(DictionaryCategory.SUB_SEGMENTATION), subSegmentation));
    }

    public Product withResolvedValues(Resolution resolution) {
        List<ControlledValue> values = controlledValues();
        return new Product(
            name,
            label,
            resolution.keyOf(values.get(0)),
            resolution.keyOf(values.get(1)),
            active);
    }
}
