package com.nuclea.catalog.entrypoint.components;

import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.component.CreateComponent;
import com.nuclea.catalog.usecase.component.DeleteComponent;
import com.nuclea.catalog.usecase.component.FindComponent;
import com.nuclea.catalog.usecase.component.FindComponentUsages;
import com.nuclea.catalog.usecase.component.ListComponents;
import com.nuclea.catalog.usecase.component.UpdateComponent;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@WebMvcTest({ComponentController.class, ComponentWriteController.class, ComponentDeletionController.class})
@AutoConfigureRestDocs
@Import({RestDocsConfiguration.class, PatchContext.class})
abstract class ComponentDocumentationBase {
    static final MediaType MERGE_PATCH = MediaType.valueOf("application/merge-patch+json");

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected CreateComponent createComponent;

    @MockitoBean
    protected ListComponents listComponents;

    @MockitoBean
    protected FindComponent findComponent;

    @MockitoBean
    protected UpdateComponent updateComponent;

    @MockitoBean
    protected DeleteComponent deleteComponent;

    @MockitoBean
    protected FindComponentUsages findUsages;
}
