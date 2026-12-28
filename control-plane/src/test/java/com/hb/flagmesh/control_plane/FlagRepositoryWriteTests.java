package com.hb.flagmesh.control_plane;

import com.hb.flagmesh.control_plane.model.FeatureFlag;
import com.hb.flagmesh.control_plane.repository.FlagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class FlagRepositoryWriteTests {

    @Autowired
    private FlagRepository repository;

    @Test
    void insertsAndUpdatesAllFlagFields() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-01T10:00:00Z");
        FeatureFlag created = new FeatureFlag("test.write", false, 10, List.of("alice"),
                Map.of("limits", Map.of("burst", 5)), 1L, createdAt);
        FeatureFlag updated = new FeatureFlag(created.flagKey(), true, 75, List.of("bob"),
                Map.of("limits", Map.of("burst", 10)), 2L, createdAt.plusSeconds(1));

        assertThat(repository.updateFlag(updated)).isZero();
        repository.insertFlag(created);
        assertThat(repository.findFlagByKey(created.flagKey())).contains(created);

        assertThat(repository.updateFlag(updated)).isEqualTo(1);
        assertThat(repository.findFlagByKey(updated.flagKey())).contains(updated);
    }

    @Test
    void duplicateInsertStillRaisesDuplicateKeyException() {
        FeatureFlag flag = new FeatureFlag("test.duplicate", false, 0, List.of(), Map.of(),
                1L, OffsetDateTime.parse("2026-01-01T10:00:00Z"));

        repository.insertFlag(flag);

        assertThatThrownBy(() -> repository.insertFlag(flag)).isInstanceOf(DuplicateKeyException.class);
    }
}
