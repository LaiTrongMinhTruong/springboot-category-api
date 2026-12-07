package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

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

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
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

        // 2. Serve uploaded icon image
        mockMvc.perform(get("/admin/categories/images/" + saved.getIcon()))
                .andExpect(status().isOk());

        // 3. Duplicate Category name returns 400
        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Quần Áo Trẻ em"))
                .andExpect(status().isBadRequest());

        // 4. Get all categories
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body", hasSize(1)));

        // 5. Get category by id
        mockMvc.perform(post("/api/category/getCategory")
                        .param("id", String.valueOf(saved.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.categoryName", is("Quần Áo Trẻ em")));

        // 6. Update category without uploading a new icon (preserves existing icon)
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/category/updateCategory")
                        .param("categoryId", String.valueOf(saved.getCategoryId()))
                        .param("categoryName", "Quần Áo Trẻ em 2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Cập nhật Thành công")))
                .andExpect(jsonPath("$.body.categoryName", is("Quần Áo Trẻ em 2")))
                .andExpect(jsonPath("$.body.icon", is(saved.getIcon())));

        // 7. Delete category
        mockMvc.perform(delete("/api/category/deleteCategory")
                        .param("categoryId", String.valueOf(saved.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.message", is("Xóa Thành công")));

        // 8. Verify Swagger 3 OpenAPI docs endpoint works
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/category']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/category/addCategory']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/product']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/product/addProduct']", notNullValue()));
    }

    @Test
    void testCrudProductFlowAndAjaxPages() throws Exception {
        // Seed a category first
        Category cat = new Category();
        cat.setCategoryName("Thời trang Nam");
        cat = categoryRepository.save(cat);

        MockMultipartFile imageFile = new MockMultipartFile(
                "imageFile",
                "shirt.jpg",
                "image/jpeg",
                "fake-jpg-bytes".getBytes());

        // 1. Add Product
        mockMvc.perform(multipart("/api/product/addProduct")
                        .file(imageFile)
                        .param("productName", "Áo Sơ Mi Trắng")
                        .param("unitPrice", "250000")
                        .param("discount", "10")
                        .param("description", "Áo sơ mi cotton thoáng mát")
                        .param("categoryId", String.valueOf(cat.getCategoryId()))
                        .param("quantity", "20")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.productName", is("Áo Sơ Mi Trắng")))
                .andExpect(jsonPath("$.body.categoryId", is(cat.getCategoryId().intValue())))
                .andExpect(jsonPath("$.body.images", notNullValue()));

        Product saved = productRepository.findByProductName("Áo Sơ Mi Trắng").orElseThrow();

        // 2. Serve product image
        mockMvc.perform(get("/admin/products/images/" + saved.getImages()))
                .andExpect(status().isOk());

        // 3. Get all products
        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body", hasSize(1)));

        // 4. Update product
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/product/updateProduct")
                        .param("productId", String.valueOf(saved.getProductId()))
                        .param("productName", "Áo Sơ Mi Trắng Cao Cấp")
                        .param("unitPrice", "290000")
                        .param("discount", "5")
                        .param("description", "Mô tả mới")
                        .param("categoryId", String.valueOf(cat.getCategoryId()))
                        .param("quantity", "15")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)))
                .andExpect(jsonPath("$.body.productName", is("Áo Sơ Mi Trắng Cao Cấp")));

        // 5. Delete product
        mockMvc.perform(delete("/api/product/deleteProduct")
                        .param("productId", String.valueOf(saved.getProductId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(true)));

        // 6. Verify AJAX HTML pages render cleanly
        mockMvc.perform(get("/admin/categories/ajax"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Danh sách Category (AJAX)")));

        mockMvc.perform(get("/admin/products/ajax"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Danh sách Product (AJAX")));
    }
}
