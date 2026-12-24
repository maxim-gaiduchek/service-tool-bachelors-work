import dayjs from 'features/dates';

import { ContractDto } from 'features/domain/contract';

export const isContractDto = (value: unknown): value is ContractDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'ownershipType' in value &&
    'company' in value &&
    'contractStartDate' in value;

export const isContractEnded = ({
    contractEndDate,
}: Pick<ContractDto, 'contractEndDate'>) =>
    !!contractEndDate &&
    !dayjs(contractEndDate, 'YYYY-MM-DD').isAfter(dayjs(), 'day');
