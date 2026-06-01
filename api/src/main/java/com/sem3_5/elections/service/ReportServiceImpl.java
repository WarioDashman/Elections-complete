package com.sem3_5.elections.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.dto.ReportRequest;
import com.sem3_5.elections.dto.ReportResponse;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;
import com.sem3_5.elections.model.Report;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ForumRepository;
import com.sem3_5.elections.repository.ReplyRepository;
import com.sem3_5.elections.repository.ReportRepository;
import com.sem3_5.elections.security.JWToken;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link ReportService} providing report business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReportServiceImpl implements ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ReportRepository reportRepository;
    private final ForumRepository forumRepository;
    private final ReplyRepository replyRepository;
    private final AccountRepository accountRepository;

    @Override
    public ReportResponse reportForum(String forumId, ReportRequest request, JWToken jwtInfo) {
        log.info("Reporting forum id={} reason={}", forumId, request.getReason());
        Forum forum = forumRepository.findById(forumId);
        if (forum == null || forum.isDeleted()) {
            log.warn("Forum not found or deleted for report: id={}", forumId);
            return null;
        }

        forum.setReported(forum.getReported() + 1);
        forumRepository.save(forum);

        Report report = buildReport(request, jwtInfo);
        report.setForum(forum);
        reportRepository.save(report);

        return toResponse(report);
    }

    @Override
    public ReportResponse reportReply(String replyId, ReportRequest request, JWToken jwtInfo) {
        Reply reply = replyRepository.findById(replyId);
        if (reply == null || reply.isDeleted()) return null;

        reply.setReported(reply.getReported() + 1);
        replyRepository.save(reply);

        Report report = buildReport(request, jwtInfo);
        report.setReply(reply);
        reportRepository.save(report);

        return toResponse(report);
    }

    private Report buildReport(ReportRequest request, JWToken jwtInfo) {
        Report report = new Report();
        report.setReason(request.getReason());
        report.setAnonymous(request.isAnonymous());

        if (!request.isAnonymous() && jwtInfo.getAccountId() != null) {
            Account reporter = accountRepository.findById(jwtInfo.getAccountId().toString());
            report.setReporter(reporter);
        }

        return report;
    }

    private ReportResponse toResponse(Report report) {
        String reporterName = null;
        if (!report.isAnonymous() && report.getReporter() != null) {
            reporterName = report.getReporter().getName();
        }
        Long forumId = report.getForum() != null ? report.getForum().getId() : null;
        Long replyId = report.getReply() != null ? report.getReply().getId() : null;

        return new ReportResponse(
                report.getId(),
                forumId,
                replyId,
                reporterName,
                report.getReason(),
                report.isAnonymous(),
                report.getCreatedAt()
        );
    }
}
