import { QueryKey } from '@tanstack/react-query';

import { attachmentKeysFactory } from 'features/domain/attachment';
import { companyKeysFactory } from 'features/domain/company';
import { contractKeysFactory } from 'features/domain/contract';
import { customFieldKeysFactory } from 'features/domain/custom-field';
import { historyKeysFactory } from 'features/domain/history';
import { locationKeysFactory } from 'features/domain/location';
import { regionKeysFactory } from 'features/domain/region';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { truckKeysFactory } from 'features/domain/truck';

export const getRoleDependentQueryKeys = (): QueryKey[] => [
    companyKeysFactory.all(),
    contractKeysFactory.all(),
    locationKeysFactory.all(),
    regionKeysFactory.all(),
    serviceRequestKeysFactory.all(),
    truckKeysFactory.all(),
    attachmentKeysFactory.all(),
    customFieldKeysFactory.all(),
    historyKeysFactory.all(),
];
