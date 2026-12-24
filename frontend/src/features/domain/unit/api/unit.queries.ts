import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { UnitDto } from 'features/domain/unit';

import { unitApi } from './unit.api';
import { unitKeysFactory } from './unit.keys';

export const useUnitQuery = (
    unitId: number | undefined,
): UseQueryResult<UnitDto, CustomAxiosError> =>
    useQuery({
        queryKey: unitKeysFactory.unit(unitId),
        placeholderData: undefined,
        queryFn: () => unitApi.get(unitId!),
        enabled: !!unitId,
    });
