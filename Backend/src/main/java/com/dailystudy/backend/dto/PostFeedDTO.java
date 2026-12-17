package com.dailystudy.backend.dto;
 
import com.dailystudy.backend.model.Post;
 
import java.time.Instant;
 
public record PostFeedDTO(
        String id,
        String content,
        String mediaUrl,
        Long autorId,
        String autorUsername,
        String autorImg,
        Instant dataCriacao,
        Instant dataEdicao,
        String comentPostId,
        long totalCurtidas,
        long totalComentarios,
        boolean curtidoPeloUsuario) {
 
    public PostFeedDTO(Post post, String autorUsername, String autorImg, long totalCurtidas, long totalComentarios, boolean curtidoPorUsuario){
        this(
                post.getId(),
                post.getContent(),
                post.getMediaUrl(),
                post.getAutorId(),
                autorUsername,
                autorImg,
                post.getDataCriacao(),
                post.getDataEdicao(),
                post.getComentPostId(),
                totalCurtidas,
                totalComentarios,
                curtidoPorUsuario
        );
    }
}