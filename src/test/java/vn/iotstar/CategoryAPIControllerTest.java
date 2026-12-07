package vn.iotstar;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.FileSystemUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "storage.location=target/test-uploads"
})
class CategoryAPIControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }

    @AfterAll
    static void cleanUp() throws Exception {
        FileSystemUtils.deleteRecursively(Path.of("target/test-uploads"));
    }

    @Test
    void testCrudCategoryFlowAndSwaggerDocs() throws Exception {
        // 1. Add Category with icon file
        MockMultipartFile iconFile = new MockMultipartFile(
                "icon",
                "sample.png",
                "image/png",
                "fake-image-bytes".getBytes());

        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Quần Áo Trẻ em"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Thêm Thành công")))
                .andExpect(jsonPath("$.body.categoryName", is("Quần Áo Trẻ em")))
                .andExpect(jsonPath("$.body.icon", notNullValue()));

        Category saved = categoryRepository.findByCategoryName("Quần Áo Trẻ em").orElseThrow();
        Path uploadedFile = Path.of("target/test-uploads").resolve(saved.getIcon());
        org.junit.jupiter.api.Assertions.assertTrue(Files.exists(uploadedFile));

        // 2. Duplicate Category name returns 400
        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Quần Áo Trẻ em"))
                .andExpect(status().isBadRequest());

        // 3. Get all categories
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body", hasSize(1)));

        // 4. Get category by id
        mockMvc.perform(post("/api/category/getCategory")
                        .param("id", String.valueOf(saved.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.categoryName", is("Quần Áo Trẻ em")));

        // 5. Update category without uploading a new icon (preserves existing icon)
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .param("categoryId", String.valueOf(saved.getCategoryId()))
                        .param("categoryName", "Quần Áo Trẻ em 2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Cập nhật Thành công")))
                .andExpect(jsonPath("$.body.categoryName", is("Quần Áo Trẻ em 2")))
                .andExpect(jsonPath("$.body.icon", is(saved.getIcon())));

        // 6. Delete category
        mockMvc.perform(delete("/api/category/deleteCategory")
                        .param("categoryId", String.valueOf(saved.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Xóa Thành công")));

        // 7. Verify Swagger 3 OpenAPI docs endpoint works
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/category']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/category/addCategory']", notNullValue()));
    }
}
