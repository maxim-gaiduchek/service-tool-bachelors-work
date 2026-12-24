import React from 'react';

import {
    IdcardOutlined,
    SearchOutlined,
    TeamOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Empty, Tabs, Tag } from 'antd';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import {
    useEntityTableSelection,
    UseEntityTableSelectModalProps,
    UseEntityTableSelectModalResult,
} from 'components/inputs';
import { useModal } from 'components/modal';
import { SectionHeader } from 'components/text';

import { useUser } from 'features/auth';
import { usePagination, useSorting } from 'features/search';

import {
    ContactPeopleFilter,
    ContactPeopleSortVariant,
    ContactPeopleTable,
    ContactPersonDto,
    useContactPersonFiltering,
} from 'features/domain/contact-person';
import { UserBadge, UserDto } from 'features/domain/user';
import {
    useWorkerFiltering,
    WorkerDto,
    WorkersFilter,
    WorkersSortVariant,
    WorkersTable,
} from 'features/domain/worker';

import styles from './ChatModals.module.scss';

export const useChatMembersTableSelectModal = ({
    values = [],
    onSelect,
    multiple = true,
}: UseEntityTableSelectModalProps<UserDto>): UseEntityTableSelectModalResult => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'modal.selectMembers',
    });
    const { user } = useUser();

    const workerFilteringConfig = useWorkerFiltering({ initParams: {} });
    const workerPaginationConfig = usePagination();
    const workerSortingConfig = useSorting<WorkersSortVariant>();
    const contactPersonFilteringConfig = useContactPersonFiltering({
        initParams: {},
    });
    const contactPersonPaginationConfig = usePagination();
    const contactPersonSortingConfig = useSorting<ContactPeopleSortVariant>();

    const {
        selectedEntities,
        setSelectedEntities,
        removeEntity,
        getRowSelection,
    } = useEntityTableSelection<UserDto>({
        values,
        multiple,
        isDisabled: ({ id }) => id === user?.id,
    });

    const children = (
        <StretchedFlex byWidth vertical gap="large">
            <SectionHeader title={t('selected')} icon={<TeamOutlined />} />
            <div className={styles.selectedUsers}>
                {selectedEntities.length === 0 && (
                    <Empty
                        image={Empty.PRESENTED_IMAGE_SIMPLE}
                        description={t('empty')}
                    />
                )}
                {selectedEntities.map((selectedUser) => (
                    <Tag
                        key={selectedUser.id}
                        closable
                        onClose={(event) => {
                            event.preventDefault();
                            removeEntity(selectedUser.id);
                        }}
                        className={styles.userTag}
                    >
                        <UserBadge user={selectedUser} />
                    </Tag>
                ))}
            </div>
            <SectionHeader title={t('search')} icon={<SearchOutlined />} />
            <Tabs
                items={[
                    {
                        key: 'workers',
                        icon: <UserOutlined />,
                        label: t('workers'),
                        children: (
                            <StretchedFlex byWidth vertical gap="middle">
                                <WorkersFilter
                                    filteringConfig={workerFilteringConfig}
                                />
                                <WorkersTable
                                    filteringConfig={workerFilteringConfig}
                                    paginationConfig={workerPaginationConfig}
                                    sortingConfig={workerSortingConfig}
                                    rowSelection={getRowSelection<WorkerDto>()}
                                    showActions={false}
                                />
                            </StretchedFlex>
                        ),
                    },
                    {
                        key: 'contactPeople',
                        icon: <IdcardOutlined />,
                        label: t('contactPeople'),
                        children: (
                            <StretchedFlex byWidth vertical gap="middle">
                                <ContactPeopleFilter
                                    filteringConfig={
                                        contactPersonFilteringConfig
                                    }
                                />
                                <ContactPeopleTable
                                    filteringConfig={
                                        contactPersonFilteringConfig
                                    }
                                    paginationConfig={
                                        contactPersonPaginationConfig
                                    }
                                    sortingConfig={contactPersonSortingConfig}
                                    rowSelection={getRowSelection<ContactPersonDto>()}
                                    showActions={false}
                                />
                            </StretchedFlex>
                        ),
                    },
                ]}
            />
        </StretchedFlex>
    );

    return useModal({
        title: t(multiple ? 'titleMultiple' : 'titleSingle'),
        width: 'min(1400px, 95vw)',
        destroyOnHidden: true,
        onOk: async () => onSelect(selectedEntities),
        onCancel: () => setSelectedEntities(values),
        children,
    });
};
