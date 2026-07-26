import { Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

export const ServiceRequestServiceRequestForkliftsTableHeader = () => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.forklift.table.header';

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
        </StretchedFlex>
    );
};
