package com.blogsite.olofofo.payload;


import com.blogsite.olofofo.model.Post;
import com.blogsite.olofofo.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentDTO {
    private UUID commentId;
    private LocalDateTime addedDate;
    private String content;

}
