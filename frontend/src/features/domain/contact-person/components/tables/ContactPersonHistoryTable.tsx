import React from 'react';

import { useTranslation } from 'react-i18next';

import { ContactPersonDto } from 'features/domain/contact-person';
import {
    HistorySection,
    HistoryTable,
    UserActionsHistoryTable,
} from 'features/domain/history';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';

import {
    useContactPersonChangeItemConfig,
    useContactPersonHistoryActionConfig,
} from './helpers';

interface ContactPersonHistoryTableProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonHistoryTable: React.FC<
    ContactPersonHistoryTableProps
> = ({ contactPerson }) => {
    const { t } = useTranslation();
    const ns = 'contactPerson:page.detail.history.table';

    const contactPersonActionConfigs = useContactPersonHistoryActionConfig();
    const contactPersonChangeItemConfigs = useContactPersonChangeItemConfig();

    return (
        <>
            <HistorySection
                title={t(`${ns}.header.title`)}
                roles={USER_MANAGEMENT_ROLES}
            >
                <HistoryTable
                    entityId={contactPerson.id}
                    entityType="CONTACT_PERSON"
                    actionConfigs={contactPersonActionConfigs}
                    changeItemConfigs={contactPersonChangeItemConfigs}
                    ns={ns}
                />
            </HistorySection>
            <HistorySection
                title={t('history:userActions.title')}
                roles={USER_MANAGEMENT_ROLES}
            >
                <UserActionsHistoryTable userId={contactPerson.id} />
            </HistorySection>
        </>
    );
};
