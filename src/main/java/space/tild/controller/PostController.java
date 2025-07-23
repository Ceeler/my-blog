package space.tild.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import space.tild.dto.CommentDto;
import space.tild.entity.post.Post;
import space.tild.service.CommentService;
import space.tild.service.PostService;

import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    private final CommentService commentService;

    @GetMapping
    public String posts(
            @RequestParam(value = "search", defaultValue = "") String search,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "pageNumber", defaultValue = "1") Integer pageNumber,
            Model model) {
        var page = postService.getPostsPreview(pageSize, pageNumber, search);
        model.addAttribute("paging", page);
        model.addAttribute("search", search);
        return "posts";
    }

    @GetMapping("/{postId}")
    public String post(@PathVariable("postId") int postId, Model model) {
        var postDto = postService.getPost(postId);
        model.addAttribute("post", postDto);
        return "post";
    }

    @GetMapping("/add")
    public String getPostForm() {
        return "add-post";
    }

    @PostMapping
    public ResponseEntity<Void> addPost(@RequestParam("title") String title,
                                        @RequestParam("text") String text,
                                        @RequestParam("image") MultipartFile image,
                                        @RequestParam(value = "tags", defaultValue = "") String tags
                                        ) {
        int newPostId = postService.addPost(title, text, image, tags);
        return ResponseEntity
                .status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + newPostId)
                .build();
    }

    @GetMapping("/{postId}/edit")
    public String getEditPostForm(@PathVariable("postId") int postId, Model model) {
        var postDto = postService.getPostToEdit(postId);
        model.addAttribute("post", postDto);
        return "add-post";
    }

    @PostMapping("/{postId}")
    public ResponseEntity<Void> editPost(@PathVariable("postId") int postId,
                                         @RequestParam("title") String title,
                                         @RequestParam("text") String text,
                                         @RequestParam("image") MultipartFile image,
                                         @RequestParam(value = "tags", defaultValue = "") String tags) {
        postService.updatePost(postId, title, text, image, tags);
        return ResponseEntity
                .status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + postId)
                .build();
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> addLike(@PathVariable("postId") int postId,
                                        @RequestParam("like") boolean isAddLike) {
        postService.changeLike(postId, isAddLike);
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + postId)
                .build();
    }

    @PostMapping("/{postId}/delete")
    public ResponseEntity<Void> deletePost(@PathVariable("postId") int postId) {
        postService.deletePost(postId);
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts")
                .build();
    }

    @GetMapping("/{postId}/comments")
    @ResponseBody
    public List<CommentDto> getPostComments(@PathVariable("postId") int postId) {
        return null;
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<Void> addPostComment(@PathVariable("postId") int postId,
                                               @RequestParam("text") String text) {
        commentService.addComment(postId, text);
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + postId)
                .build();
    }

    @PostMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> editPostComment(@PathVariable("postId") int postId,
                                                @PathVariable("commentId") int commentId,
                                                @RequestParam("text") String text) {
        commentService.updateComment(postId, commentId, text);
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + postId)
                .build();
    }

    @PostMapping("/{postId}/comments/{commentId}/delete")
    public ResponseEntity<Void> deletePostComment(@PathVariable("postId") int postId,
                                                  @PathVariable("commentId") int commentId) {
        commentService.deleteComment(postId, commentId);
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header("Location", "/posts/" + postId)
                .build();
    }

}
