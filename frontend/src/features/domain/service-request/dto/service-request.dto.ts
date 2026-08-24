import { IdDto } from 'features/common';
import { ContactPersonDto } from 'features/domain/contact-person';
import { ServiceRequestStatusDto } from 'features/domain/service-request-status';
import { ServiceRequestTypeDto } from 'features/domain/service-request-type';
import { UnitBaseInfoDto } from 'features/domain/unit';

export interface ServiceRequestDto {
    id: number;
    createdAt: string;
    issueDescription?: string;
    preferredExecutionDate?: string;
    preferredExecutionTime?: string;
    resultComment?: string;
    requestType: ServiceRequestTypeDto;
    requestStatus: ServiceRequestStatusDto;
    units: UnitBaseInfoDto[];
    createdByContactPerson: ContactPersonDto;
}

export interface CreateServiceRequestDto {
    issueDescription?: string;
    preferredExecutionDate?: string;
    preferredExecutionTime?: string;
    requestType: IdDto;
    units: IdDto[];
}

export interface CreateEmergencyServiceRequestDto {
    issueDescription?: string;
    units: IdDto[];
}

export interface UpdateServiceRequestDto {
    issueDescription?: string;
    preferredExecutionDate?: string;
    preferredExecutionTime?: string;
    requestType: IdDto;
    requestStatus: IdDto;
    units: IdDto[];
}

export interface UpdateServiceRequestStatusDto {
    requestStatus?: IdDto;
}

export interface CloseServiceRequestDto {
    resultComment?: string;
    requestStatus: IdDto;
}
