import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ContractDto, isContractEnded } from 'features/domain/contract';

export interface ContractLinkProps extends Omit<
    EntityBadgeProps,
    'to' | 'children'
> {
    contract: Pick<ContractDto, 'id' | 'contractEndDate'> &
        Pick<Partial<ContractDto>, 'contractNumber'>;
}

export const ContractLink: React.FC<ContractLinkProps> = ({
    contract,
    ...badgeProps
}: ContractLinkProps) => {
    const { id, contractNumber, contractEndDate } = contract;
    const { t } = useTranslation('contract');

    const ended = isContractEnded({ contractEndDate });

    return (
        <EntityBadge to={PATHS.COMPANIES.CONTRACTS.DETAIL(id)} {...badgeProps}>
            #{contractNumber} {ended && `(${t('text.link.ended')})`}
        </EntityBadge>
    );
};
