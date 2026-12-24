import React from 'react';

import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { useTranslation } from 'react-i18next';

import { ContractDto, isContractEnded } from 'features/domain/contract';

export interface ContractBadgeProps extends TextProps {
    contract: ContractDto;
}

export const ContractBadge: React.FC<ContractBadgeProps> = ({
    contract,
    ...textProps
}: ContractBadgeProps) => {
    const { contractNumber, contractEndDate } = contract;
    const { t } = useTranslation('contract');

    const ended = isContractEnded({ contractEndDate });

    return (
        <Typography.Text {...textProps}>
            #{contractNumber} {ended && `(${t('text.link.ended')})`}
        </Typography.Text>
    );
};
