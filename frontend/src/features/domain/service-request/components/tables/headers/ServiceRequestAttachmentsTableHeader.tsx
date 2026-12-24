import { ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { SectionHeader } from 'components/text';

export const ServiceRequestAttachmentsTableHeader = () => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.attachment.table.header',
    });

    return <SectionHeader title={t('title')} icon={<ToolOutlined />} />;
};
