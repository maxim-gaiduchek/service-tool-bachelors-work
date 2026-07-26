import React from 'react';

import { PATHS } from 'app/router';
import {
    CompanyContactPeopleTable,
    useCompanyQuery,
} from 'features/domain/company';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { CompanyDetailsContainer } from './containers';
import { CompanyPageHeader } from './headers';

export const CompanyPage: React.FC = () => {
    const params = useParams<{ companyId: string }>();
    const companyId = params.companyId ? Number(params.companyId) : undefined;

    const {
        data: company,
        isPending: loading,
        isError,
        failureReason,
    } = useCompanyQuery(companyId);

    const { t } = useTranslation();
    const ns = 'company.page.detail';

    if (!companyId) {
        return <Navigate to={PATHS.COMPANIES.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!company || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[company.name, t(`${ns}.title`)]} />
            <CompanyPageHeader company={company} />
            <CompanyDetailsContainer company={company} />
            <CompanyContactPeopleTable company={company} />
        </StretchedFlex>
    );
};
