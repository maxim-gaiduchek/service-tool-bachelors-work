package ust.servicetool.service.root.domain.contract.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;

class ContractMapperIT extends AbstractIntegrationTest {

    @Autowired
    private ContractMapper contractMapper;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void toHistoryDto_shouldReturnUnitsSortedById() {
        var truck = createTestTruck(1, null, null, null, false);
        truck.setId(1L);
        var attachment = createTestAttachment(2, null, null, null, false);
        attachment.setId(2L);
        var contract = createContract();

        contract.getUnits().addAll(List.of(truck, attachment));
        var historyDto = contractMapper.toHistoryDto(contract);
        contract.getUnits().clear();
        contract.getUnits().addAll(List.of(attachment, truck));
        var reorderedHistoryDto = contractMapper.toHistoryDto(contract);

        assertThat(reorderedHistoryDto.getUnits())
                .extracting(UnitBaseInfoDto::getId, UnitBaseInfoDto::getType)
                .containsExactly(tuple(1L, UnitType.TRUCK), tuple(2L, UnitType.ATTACHMENT));
        assertThat(objectMapper.valueToTree(reorderedHistoryDto).toString())
                .isEqualTo(objectMapper.valueToTree(historyDto).toString());
    }

    @Test
    void toHistoryDto_shouldContainDescription() {
        var contract = createContract();
        contract.setDescription("Contract description");

        assertThat(contractMapper.toHistoryDto(contract).getDescription()).isEqualTo("Contract description");
    }

    @Test
    void toHistoryDto_shouldReturnEmptyUnits_whenContractHasNoUnits() {
        assertThat(contractMapper.toHistoryDto(createContract()).getUnits()).isEmpty();
    }

    private Contract createContract() {
        var contract = createTestContract(1, UnitOwnershipType.SALE, LocalDate.now(), null, null);
        contract.setId(10L);
        return contract;
    }
}
