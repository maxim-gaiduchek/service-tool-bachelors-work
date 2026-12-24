import { TruckOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { SectionHeader } from 'components/text';

export const ServiceRequestTrucksTableHeader = () => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.truck.table.header',
    });

    return <SectionHeader title={t('title')} icon={<TruckOutlined />} />;
};
