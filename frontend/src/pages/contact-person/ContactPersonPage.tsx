import React from 'react';

import { PATHS } from 'app/router';
import { useContactPersonQuery } from 'features/domain/contact-person';
import { buildUserName } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { ContactPersonDetailsContainer } from './containers';
import { ContactPersonPageHeader } from './headers';

export const ContactPersonPage: React.FC = () => {
    const params = useParams<{ contactPersonId?: string }>();
    const contactPersonId = params.contactPersonId
        ? Number(params.contactPersonId)
        : undefined;

    const {
        data: contactPerson,
        isLoading,
        isError,
        failureReason,
    } = useContactPersonQuery(contactPersonId);

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'contactPerson.page.detail';

    if (!contactPersonId) {
        return <Navigate to={PATHS.COMPANIES.CONTACT_PEOPLE.ROOT} replace />;
    }
    if (isLoading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!contactPerson || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[buildUserName(contactPerson, lang), t(`${ns}.title`)]}
            />
            <ContactPersonPageHeader contactPerson={contactPerson} />
            <ContactPersonDetailsContainer contactPerson={contactPerson} />
        </StretchedFlex>
    );
};
