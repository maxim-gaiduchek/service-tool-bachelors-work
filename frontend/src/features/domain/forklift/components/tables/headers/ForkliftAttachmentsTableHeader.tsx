import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { App, Space, Typography } from 'antd';
import {
    ForkliftDto,
    useAttachComponentsToForkliftUpdateMutation,
} from 'features/domain/forklift';
import {
    ForkliftComponentDto,
    useForkliftComponentTableSelectModal,
} from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';

interface ForkliftAttachmentsTableHeaderProps {
    forklift: ForkliftDto;
}

export const ForkliftAttachmentsTableHeader: React.FC<
    ForkliftAttachmentsTableHeaderProps
> = ({ forklift }) => {
    const { notification } = App.useApp();
    const { mutateAsync: attachComponentsToForklift } =
        useAttachComponentsToForkliftUpdateMutation();

    const { t } = useTranslation();
    const ns = 'forklift.page.detail.attachment.table.header';

    const onComponentsSelect = async (values: ForkliftComponentDto[]) => {
        const componentsIdDtos = values.map((componentDto) => ({
            id: componentDto.id,
        }));
        return attachComponentsToForklift({
            id: forklift.id,
            entity: { components: componentsIdDtos },
        })
            .then(() => {
                notification.success({
                    description: t(`${ns}.action.add.success`, {
                        serialNumber: forklift.serialNumber,
                    }),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.action.add.error`, {
                        serialNumber: forklift.serialNumber,
                    }),
                });
            });
    };

    const {
        modal: forkliftComponentTableSelectModal,
        show: showForkliftComponentTableSelectModal,
    } = useForkliftComponentTableSelectModal({
        values: forklift.components,
        onSelect: onComponentsSelect,
    });

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
            <Space size="middle">
                <GuardedButton
                    roles={[
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_MANAGER',
                        'ROLE_SERVICE_COORDINATOR',
                    ]}
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={showForkliftComponentTableSelectModal}
                >
                    {t(`${ns}.action.add.button`)}
                </GuardedButton>
            </Space>
            {forkliftComponentTableSelectModal}
        </StretchedFlex>
    );
};
