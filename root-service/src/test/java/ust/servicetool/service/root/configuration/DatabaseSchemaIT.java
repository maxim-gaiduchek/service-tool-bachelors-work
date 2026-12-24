package ust.servicetool.service.root.configuration;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseSchemaIT extends AbstractIntegrationTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void migrations_shouldIndexEveryForeignKeyOfPublicSchema() {
        var foreignKeysWithoutIndex = entityManager.createNativeQuery("""
                select c.conname
                from pg_constraint c
                where c.contype = 'f'
                  and array_length(c.conkey, 1) = 1
                  and c.connamespace = 'public'::regnamespace
                  and not exists (
                      select 1 from pg_index i
                      where i.indrelid = c.conrelid and i.indkey[0] = c.conkey[1]
                  )
                """).getResultList();

        assertThat(foreignKeysWithoutIndex).isEmpty();
    }
}
