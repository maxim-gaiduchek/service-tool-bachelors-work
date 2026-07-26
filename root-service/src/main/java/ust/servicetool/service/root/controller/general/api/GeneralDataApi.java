package ust.servicetool.service.root.controller.general.api;

import ust.servicetool.service.root.domain.general.GeneralDataType;
import ust.servicetool.service.root.domain.general.dto.GeneralDataDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Set;

@Tag(name = "General Data", description = "General dictionary/reference data API")
@RequestMapping("/general")
public interface GeneralDataApi {

    @Operation(
            summary = "Get general reference data",
            description = """
                    Returns dictionary/reference data used in the system.
                    If no dataTypes are provided, all available data will be returned.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "General data loaded successfully"
    )
    @Parameter(
            name = "dataTypes",
            in = ParameterIn.QUERY,
            description = "Set of requested data types",
            example = "MANUFACTURER,SERVICE_REQUEST_TYPE"
    )
    @GetMapping
    GeneralDataDto getGeneralData(
            @ModelAttribute Set<GeneralDataType> dataTypes
    );
}
