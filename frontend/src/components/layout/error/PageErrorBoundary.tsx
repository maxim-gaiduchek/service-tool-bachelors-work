import React, { Component, PropsWithChildren } from 'react';

import { useTranslation } from 'react-i18next';

import { ErrorLayout } from './ErrorLayout';

interface PageErrorBoundaryProps extends PropsWithChildren {
    resetKey: string;
}

interface PageErrorBoundaryState {
    failed: boolean;
    resetKey: string;
}

const PageErrorFallback: React.FC = () => {
    const { t } = useTranslation('routing', { keyPrefix: 'routing.errors' });
    return <ErrorLayout error={500} title={t('renderFailed')} />;
};

export class PageErrorBoundary extends Component<
    PageErrorBoundaryProps,
    PageErrorBoundaryState
> {
    constructor(props: PageErrorBoundaryProps) {
        super(props);
        this.state = { failed: false, resetKey: props.resetKey };
    }

    static getDerivedStateFromProps(
        props: PageErrorBoundaryProps,
        state: PageErrorBoundaryState,
    ): Partial<PageErrorBoundaryState> | null {
        if (props.resetKey !== state.resetKey) {
            return { failed: false, resetKey: props.resetKey };
        }
        return null;
    }

    static getDerivedStateFromError(): Partial<PageErrorBoundaryState> {
        return { failed: true };
    }

    render() {
        const { children } = this.props;
        const { failed } = this.state;
        return failed ? <PageErrorFallback /> : children;
    }
}
