import React from 'react';

import { SearchOutlined, ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    useEntityTableSelection,
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { SectionHeader } from 'components/text';

import { usePagination, useSorting } from 'features/search';

import {
    ServiceRequestDto,
    ServiceRequestsFilter,
    ServiceRequestsSortVariant,
    ServiceRequestsTable,
    useServiceRequestsFiltering,
} from 'features/domain/service-request';

export const useServiceRequestTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<ServiceRequestDto>): UseEntityTableSelectModalResult => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'modal.select',
    });

    const filteringConfig = useServiceRequestsFiltering({ initParams: {} });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ServiceRequestsSortVariant>();

    const { selectedEntities, setSelectedEntities, rowSelection } =
        useEntityTableSelection({ values, multiple });

    const children = (
        <StretchedFlex byWidth vertical gap="large">
            <SectionHeader
                title={t('selectedTableTitle')}
                icon={<ToolOutlined />}
            />
            <ServiceRequestsTable
                data={selectedEntities}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <SectionHeader
                title={t('searchTableTitle')}
                icon={<SearchOutlined />}
            />
            <ServiceRequestsFilter filteringConfig={filteringConfig} />
            <ServiceRequestsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                showActions={false}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t('title'),
        width: 'min(1400px, 95vw)',
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedEntities),
        onCancel: () => setSelectedEntities(values),
        children,
    });
};
