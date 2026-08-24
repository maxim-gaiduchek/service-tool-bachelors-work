import React from 'react';

import { PATHS } from 'app/router';
import dayjs from 'features/dates';
import { ContractDto } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { LinkText } from 'components/text';

export interface ContractLinkProps {
    contract: ContractDto;
}

export const ContractLink: React.FC<ContractLinkProps> = ({
    contract,
}: ContractLinkProps) => {
    const { id, contractEndDate } = contract;
    const { t } = useTranslation('contract');

    const endDate = dayjs(contractEndDate, 'YYYY-MM-DD');
    const ended =
        contractEndDate &&
        (endDate.isBefore(dayjs(), 'day') || endDate.isSame(dayjs(), 'day'));

    return (
        <LinkText to={PATHS.COMPANIES.CONTRACTS.DETAIL(id)}>
            #{id} {ended && `(${t('text.link.ended')})`}
        </LinkText>
    );
};
