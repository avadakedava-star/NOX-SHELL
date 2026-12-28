package io.noxshell.ai.domain.agent.adapter.repository;

import io.noxshell.ai.domain.agent.service.audit.ToolExecutionRecord;
import java.util.List;

public interface IToolExecutionRepository {
    void save(ToolExecutionRecord record);
    List<ToolExecutionRecord> findBySession(String userId, String sessionId);
}
