package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.ReplyRequest;
import com.sem3_5.elections.dto.ReplyResponse;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;

/**
 * Mapper that converts between Reply JPA entities and their DTOs.
 */
/**
 * Mapper that converts between Reply JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring", uses = AccountMapper.class)
public interface ReplyMapper {

    @Mapping(target = "forumId", source = "forum.id")
    @Mapping(target = "parentReplyId", source = "parentReply.id")
    @Mapping(target = "likeCount", expression = "java(reply.getLikedBy() != null ? reply.getLikedBy().size() : 0)")
    @Mapping(target = "likedByMe", ignore = true)
    ReplyResponse toResponse(Reply reply);

    List<ReplyResponse> toResponseList(List<Reply> replies);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "dateCreated", ignore = true)
    @Mapping(target = "dateUpdated", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "likedBy", ignore = true)
    @Mapping(target = "parentReply", ignore = true)
    @Mapping(target = "forum", expression = "java(forum)")
    Reply toEntity(ReplyRequest request, @Context Forum forum);
}
