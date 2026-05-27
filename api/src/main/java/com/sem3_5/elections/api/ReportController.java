package com.sem3_5.elections.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.ReportRequest;
import com.sem3_5.elections.dto.ReportResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.exceptions.UnAuthorizedException;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.ReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing report endpoints.
 * 
 * @author Ali Bahadur
 */
/**
 * REST controller exposing Report endpoints.
 */
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Endpoints for reporting offensive forums and replies")
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/forums/{forumId}")
    @Operation(summary = "Report a forum post")
    public ResponseEntity<ReportResponse> reportForum(
            @PathVariable String forumId,
            @Valid @RequestBody ReportRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (jwtInfo == null) {
            throw new UnAuthorizedException("Je moet ingelogd zijn om een melding te maken.");
        }

        ReportResponse response = reportService.reportForum(forumId, request, jwtInfo);
        if (response == null) throw new ResourceNotFoundException("Forum niet gevonden: " + forumId);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/replies/{replyId}")
    @Operation(summary = "Report a reply")
    public ResponseEntity<ReportResponse> reportReply(
            @PathVariable String replyId,
            @Valid @RequestBody ReportRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (jwtInfo == null) {
            throw new UnAuthorizedException("Je moet ingelogd zijn om een melding te maken.");
        }

        ReportResponse response = reportService.reportReply(replyId, request, jwtInfo);
        if (response == null) throw new ResourceNotFoundException("Reactie niet gevonden: " + replyId);
        return ResponseEntity.status(201).body(response);
    }
}
