package com.sem3_5.elections.mapper;

import java.util.Collection;
import java.util.List;

import org.mapstruct.Mapper;

import com.sem3_5.elections.dto.ElectionResponse;
import com.sem3_5.elections.model.Election;

@Mapper(componentModel = "spring")
public interface ElectionMapper {

    ElectionResponse toResponse(Election election);
    List<ElectionResponse> toResponseList(Collection<Election> elections);
}
