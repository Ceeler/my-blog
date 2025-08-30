package controller;

import config.DataSourceConfiguration;
import config.WebConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitConfig(classes = {DataSourceConfiguration.class, WebConfiguration.class})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:test-application.properties")
@Sql(scripts = {"/schema.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clear-schema.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class PostControllerTest {

    @Autowired(required = false)
    private WebApplicationContext webApplicationContext;

    private static Path images = Paths.get("images");

    private MockMvc mockMvc;

    @BeforeAll
    static void beforeAll() throws Exception {
        Files.createDirectories(images);
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void posts_shouldRenderListWithPagingAndSearch() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("posts"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(model().attributeExists("search"))
                .andExpect(xpath("//form[@method='GET' and @action='/posts/add']/button")
                        .string("ДОБАВИТЬ ПОСТ"))
                .andExpect(xpath("//input[@id='search' and @name='search']").exists())
                .andExpect(xpath("//select[@id='pageSize']/option").nodeCount(5))
                .andExpect(xpath("//table//tr[td/h2]").nodeCount(8))
                .andExpect(xpath("(//table//tr[td/h2])[1]//h2").string("YDB Release v.25.2.7 "))
                .andExpect(xpath("(//table//tr[td/h2])[1]//a/@href").string("/posts/1"))
                .andExpect(xpath("(//table//tr[td/h2])[1]//img/@src")
                        .string("http://localhost:8080/images/1"))
                // теги
                .andExpect(xpath("(//table//tr[td/h2])[1]//span[normalize-space(text())='#IT']").exists())
                .andExpect(xpath("(//table//tr[td/h2])[1]//span[normalize-space(text())='#Yandex']").exists());
    }

    @Test
    @Transactional
    @Rollback
    void getPosts_withSearchAndPaging_shouldReturnHtml() throws Exception {
        mockMvc.perform(get("/posts")
                        .param("search", "java")
                        .param("pageSize", "5")
                        .param("pageNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("posts"))
                .andExpect(model().attributeExists("paging"))
                .andExpect(xpath("//select[@id='pageSize']/option[@selected]").exists());
    }

    @Test
    @Transactional
    @Rollback
    void getAddForm_shouldReturnHtmlWithForm() throws Exception {
        mockMvc.perform(get("/posts/add"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("add-post"))
                .andExpect(content().string(containsString("Название")))
                .andExpect(content().string(containsString("Изображение")))
                .andExpect(content().string(containsString("Теги")))
                .andExpect(content().string(containsString("Текст")));
    }

    @Test
    @Transactional
    @Rollback
    void save_shouldAddPostToDatabaseAndRedirect() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "image", "pic.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1,2,3,4});

        mockMvc.perform(multipart("/posts")
                        .file(image)
                        .param("title", "Тестовый пост")
                        .param("tags", "java,spring")
                        .param("text", "Текст поста"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/9"));
    }

    @Test
    @Transactional
    @Rollback
    void getPost_shouldReturnHtmlWithPost() throws Exception {
        mockMvc.perform(get("/posts/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("post"))
                .andExpect(model().attributeExists("post"))
                .andExpect(content().string(containsString("РЕДАКТИРОВАТЬ ПОСТ")))
                .andExpect(content().string(containsString("УДАЛИТЬ ПОСТ")))
                .andExpect(content().string(containsString("Комментарии")));
    }

    @Test
    @Transactional
    @Rollback
    void edit_shouldOpenEditForm() throws Exception {
        mockMvc.perform(get("/posts/{id}/edit", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("add-post"))
                .andExpect(content().string(containsString("Редактировать")));
    }

    @Test
    @Transactional
    @Rollback
    void update_shouldEditPostAndRedirect() throws Exception {
        var image = new MockMultipartFile(
                "image",           // <-- имя параметра в контроллере
                "",
                MediaType.IMAGE_PNG_VALUE,
                new byte[0]        // пустой файл тоже ок
        );

        mockMvc.perform(multipart("/posts/{id}", 1)
                        .file(image)
                        .param("title", "Новое название")
                        .param("text", "Новый текст")
                        .param("tags", "tag1,tag2")
                        .with(req -> { req.setMethod("POST"); return req; })
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + 1));
    }

    @Test
    @Transactional
    @Rollback
    void like_shouldIncreaseOrDecreaseAndRedirectBack() throws Exception {
        mockMvc.perform(post("/posts/{id}/like", 1)
                        .param("like", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + 1));
    }

    @Test
    @Transactional
    @Rollback
    void addComment_shouldCreateAndRedirectBack() throws Exception {
        mockMvc.perform(post("/posts/{id}/comments", 1)
                        .param("text", "Отличный пост!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + 1));
    }

    @Test
    @Transactional
    @Rollback
    void editComment_shouldUpdateAndRedirectBack() throws Exception {
        mockMvc.perform(post("/posts/{postId}/comments/{commentId}", 1, 1)
                        .param("text", "Поправил комментарий"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + 1));
    }

    @Test
    @Transactional
    @Rollback
    void deleteComment_shouldRemoveAndRedirectBack() throws Exception {
        mockMvc.perform(post("/posts/{postId}/comments/{commentId}/delete",
                        1, 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + 1));
    }

    @Test
    @Transactional
    @Rollback
    void delete_shouldRemovePostAndRedirect() throws Exception {
        mockMvc.perform(post("/posts/{id}/delete", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @AfterAll
    static void cleanImagesDir() throws IOException {
        if (Files.notExists(images)) return;
        try (Stream<Path> walk = Files.walk(images)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                    });
        }
    }
}

