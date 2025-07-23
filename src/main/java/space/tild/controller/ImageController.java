package space.tild.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import space.tild.service.FileService;

@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
public class ImageController {

    public final FileService fileService;

    @GetMapping("/{postId}")
    public ResponseEntity<byte[]> getPostImage(@PathVariable("postId") int postId) {
        var imageDto = fileService.getPostImage(postId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(imageDto.image());
    }

}
