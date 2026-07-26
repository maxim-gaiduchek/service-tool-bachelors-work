import React, { PropsWithChildren } from 'react';

import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { useTranslation } from 'react-i18next';

interface DeletedStatusProps {
    deleted?: boolean;
    type?: TextProps['type'];
}

export const DeletedStatus: React.FC<
    DeletedStatusProps & PropsWithChildren
> = ({ deleted = true, type, children }) => {
    const { t } = useTranslation();
    const ns = 'deletedStatus';
    return (
        <Typography.Text delete={deleted} type={deleted ? 'danger' : type}>
            {children ?? (deleted ? t(`${ns}.deleted`) : t(`${ns}.active`))}
        </Typography.Text>
    );
};
