package ust.servicetool.service.root.controller.general;

import ust.servicetool.service.root.controller.general.api.GeneralDataApi;
import ust.servicetool.service.root.domain.general.GeneralDataType;
import ust.servicetool.service.root.domain.general.dto.GeneralDataDto;
import ust.servicetool.service.root.domain.general.service.GeneralDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequiredArgsConstructor
public class GeneralDataController implements GeneralDataApi {

    private final GeneralDataService generalDataService;

    @Override
    public GeneralDataDto getGeneralData(Set<GeneralDataType> dataTypes) {
        return generalDataService.buildGeneralData(dataTypes);
    }
}
