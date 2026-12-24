import React from 'react';

import { Typography } from 'antd';

import { CollapsedList } from 'components/containers';
import { NoData } from 'components/text';

import { CustomFieldDto } from 'features/domain/custom-field';

import styles from './CustomFieldsCol.module.scss';

const MAX_VISIBLE_CUSTOM_FIELDS = 3;

interface CustomFieldsColProps {
    customFields?: CustomFieldDto[];
}

export const CustomFieldsCol: React.FC<CustomFieldsColProps> = ({
    customFields = [],
}) => (
    <CollapsedList
        values={customFields.map(({ id, key, value }) => (
            <div key={id} className={styles.field}>
                <Typography.Text type="secondary">{key}:</Typography.Text>{' '}
                {value}
            </div>
        ))}
        maxVisible={MAX_VISIBLE_CUSTOM_FIELDS}
        empty={<NoData />}
    />
);
