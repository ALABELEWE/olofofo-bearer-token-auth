package com.blogsite.olofofo.payload;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class PostDTO {
    private UUID postId;
    private String title;
    private String content;
    private String image;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

}
