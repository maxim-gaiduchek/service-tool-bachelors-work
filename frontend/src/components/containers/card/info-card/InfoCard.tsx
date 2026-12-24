import React, { PropsWithChildren } from 'react';

import { Card, CardProps, Empty } from 'antd';

import { InfoList, InfoListProps } from 'components/containers/card/info-list';
import { useScreenBreakpoints } from 'components/layout';
import { joinClassNames } from 'utils/class-names';

import styles from './InfoCard.module.scss';

export interface InfoCardProps extends Omit<CardProps, 'title'> {
    title?: React.ReactNode;
    icon?: React.ReactNode;
    cardExtra?: React.ReactNode;
    listItems?: InfoListProps['items'];
    listProps?: Omit<InfoListProps, 'items'>;
    empty?: boolean | React.ReactNode;
}

export const InfoCard: React.FC<InfoCardProps & PropsWithChildren> = ({
    title,
    icon,
    cardExtra,
    listItems = [],
    listProps,
    empty,
    children,
    className,
    ...cardProps
}) => {
    const { isPhone } = useScreenBreakpoints();

    const cardTitle = (title || icon) && (
        <span className={styles.title}>
            {icon}
            {title}
        </span>
    );

    const renderContent = () => {
        if (empty) {
            return (
                <Empty
                    className={styles.empty}
                    image={Empty.PRESENTED_IMAGE_SIMPLE}
                    description={empty === true ? undefined : empty}
                />
            );
        }
        return (
            <>
                {listItems.length > 0 && (
                    <InfoList items={listItems} {...listProps} />
                )}
                {children}
            </>
        );
    };

    return (
        <Card
            title={cardTitle}
            className={joinClassNames(styles.card, className)}
            extra={cardExtra}
            size={isPhone ? 'small' : undefined}
            {...cardProps}
        >
            {renderContent()}
        </Card>
    );
};
