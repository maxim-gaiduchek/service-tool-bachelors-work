import React from 'react';

import { PATHS } from 'app/router';
import {
    ContractAttachmentsTable,
    ContractHistoryTable,
    ContractTrucksTable,
    useContractQuery,
} from 'features/domain/contract';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { ContractDetailsContainer } from './containers';
import { ContractPageHeader } from './headers';

export const ContractPage: React.FC = () => {
    const params = useParams<{ contractId: string }>();
    const contractId = params.contractId
        ? Number(params.contractId)
        : undefined;

    const {
        data: contract,
        isPending: loading,
        isError,
        failureReason,
    } = useContractQuery(contractId);

    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail',
    });

    if (!contractId) {
        return <Navigate to={PATHS.COMPANIES.CONTRACTS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!contract || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[t('header.title', { id: contract.id }), t('title')]}
            />
            <ContractPageHeader contract={contract} />
            <ContractDetailsContainer contract={contract} />
            <ContractTrucksTable contract={contract} />
            <ContractAttachmentsTable contract={contract} />
            <ContractHistoryTable contract={contract} />
        </StretchedFlex>
    );
};
