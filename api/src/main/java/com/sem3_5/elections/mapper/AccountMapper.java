package com.sem3_5.elections.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sem3_5.elections.dto.AccountResponse;
import com.sem3_5.elections.model.Account;

/**
 * Mapper that converts between Account JPA entities and their DTOs.
 */
@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "memberSince", source = "dateCreated")
    AccountResponse toResponse(Account account);

    List<AccountResponse> toResponseList(List<Account> accounts);
}
