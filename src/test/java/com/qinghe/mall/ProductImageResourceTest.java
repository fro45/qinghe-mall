package com.qinghe.mall;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductImageResourceTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void seedProductImagesAreServedLocally() throws Exception {
        String[] files = {
                "blueberry.jpg", "apple.jpg", "orange.jpg", "pineapple.jpg",
                "rice.jpg", "flour.jpg", "wood-ear.jpg", "longjing.jpg",
                "oolong.jpg", "jujube-tea.jpg", "towels.jpg", "hangers.jpg",
                "beef-jerky.jpg", "nuts.jpg", "seaweed.jpg", "shampoo.jpg",
                "toothpaste.jpg", "detergent.jpg"
        };
        for (String file : files) {
            mockMvc.perform(get("/img/products/" + file))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("image/jpeg"));
        }
    }
}
