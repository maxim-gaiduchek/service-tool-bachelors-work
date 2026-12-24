package ust.servicetool.service.root.domain.general.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.service.root.domain.general.GeneralDataType;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.mapper.EquipmentTypeMapper;
import ust.servicetool.service.root.domain.general.mapper.ManufacturerMapper;
import ust.servicetool.service.root.domain.general.mapper.ModelMapper;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestStatusMapper;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestTypeMapper;
import ust.servicetool.service.root.domain.general.service.EquipmentTypeService;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import ust.servicetool.service.root.domain.general.service.ModelService;
import ust.servicetool.service.root.domain.general.service.ServiceRequestStatusService;
import ust.servicetool.service.root.domain.general.service.ServiceRequestTypeService;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.mapper.RegionMapper;
import ust.servicetool.service.root.domain.location.service.RegionService;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeneralDataServiceImplTest {

    @Mock
    private RegionService regionService;
    @Mock
    private RegionMapper regionMapper;

    @Mock
    private ManufacturerService manufacturerService;
    @Mock
    private ManufacturerMapper manufacturerMapper;

    @Mock
    private ModelService modelService;
    @Mock
    private ModelMapper modelMapper;

    @Mock
    private EquipmentTypeService equipmentTypeService;
    @Mock
    private EquipmentTypeMapper equipmentTypeMapper;

    @Mock
    private ServiceRequestTypeService serviceRequestTypeService;
    @Mock
    private ServiceRequestTypeMapper serviceRequestTypeMapper;

    @Mock
    private ServiceRequestStatusService serviceRequestStatusService;
    @Mock
    private ServiceRequestStatusMapper serviceRequestStatusMapper;

    @InjectMocks
    private GeneralDataServiceImpl generalDataService;

    @Test
    void buildGeneralData_shouldReturnAllData_whenDataTypesIsNull() {
        var regionDtos = List.of(mock(RegionDto.class));
        var manufacturerDtos = List.of(mock(ManufacturerDto.class));
        var modelDtos = List.of(mock(ModelDto.class));
        var equipmentTypeDtos = List.of(mock(EquipmentTypeDto.class));
        var serviceRequestTypeDtos = List.of(mock(ServiceRequestTypeDto.class));
        var serviceRequestStatusDtos = List.of(mock(ServiceRequestStatusDto.class));

        when(regionService.findAll()).thenReturn(List.of());
        when(regionMapper.toDtos(any())).thenReturn(regionDtos);

        when(manufacturerService.findAll()).thenReturn(List.of());
        when(manufacturerMapper.toDtos(any())).thenReturn(manufacturerDtos);

        when(modelService.findAll()).thenReturn(List.of());
        when(modelMapper.toDtos(any())).thenReturn(modelDtos);

        when(equipmentTypeService.findAll()).thenReturn(List.of());
        when(equipmentTypeMapper.toDtos(any())).thenReturn(equipmentTypeDtos);

        when(serviceRequestTypeService.findAll()).thenReturn(List.of());
        when(serviceRequestTypeMapper.toDtos(any())).thenReturn(serviceRequestTypeDtos);

        when(serviceRequestStatusService.findAll()).thenReturn(List.of());
        when(serviceRequestStatusMapper.toDtos(any())).thenReturn(serviceRequestStatusDtos);

        var result = generalDataService.buildGeneralData(null);

        assertThat(result.getRegions()).isEqualTo(regionDtos);
        assertThat(result.getManufacturers()).isEqualTo(manufacturerDtos);
        assertThat(result.getModels()).isEqualTo(modelDtos);
        assertThat(result.getEquipmentTypes()).isEqualTo(equipmentTypeDtos);
        assertThat(result.getServiceRequestTypes()).isEqualTo(serviceRequestTypeDtos);
        assertThat(result.getServiceRequestStatuses()).isEqualTo(serviceRequestStatusDtos);

        verify(regionService).findAll();
        verify(manufacturerService).findAll();
        verify(equipmentTypeService).findAll();
        verify(serviceRequestTypeService).findAll();
        verify(serviceRequestStatusService).findAll();
    }

    @Test
    void buildGeneralData_shouldReturnAllData_whenDataTypesIsEmpty() {
        var regionDtos = List.of(mock(RegionDto.class));
        var manufacturerDtos = List.of(mock(ManufacturerDto.class));
        var modelDtos = List.of(mock(ModelDto.class));
        var equipmentTypeDtos = List.of(mock(EquipmentTypeDto.class));
        var serviceRequestTypeDtos = List.of(mock(ServiceRequestTypeDto.class));
        var serviceRequestStatusDtos = List.of(mock(ServiceRequestStatusDto.class));

        when(regionService.findAll()).thenReturn(List.of());
        when(regionMapper.toDtos(any())).thenReturn(regionDtos);

        when(manufacturerService.findAll()).thenReturn(List.of());
        when(manufacturerMapper.toDtos(any())).thenReturn(manufacturerDtos);

        when(modelService.findAll()).thenReturn(List.of());
        when(modelMapper.toDtos(any())).thenReturn(modelDtos);

        when(equipmentTypeService.findAll()).thenReturn(List.of());
        when(equipmentTypeMapper.toDtos(any())).thenReturn(equipmentTypeDtos);

        when(serviceRequestTypeService.findAll()).thenReturn(List.of());
        when(serviceRequestTypeMapper.toDtos(any())).thenReturn(serviceRequestTypeDtos);

        when(serviceRequestStatusService.findAll()).thenReturn(List.of());
        when(serviceRequestStatusMapper.toDtos(any())).thenReturn(serviceRequestStatusDtos);

        var result = generalDataService.buildGeneralData(Set.of());

        assertThat(result.getRegions()).isEqualTo(regionDtos);
        assertThat(result.getManufacturers()).isEqualTo(manufacturerDtos);
        assertThat(result.getModels()).isEqualTo(modelDtos);
        assertThat(result.getEquipmentTypes()).isEqualTo(equipmentTypeDtos);
        assertThat(result.getServiceRequestTypes()).isEqualTo(serviceRequestTypeDtos);
        assertThat(result.getServiceRequestStatuses()).isEqualTo(serviceRequestStatusDtos);
    }

    @Test
    void buildGeneralData_shouldReturnOnlyModels_whenOnlyModelRequested() {
        var modelDtos = List.of(mock(ModelDto.class));

        when(modelService.findAll()).thenReturn(List.of());
        when(modelMapper.toDtos(any())).thenReturn(modelDtos);

        var result = generalDataService.buildGeneralData(Set.of(GeneralDataType.MODEL));

        assertThat(result.getModels()).isEqualTo(modelDtos);
        assertThat(result.getManufacturers()).isNull();
        assertThat(result.getRegions()).isNull();
        verifyNoInteractions(manufacturerService, regionService);
    }

    @Test
    void buildGeneralData_shouldReturnOnlyRegions_whenOnlyRegionRequested() {
        var regionDtos = List.of(mock(RegionDto.class));

        when(regionService.findAll()).thenReturn(List.of());
        when(regionMapper.toDtos(any())).thenReturn(regionDtos);

        var result = generalDataService.buildGeneralData(Set.of(GeneralDataType.REGION));

        assertThat(result.getRegions()).isEqualTo(regionDtos);
        assertThat(result.getManufacturers()).isNull();
        assertThat(result.getEquipmentTypes()).isNull();
        assertThat(result.getServiceRequestTypes()).isNull();
        assertThat(result.getServiceRequestStatuses()).isNull();

        verify(regionService).findAll();
        verify(regionMapper).toDtos(any());

        verifyNoInteractions(manufacturerService, manufacturerMapper);
        verifyNoInteractions(equipmentTypeService, equipmentTypeMapper);
        verifyNoInteractions(serviceRequestTypeService, serviceRequestTypeMapper);
        verifyNoInteractions(serviceRequestStatusService, serviceRequestStatusMapper);
    }

    @Test
    void buildGeneralData_shouldReturnOnlyRequestedDataTypes() {
        var manufacturerDtos = List.of(mock(ManufacturerDto.class));
        var equipmentTypeDtos = List.of(mock(EquipmentTypeDto.class));

        when(manufacturerService.findAll()).thenReturn(List.of());
        when(manufacturerMapper.toDtos(any())).thenReturn(manufacturerDtos);

        when(equipmentTypeService.findAll()).thenReturn(List.of());
        when(equipmentTypeMapper.toDtos(any())).thenReturn(equipmentTypeDtos);

        var result = generalDataService.buildGeneralData(Set.of(
                GeneralDataType.MANUFACTURER,
                GeneralDataType.EQUIPMENT_TYPE
        ));

        assertThat(result.getRegions()).isNull();
        assertThat(result.getManufacturers()).isEqualTo(manufacturerDtos);
        assertThat(result.getEquipmentTypes()).isEqualTo(equipmentTypeDtos);
        assertThat(result.getServiceRequestTypes()).isNull();
        assertThat(result.getServiceRequestStatuses()).isNull();

        verify(manufacturerService).findAll();
        verify(manufacturerMapper).toDtos(any());
        verify(equipmentTypeService).findAll();
        verify(equipmentTypeMapper).toDtos(any());

        verifyNoInteractions(regionService, regionMapper);
        verifyNoInteractions(serviceRequestTypeService, serviceRequestTypeMapper);
        verifyNoInteractions(serviceRequestStatusService, serviceRequestStatusMapper);
    }

    @Test
    void buildGeneralData_shouldReturnOnlyServiceRequestData_whenOnlyServiceRequestTypesRequested() {
        var serviceRequestTypeDtos = List.of(mock(ServiceRequestTypeDto.class));
        var serviceRequestStatusDtos = List.of(mock(ServiceRequestStatusDto.class));

        when(serviceRequestTypeService.findAll()).thenReturn(List.of());
        when(serviceRequestTypeMapper.toDtos(any())).thenReturn(serviceRequestTypeDtos);

        when(serviceRequestStatusService.findAll()).thenReturn(List.of());
        when(serviceRequestStatusMapper.toDtos(any())).thenReturn(serviceRequestStatusDtos);

        var result = generalDataService.buildGeneralData(Set.of(
                GeneralDataType.SERVICE_REQUEST_TYPE,
                GeneralDataType.SERVICE_REQUEST_STATUS
        ));

        assertThat(result.getRegions()).isNull();
        assertThat(result.getManufacturers()).isNull();
        assertThat(result.getEquipmentTypes()).isNull();
        assertThat(result.getServiceRequestTypes()).isEqualTo(serviceRequestTypeDtos);
        assertThat(result.getServiceRequestStatuses()).isEqualTo(serviceRequestStatusDtos);

        verify(serviceRequestTypeService).findAll();
        verify(serviceRequestTypeMapper).toDtos(any());
        verify(serviceRequestStatusService).findAll();
        verify(serviceRequestStatusMapper).toDtos(any());

        verifyNoInteractions(regionService, regionMapper);
        verifyNoInteractions(manufacturerService, manufacturerMapper);
        verifyNoInteractions(equipmentTypeService, equipmentTypeMapper);
    }
}
