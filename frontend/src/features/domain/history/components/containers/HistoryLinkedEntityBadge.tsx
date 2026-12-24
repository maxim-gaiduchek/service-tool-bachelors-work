import React from 'react';

import { EntityBadge } from 'components/text';

import { HistoryDto } from 'features/domain/history';

interface HistoryLinkedEntityBadgeProps {
    history: HistoryDto;
    label: string;
    buildPath: (id: number) => string;
}

export const HistoryLinkedEntityBadge: React.FC<
    HistoryLinkedEntityBadgeProps
> = ({ history, label, buildPath }) => {
    if (history.linkedEntityId === undefined) {
        return null;
    }
    const number =
        history.linkedEntityType === 'CONTRACT' && history.linkedContractNumber
            ? history.linkedContractNumber
            : history.linkedEntityId;
    return (
        <EntityBadge to={buildPath(history.linkedEntityId)}>
            {label} #{number}
        </EntityBadge>
    );
};
