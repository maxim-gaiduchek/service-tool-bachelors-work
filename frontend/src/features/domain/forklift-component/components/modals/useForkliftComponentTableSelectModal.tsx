import React, { useEffect, useMemo, useState } from 'react';

import { SearchOutlined, ToolOutlined } from '@ant-design/icons';
import { Table, TableProps } from 'antd';
import {
    ForkliftComponentDto,
    ForkliftComponentsFilter,
    ForkliftComponentsSortVariant,
    ForkliftComponentsTable,
    useForkliftComponentFiltering,
    useForkliftComponentsQuery,
} from 'features/domain/forklift-component';
import { usePagination, useSorting } from 'features/search';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { TitleWithIcon } from 'components/text';

export const useForkliftComponentTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<ForkliftComponentDto>): UseEntityTableSelectModalResult => {
    const [selectedForkliftComponents, setSelectedForkliftComponents] =
        useState<ForkliftComponentDto[]>(values);

    const filteringConfig = useForkliftComponentFiltering();
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ForkliftComponentsSortVariant>();

    const {
        data: forkliftComponentsPage,
        isLoading: forkliftComponentsLoading,
    } = useForkliftComponentsQuery({
        ...filteringConfig?.filterParams,
        page: paginationConfig?.page,
        pageSize: paginationConfig?.pageSize,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        setSelectedForkliftComponents(values);
    }, [values]);

    useEffect(() => {
        paginationConfig?.setTotalMatches(forkliftComponentsPage?.totalMatches);
    }, [forkliftComponentsPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation();
    const ns = 'forkliftComponent.modal.select';

    const visibleSearchForkliftComponents = useMemo(
        () => forkliftComponentsPage?.forkliftComponents ?? [],
        [forkliftComponentsPage?.forkliftComponents],
    );

    const visibleSearchForkliftComponentIds = useMemo(
        () =>
            new Set(
                visibleSearchForkliftComponents.map(
                    (forkliftComponent) => forkliftComponent.id,
                ),
            ),
        [visibleSearchForkliftComponents],
    );

    const visibleSearchForkliftComponentsMap = useMemo(
        () =>
            new Map(
                visibleSearchForkliftComponents.map(
                    (forkliftComponent) =>
                        [forkliftComponent.id, forkliftComponent] as const,
                ),
            ),
        [visibleSearchForkliftComponents],
    );

    const handleSelect = (record: ForkliftComponentDto, selected: boolean) => {
        setSelectedForkliftComponents((prev) => {
            if (!multiple) {
                return selected ? [record] : [];
            }

            if (selected) {
                const exists = prev.some((item) => item.id === record.id);
                return exists ? prev : [...prev, record];
            }

            return prev.filter((item) => item.id !== record.id);
        });
    };

    const handleChange = (
        selectedRowKeys: React.Key[],
        selectedRows: ForkliftComponentDto[],
    ) => {
        setSelectedForkliftComponents((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is ForkliftComponentDto => Boolean(item),
                );

                return validSelectedRows.length > 0
                    ? [validSelectedRows[validSelectedRows.length - 1]]
                    : [];
            }

            const selectedKeysSet = new Set(
                selectedRowKeys.map(Number).filter((key) => !Number.isNaN(key)),
            );

            const prevMap = new Map(
                prev.map((item) => [item.id, item] as const),
            );

            visibleSearchForkliftComponentIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchForkliftComponentIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const forkliftComponent =
                        visibleSearchForkliftComponentsMap.get(id);
                    if (forkliftComponent) {
                        prevMap.set(id, forkliftComponent);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<ForkliftComponentDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedForkliftComponents.map(
            (forkliftComponent) => forkliftComponent.id,
        ),
        onSelect: handleSelect,
        onChange: handleChange,
        selections: multiple
            ? [
                  Table.SELECTION_ALL,
                  Table.SELECTION_INVERT,
                  Table.SELECTION_NONE,
              ]
            : undefined,
        preserveSelectedRowKeys: true,
    };

    const children = (
        <StretchedFlex byWidth vertical gap="large">
            <TitleWithIcon icon={<ToolOutlined />} level={4}>
                {t(`${ns}.selectedTableTitle`)}
            </TitleWithIcon>
            <ForkliftComponentsTable
                data={selectedForkliftComponents}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <TitleWithIcon icon={<SearchOutlined />} level={4}>
                {t(`${ns}.searchTableTitle`)}
            </TitleWithIcon>
            <ForkliftComponentsFilter filteringConfig={filteringConfig} />
            <ForkliftComponentsTable
                data={forkliftComponentsPage?.forkliftComponents}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={forkliftComponentsLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t(`${ns}.title`),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedForkliftComponents),
        onCancel: () => {
            setSelectedForkliftComponents(values);
        },
        children,
    });
};
