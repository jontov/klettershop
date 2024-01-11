package kletterverein.verleihcatalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.domain.PageRequest.of;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import kletterverein.AbstractIntegrationTests;
import kletterverein.verleih.VerleihKatalogController;

public class VerleihCatalogControllerIntegrationTests extends AbstractIntegrationTests {
    @Autowired
    VerleihKatalogController controller;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void ControllerIntegrationTests() {
        Model model = new ExtendedModelMap();
        Pageable pageable = of(0, 10); 
        String returnedView = controller.showCatalog(model, pageable);
        assertThat(returnedView).isEqualTo("verleihkatalog");

        Object pageObject = model.asMap().get("page");
        assertThat(pageObject).isNotNull();
        assertThat(pageObject).isInstanceOf(Page.class);

        Page<?> page = (Page<?>) pageObject;
        assertThat(page.getContent()).isNotEmpty();
    }
}
