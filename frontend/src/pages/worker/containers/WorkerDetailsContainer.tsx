import React, { useMemo } from 'react';

import { Flex } from 'antd';
import { useTranslation } from 'react-i18next';

import { PersonalChatButton } from 'features/domain/chat';
import { CustomFieldsCard } from 'features/domain/custom-field';
import { ServiceRequestsTableSection } from 'features/domain/service-request';
import { UserContactsInfoCard, UserDetailsLayout } from 'features/domain/user';
import { WorkerDto, WorkerWorkInfoCard } from 'features/domain/worker';

interface WorkerDetailsContainerProps {
    worker: WorkerDto;
}

export const WorkerDetailsContainer: React.FC<WorkerDetailsContainerProps> = ({
    worker,
}) => {
    const { t } = useTranslation('worker', {
        keyPrefix: 'page.detail.serviceRequests',
    });

    const serviceRequestsParams = useMemo(
        () => ({ regionIds: (worker.regions ?? []).map(({ id }) => id) }),
        [worker.regions],
    );

    return (
        <Flex vertical gap="large">
            <UserDetailsLayout
                avatars={worker.avatars}
                avatarExtra={<PersonalChatButton user={worker} />}
            >
                <UserContactsInfoCard user={worker} />
                <WorkerWorkInfoCard worker={worker} />
                <CustomFieldsCard entityType="USER" entityId={worker.id} />
            </UserDetailsLayout>
            <ServiceRequestsTableSection
                title={t('title')}
                filterParams={serviceRequestsParams}
                enableQuery={serviceRequestsParams.regionIds.length > 0}
            />
        </Flex>
    );
};
