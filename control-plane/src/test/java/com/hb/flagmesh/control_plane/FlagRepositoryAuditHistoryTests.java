package com.hb.flagmesh.control_plane;

import com.hb.flagmesh.control_plane.model.FlagAuditLog;
import com.hb.flagmesh.control_plane.repository.FlagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class FlagRepositoryAuditHistoryTests {

    @Autowired
    private FlagRepository repository;

    @Test
    void returnsOnlyTheRequestedFlagsAuditsNewestFirst() {
        String key = "payment.rate-limit";
        OffsetDateTime firstChange = OffsetDateTime.parse("2026-01-01T10:00:00Z");
        Map<String, Object> firstState = Map.of("payload", Map.of("burst", 5));
        Map<String, Object> secondState = Map.of("payload", Map.of("burst", 10));
        FlagAuditLog older = new FlagAuditLog(UUID.randomUUID(), key, "alice", firstState,
                secondState, firstChange);
        FlagAuditLog newer = new FlagAuditLog(UUID.randomUUID(), key, "bob", secondState,
                firstState, firstChange.plusSeconds(1));
        FlagAuditLog unrelated = new FlagAuditLog(UUID.randomUUID(), "payment.kill-switch",
                "charlie", firstState, secondState, firstChange.plusSeconds(2));

        repository.insertAuditLog(older);
        repository.insertAuditLog(newer);
        repository.insertAuditLog(unrelated);

        assertThat(repository.findAuditLogByFlagKey(key)).containsExactly(newer, older);
        assertThat(repository.findAuditLogByFlagKey("payment.fraud-v2")).isEmpty();
    }
}
