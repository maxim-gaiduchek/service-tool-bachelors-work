import React, { ReactNode } from 'react';

import { Popover } from 'antd';
import { useTranslation } from 'react-i18next';

import styles from './CollapsedList.module.scss';

export const MAX_VISIBLE_LIST_VALUES = 5;

interface CollapsedListProps {
    values: ReactNode[];
    maxVisible?: number;
    empty?: ReactNode;
}

export const CollapsedList: React.FC<CollapsedListProps> = ({
    values,
    maxVisible = MAX_VISIBLE_LIST_VALUES,
    empty = '-',
}) => {
    const { t } = useTranslation('common', { keyPrefix: 'infoList' });

    const items = React.Children.toArray(values);
    if (items.length === 0) {
        return <div className={styles.list}>{empty}</div>;
    }

    const hiddenCount = items.length - maxVisible;
    return (
        <div className={styles.list}>
            {items.slice(0, maxVisible)}
            {hiddenCount > 0 && (
                <Popover
                    content={<div className={styles.popoverList}>{items}</div>}
                    placement="bottomLeft"
                >
                    <span className={styles.more}>
                        {t('more', { count: hiddenCount })}
                    </span>
                </Popover>
            )}
        </div>
    );
};
