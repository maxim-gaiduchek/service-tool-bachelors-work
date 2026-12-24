import React, { ReactNode, useState } from 'react';

import { Flex, Input, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { useModal } from 'components/modal';

import { buildUserFullName, UserName } from 'features/domain/user';

interface UseUserDeleteModalProps {
    user: UserName;
    title: ReactNode;
    description: ReactNode;
    onDelete: () => Promise<unknown>;
}

export const useUserDeleteModal = ({
    user,
    title,
    description,
    onDelete,
}: UseUserDeleteModalProps) => {
    const { t } = useTranslation('user', { keyPrefix: 'modal.delete' });
    const [confirmationName, setConfirmationName] = useState('');

    const fullName = buildUserFullName(user);
    const confirmed = confirmationName.trim() === fullName;
    const mismatch = confirmationName.trim() !== '' && !confirmed;

    return useModal({
        title,
        okText: t('ok'),
        okButtonProps: { danger: true, disabled: !confirmed },
        destroyOnHidden: true,
        afterClose: () => setConfirmationName(''),
        onOk: async () => {
            if (!confirmed) {
                return;
            }
            await onDelete();
        },
        children: (
            <Flex vertical gap="small">
                <Typography.Paragraph>{description}</Typography.Paragraph>
                <Typography.Text>{t('nameHint')}</Typography.Text>
                <Typography.Text strong copyable={{ text: fullName }}>
                    {fullName}
                </Typography.Text>
                <Input
                    value={confirmationName}
                    onChange={(e) => setConfirmationName(e.target.value)}
                    placeholder={t('namePlaceholder')}
                    status={mismatch ? 'error' : undefined}
                    autoComplete="off"
                    aria-label={t('namePlaceholder')}
                />
                {mismatch && (
                    <Typography.Text type="danger">
                        {t('nameMismatch')}
                    </Typography.Text>
                )}
            </Flex>
        ),
    });
};
