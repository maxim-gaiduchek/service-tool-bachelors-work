import React, { ReactNode } from 'react';

import { CollapsedList } from 'components/containers/collapsed-list';
import { joinClassNames } from 'utils/class-names';

import styles from './InfoList.module.scss';

const TITLE_ALIGN_CLASS_NAMES = {
    start: styles.titleStart,
    center: styles.titleCenter,
    end: styles.titleEnd,
};

interface InfoListItem {
    icon?: ReactNode;
    title: ReactNode;
    value: ReactNode | ReactNode[];
    fullWidth?: boolean;
}

export interface InfoListProps {
    items: InfoListItem[];
    layout?: 'vertical' | 'horizontal';
    titleAlign?: keyof typeof TITLE_ALIGN_CLASS_NAMES;
}

const InfoListValue: React.FC<Pick<InfoListItem, 'value'>> = ({ value }) => (
    <div className={styles.value}>
        {Array.isArray(value) ? <CollapsedList values={value} /> : value}
    </div>
);

export const InfoList: React.FC<InfoListProps> = ({
    items,
    layout = 'vertical',
    titleAlign = 'start',
}) => (
    <div
        className={joinClassNames(
            styles.list,
            layout === 'horizontal' && styles.horizontal,
        )}
    >
        {items.map((item, index) => (
            <div
                // eslint-disable-next-line react/no-array-index-key
                key={index}
                className={joinClassNames(
                    styles.item,
                    item.fullWidth && styles.itemFullWidth,
                )}
            >
                <div
                    className={joinClassNames(
                        styles.title,
                        layout === 'horizontal' &&
                            TITLE_ALIGN_CLASS_NAMES[titleAlign],
                    )}
                >
                    {item.icon}
                    {item.title}
                </div>
                <InfoListValue value={item.value} />
            </div>
        ))}
    </div>
);
