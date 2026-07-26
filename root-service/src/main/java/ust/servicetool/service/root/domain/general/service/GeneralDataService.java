package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.GeneralDataType;
import ust.servicetool.service.root.domain.general.dto.GeneralDataDto;

import java.util.Set;

public interface GeneralDataService {

    GeneralDataDto buildGeneralData(Set<GeneralDataType> dataTypes);
}
