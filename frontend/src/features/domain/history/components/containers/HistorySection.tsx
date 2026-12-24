import React, { PropsWithChildren } from 'react';

import { HistoryOutlined } from '@ant-design/icons';

import { hasAccess } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { SectionHeader } from 'components/text';

import { useUser } from 'features/auth';

import { Role } from 'features/domain/user';

interface HistorySectionProps extends PropsWithChildren {
    title: string;
    roles?: Role[];
}

export const HistorySection: React.FC<HistorySectionProps> = ({
    title,
    roles,
    children,
}) => {
    const { user } = useUser();
    if (!hasAccess(user, roles)) {
        return null;
    }
    return (
        <StretchedFlex vertical byWidth>
            <SectionHeader title={title} icon={<HistoryOutlined />} />
            {children}
        </StretchedFlex>
    );
};
