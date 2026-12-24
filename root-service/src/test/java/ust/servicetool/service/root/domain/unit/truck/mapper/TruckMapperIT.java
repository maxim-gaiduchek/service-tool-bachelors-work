package ust.servicetool.service.root.domain.unit.truck.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.truck.Truck;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;

class TruckMapperIT extends AbstractIntegrationTest {

    @Autowired
    private TruckMapper truckMapper;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void toHistoryDto_shouldReturnAttachmentsSortedById() {
        var firstAttachment = createAttachment(1L);
        var secondAttachment = createAttachment(2L);
        var truck = createTruck();

        truck.getAttachments().addAll(List.of(firstAttachment, secondAttachment));
        var historyDto = truckMapper.toHistoryDto(truck);
        truck.getAttachments().clear();
        truck.getAttachments().addAll(List.of(secondAttachment, firstAttachment));
        var reorderedHistoryDto = truckMapper.toHistoryDto(truck);

        assertThat(reorderedHistoryDto.getAttachments())
                .extracting(UnitBaseInfoDto::getId)
                .containsExactly(1L, 2L);
        assertThat(reorderedHistoryDto.getAttachments())
                .extracting(UnitBaseInfoDto::getSerialNumber)
                .containsExactly(firstAttachment.getSerialNumber(), secondAttachment.getSerialNumber());
        assertThat(objectMapper.valueToTree(reorderedHistoryDto).toString())
                .isEqualTo(objectMapper.valueToTree(historyDto).toString());
    }

    @Test
    void toHistoryDto_shouldReturnEmptyAttachments_whenTruckHasNoAttachments() {
        assertThat(truckMapper.toHistoryDto(createTruck()).getAttachments()).isEmpty();
    }

    private Truck createTruck() {
        var truck = createTestTruck(1, null, null, null, false);
        truck.setId(10L);
        return truck;
    }

    private Attachment createAttachment(Long id) {
        var attachment = createTestAttachment(id.intValue(), null, null, null, false);
        attachment.setId(id);
        return attachment;
    }
}
