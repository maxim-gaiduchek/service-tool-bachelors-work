import { authErrorConfigs } from 'features/auth';
import { apiErrorConfigs, ErrorConfig } from 'features/errors';

import { attachmentErrorConfigs } from 'features/domain/attachment';
import { chatErrorConfigs } from 'features/domain/chat';
import { companyErrorConfigs } from 'features/domain/company';
import { contactPersonErrorConfigs } from 'features/domain/contact-person';
import { contractErrorConfigs } from 'features/domain/contract';
import { customFieldErrorConfigs } from 'features/domain/custom-field';
import { equipmentTypeErrorConfigs } from 'features/domain/equipment-type';
import { historyErrorConfigs } from 'features/domain/history';
import { locationErrorConfigs } from 'features/domain/location';
import { manufacturerErrorConfigs } from 'features/domain/manufacturer';
import { messageErrorConfigs } from 'features/domain/message';
import { modelErrorConfigs } from 'features/domain/model';
import { regionErrorConfigs } from 'features/domain/region';
import { serviceRequestErrorConfigs } from 'features/domain/service-request';
import { serviceRequestStatusErrorConfigs } from 'features/domain/service-request-status';
import { serviceRequestTypeErrorConfigs } from 'features/domain/service-request-type';
import { truckErrorConfigs } from 'features/domain/truck';
import { unitErrorConfigs } from 'features/domain/unit';
import { userErrorConfigs } from 'features/domain/user';
import { workerErrorConfigs } from 'features/domain/worker';

export const APP_ERROR_CONFIGS: ErrorConfig[] = [
    ...apiErrorConfigs,
    ...authErrorConfigs,
    ...userErrorConfigs,
    ...workerErrorConfigs,
    ...contactPersonErrorConfigs,
    ...companyErrorConfigs,
    ...regionErrorConfigs,
    ...locationErrorConfigs,
    ...contractErrorConfigs,
    ...unitErrorConfigs,
    ...truckErrorConfigs,
    ...attachmentErrorConfigs,
    ...equipmentTypeErrorConfigs,
    ...manufacturerErrorConfigs,
    ...modelErrorConfigs,
    ...serviceRequestErrorConfigs,
    ...serviceRequestStatusErrorConfigs,
    ...serviceRequestTypeErrorConfigs,
    ...chatErrorConfigs,
    ...messageErrorConfigs,
    ...historyErrorConfigs,
    ...customFieldErrorConfigs,
];
