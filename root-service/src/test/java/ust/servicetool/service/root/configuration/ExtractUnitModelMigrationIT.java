package ust.servicetool.service.root.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class ExtractUnitModelMigrationIT extends AbstractIntegrationTest {

    private static final String MIGRATION = "db/migration/V2026_12_11_10_00_00__extract_unit_model_to_model_table.sql";
    private static final String SCHEMA = "extract_unit_model_test";
    private static final String MODEL_OF_UNIT = """
            select m.name, m.manufacturer_id, m.id
            from %s.unit u
                     join %s.model m on m.id = u.model_id
            where u.id = ?
            """.formatted(SCHEMA, SCHEMA);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws IOException {
        jdbcTemplate.execute("""
                create schema %1$s;
                create table %1$s.manufacturer
                (
                    id          bigint       not null primary key,
                    created_at  timestamp,
                    updated_at  timestamp,
                    name        varchar(255) not null,
                    unit_type   varchar(50)  not null,
                    description text,
                    deleted     boolean      not null
                );
                create table %1$s.unit
                (
                    id              bigint       not null primary key,
                    type            varchar(50)  not null,
                    model           varchar(255) not null,
                    manufacturer_id bigint       not null
                        constraint fk_unit_manufacturer references %1$s.manufacturer
                );
                insert into %1$s.manufacturer (id, name, unit_type, deleted)
                values (1, 'Truck manufacturer 1', 'TRUCK', false),
                       (2, 'Truck manufacturer 2', 'TRUCK', false),
                       (3, 'Attachment manufacturer', 'ATTACHMENT', false);
                insert into %1$s.unit (id, type, model, manufacturer_id)
                values (1, 'TRUCK', 'FD25', 1),
                       (2, 'TRUCK', ' fd25 ', 2),
                       (3, 'TRUCK', 'FD25', 1),
                       (4, 'TRUCK', 'X1', 2),
                       (5, 'TRUCK', 'x1', 1),
                       (6, 'TRUCK', '  ', 2),
                       (7, 'ATTACHMENT', 'FD25', 3);
                """.formatted(SCHEMA));
        var migration = new ClassPathResource(MIGRATION).getContentAsString(StandardCharsets.UTF_8);
        jdbcTemplate.execute(migration.replace("public.", SCHEMA + "."));
    }

    @Test
    void migration_shouldGroupModelsByTrimmedNameIgnoringCasePerUnitType() {
        assertThat(jdbcTemplate.queryForObject("select count(*) from %s.model".formatted(SCHEMA), Long.class))
                .isEqualTo(4);
        var firstModelId = modelOf(1).id();
        assertThat(modelOf(2).id()).isEqualTo(firstModelId);
        assertThat(modelOf(3).id()).isEqualTo(firstModelId);
        assertThat(modelOf(7).id()).isNotEqualTo(firstModelId);
    }

    @Test
    void migration_shouldTakeMostFrequentSpellingAndManufacturer() {
        assertThat(modelOf(1)).isEqualTo(new UnitModel("FD25", 1L, modelOf(1).id()));
    }

    @Test
    void migration_shouldTakeFirstSpellingAndLowestManufacturerId_whenCountsAreEqual() {
        var model = modelOf(4);

        assertThat(model.name()).isEqualTo("X1");
        assertThat(model.manufacturerId()).isEqualTo(1L);
        assertThat(modelOf(5).id()).isEqualTo(model.id());
    }

    @Test
    void migration_shouldUseDefaultName_whenModelIsBlank() {
        assertThat(modelOf(6).name()).isEqualTo("Model not identified");
        assertThat(modelOf(6).manufacturerId()).isEqualTo(2L);
    }

    @Test
    void migration_shouldKeepAttachmentModelWithAttachmentManufacturer() {
        assertThat(modelOf(7).name()).isEqualTo("FD25");
        assertThat(modelOf(7).manufacturerId()).isEqualTo(3L);
    }

    @Test
    void migration_shouldDropOldUnitColumnsAndRequireModel() {
        var columns = jdbcTemplate.queryForList("""
                select column_name, is_nullable
                from information_schema.columns
                where table_schema = ? and table_name = 'unit'
                """, SCHEMA);

        assertThat(columns)
                .extracting(column -> column.get("column_name"))
                .containsExactlyInAnyOrder("id", "type", "model_id");
        assertThat(columns)
                .filteredOn(column -> "model_id".equals(column.get("column_name")))
                .extracting(column -> column.get("is_nullable"))
                .containsExactly("NO");
    }

    private UnitModel modelOf(long unitId) {
        return jdbcTemplate.queryForObject(MODEL_OF_UNIT,
                (resultSet, rowNumber) -> new UnitModel(resultSet.getString("name"),
                        resultSet.getLong("manufacturer_id"), resultSet.getLong("id")),
                unitId);
    }

    private record UnitModel(String name, Long manufacturerId, Long id) {
    }
}
