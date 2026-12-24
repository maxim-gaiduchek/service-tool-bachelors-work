import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import {
    ContractAttachmentsTable,
    ContractHistoryTable,
    ContractTrucksTable,
    useContractQuery,
} from 'features/domain/contract';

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
        return <Navigate to={PATHS.COMPANIES.CONTRACTS.ROOT} replace />;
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
        <>
            <DocumentTitle
                path={[
                    t('header.title', {
                        contractNumber: contract.contractNumber,
                    }),
                    t('title'),
                ]}
            />
            <ContractPageHeader contract={contract} />
            <ContractDetailsContainer contract={contract} />
            <ContractTrucksTable contract={contract} />
            <ContractAttachmentsTable contract={contract} />
            <ContractHistoryTable contract={contract} />
        </>
    );
};
