import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { UnitDocumentDto } from 'features/domain/unit/document';

import { unitDocumentApi } from './unit-document.api';
import { unitDocumentKeysFactory } from './unit-document.keys';

export const useUnitDocumentQuery = (
    unitId: number | undefined,
): UseQueryResult<UnitDocumentDto[], CustomAxiosError> =>
    useQuery({
        queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
        placeholderData: undefined,
        queryFn: () => unitDocumentApi.getAll(unitId!),
        enabled: !!unitId,
    });
