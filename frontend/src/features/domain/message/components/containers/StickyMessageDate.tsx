import React from 'react';

import { useTranslation } from 'react-i18next';

import dayjs from 'features/dates';

import styles from './StickyMessageDate.module.scss';

interface StickyMessageDateProps {
    date: string;
}

export const StickyMessageDate: React.FC<StickyMessageDateProps> = ({
    date,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'date',
    });

    const value = dayjs(date);
    const today = dayjs();

    let label: string;
    if (value.isSame(today, 'day')) {
        label = t('today');
    } else if (value.isSame(today.subtract(1, 'day'), 'day')) {
        label = t('yesterday');
    } else {
        label = value.format(
            value.isSame(today, 'year') ? 'D MMMM' : 'D MMMM YYYY',
        );
    }

    return (
        <div className={styles.container}>
            <span className={styles.date}>{label}</span>
        </div>
    );
};
