package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.ForumRequest;
import com.sem3_5.elections.dto.ForumResponse;
import com.sem3_5.elections.model.Forum;

/**
 * Mapper that converts between Forum JPA entities and their DTOs.
 */
/**
 * Mapper that converts between Forum JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring", uses = AccountMapper.class)
public interface ForumMapper {

    @Mapping(target = "electionId", source = "election.id")
    @Mapping(target = "partyId", source = "party.id")
    @Mapping(target = "replyCount", expression = "java(forum.getReplies() != null ? forum.getReplies().size() : 0)")
    @Mapping(target = "likeCount", expression = "java(forum.getLikedBy() != null ? forum.getLikedBy().size() : 0)")
    @Mapping(target = "likedByMe", ignore = true)
    ForumResponse toResponse(Forum forum);
    List<ForumResponse> toResponseList(List<Forum> forums);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "election", ignore = true)
    @Mapping(target = "party", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "replies", ignore = true)
    @Mapping(target = "dateCreated", ignore = true)
    @Mapping(target = "dateUpdated", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "likedBy", ignore = true)
    Forum toEntity(ForumRequest request);
}
