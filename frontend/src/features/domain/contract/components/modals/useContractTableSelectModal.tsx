import React, { useEffect, useMemo, useState } from 'react';

import { FileTextOutlined, SearchOutlined } from '@ant-design/icons';
import { Table, TableProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    areEntitiesEqual,
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { SectionHeader } from 'components/text';

import { usePagination, useSorting } from 'features/search';

import {
    ContractDto,
    ContractFilter,
    ContractsSortVariant,
    ContractsTable,
    useContractFiltering,
    useContractsQuery,
} from 'features/domain/contract';

export const useContractTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<ContractDto>): UseEntityTableSelectModalResult => {
    const [selectedContracts, setSelectedContracts] =
        useState<ContractDto[]>(values);
    const [syncedValues, setSyncedValues] = useState(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedContracts(values);
    }

    const filteringConfig = useContractFiltering({ initParams: {} });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ContractsSortVariant>();

    const { data: contractsPage, isLoading: contractsLoading } =
        useContractsQuery({
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        });

    useEffect(() => {
        paginationConfig?.setTotalMatches(contractsPage?.totalMatches);
    }, [contractsPage?.totalMatches, paginationConfig]);

    const { t } = useTranslation('contract', { keyPrefix: 'modal.select' });

    const visibleSearchContracts = useMemo(
        () => contractsPage?.contracts ?? [],
        [contractsPage?.contracts],
    );

    const visibleSearchContractIds = useMemo(
        () => new Set(visibleSearchContracts.map((contract) => contract.id)),
        [visibleSearchContracts],
    );

    const visibleSearchContractsMap = useMemo(
        () =>
            new Map(
                visibleSearchContracts.map(
                    (contract) => [contract.id, contract] as const,
                ),
            ),
        [visibleSearchContracts],
    );

    const handleSelect = (record: ContractDto, selected: boolean) => {
        setSelectedContracts((prev) => {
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
        selectedRows: ContractDto[],
    ) => {
        setSelectedContracts((prev) => {
            if (!multiple) {
                const validSelectedRows = selectedRows.filter(
                    (item): item is ContractDto => Boolean(item),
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

            visibleSearchContractIds.forEach((id) => {
                if (!selectedKeysSet.has(id)) {
                    prevMap.delete(id);
                }
            });

            visibleSearchContractIds.forEach((id) => {
                if (selectedKeysSet.has(id)) {
                    const contract = visibleSearchContractsMap.get(id);
                    if (contract) {
                        prevMap.set(id, contract);
                    }
                }
            });

            return Array.from(prevMap.values());
        });
    };

    const rowSelection: TableProps<ContractDto>['rowSelection'] = {
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedContracts.map((contract) => contract.id),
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
            <SectionHeader
                title={t('selectedTableTitle')}
                icon={<FileTextOutlined />}
            />
            <ContractsTable
                data={selectedContracts}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
            />
            <SectionHeader
                title={t('searchTableTitle')}
                icon={<SearchOutlined />}
            />
            <ContractFilter filteringConfig={filteringConfig} />
            <ContractsTable
                data={contractsPage?.contracts}
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                rowSelection={rowSelection}
                enableQuery={false}
                showActions={false}
                loading={contractsLoading}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t('title'),
        style: {
            minWidth: '80vw',
        },
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedContracts),
        onCancel: () => {
            setSelectedContracts(values);
        },
        children,
    });
};
